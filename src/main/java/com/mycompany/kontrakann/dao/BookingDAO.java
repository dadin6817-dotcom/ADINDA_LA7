/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.kontrakann.dao;

import com.mycompany.kontrakann.config.HibernateUtil;
import com.mycompany.kontrakann.entity.Booking;
import java.time.LocalDate;
import java.util.List;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.query.Query;

/**
 *
 * @author adind
 */
public class BookingDAO {

    public List<Booking> findAll() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                    "FROM Booking b ORDER BY b.tanggalCheckin DESC",
                    Booking.class
            ).list();
        }
    }

    public List<Booking> search(String keyword) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<Booking> query = session.createQuery(
                    "FROM Booking b WHERE LOWER(b.penyewa.namaPenyewa) LIKE :kw " +
                    "OR LOWER(b.unit.namaUnit) LIKE :kw " +
                    "OR LOWER(b.unit.kodeUnit) LIKE :kw " +
                    "ORDER BY b.tanggalCheckin DESC",
                    Booking.class
            );
            query.setParameter("kw", "%" + keyword.toLowerCase() + "%");
            return query.list();
        }
    }

    public boolean isConflict(Integer idUnit, LocalDate checkin, LocalDate checkout, Integer excludeBookingId) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            StringBuilder hql = new StringBuilder(
                    "SELECT COUNT(b.idBooking) FROM Booking b " +
                    "WHERE b.unit.idUnit = :idUnit " +
                    "AND b.statusBooking IN ('Menunggu', 'Dikonfirmasi') " +
                    "AND b.tanggalCheckin <= :checkout " +
                    "AND b.tanggalCheckout >= :checkin"
            );
            if (excludeBookingId != null) {
                hql.append(" AND b.idBooking <> :excludeId");
            }

            Query<Long> query = session.createQuery(hql.toString(), Long.class);
            query.setParameter("idUnit", idUnit);
            query.setParameter("checkin", checkin);
            query.setParameter("checkout", checkout);
            if (excludeBookingId != null) {
                query.setParameter("excludeId", excludeBookingId);
            }

            Long count = query.uniqueResult();
            return count != null && count > 0;
        }
    }

    public void save(Booking booking) {
        Transaction tx = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            session.persist(booking);
            tx.commit();
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            throw e;
        }
    }

    public void update(Booking booking) {
        Transaction tx = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            session.merge(booking);
            tx.commit();
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            throw e;
        }
    }

    public void delete(Booking booking) {
        Transaction tx = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            Booking managed = session.contains(booking) ? booking : session.merge(booking);
            session.remove(managed);
            tx.commit();
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            throw e;
        }
    }
}