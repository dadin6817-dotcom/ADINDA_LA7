/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.kontrakann.entity;

import jakarta.persistence.*;
import java.time.LocalDate;

/**
 *
 * @author adind
 */
@Entity
@Table(name = "booking")
public class Booking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_booking")
    private Integer idBooking;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_unit", nullable = false)
    private UnitKontrakan unit;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_penyewa", nullable = false)
    private Penyewa penyewa;

    @Column(name = "tanggal_checkin", nullable = false)
    private LocalDate tanggalCheckin;

    @Column(name = "tanggal_checkout", nullable = false)
    private LocalDate tanggalCheckout;

    @Column(name = "status_booking", nullable = false, length = 20)
    private String statusBooking;

    @Column(name = "catatan", columnDefinition = "TEXT")
    private String catatan;

    public Booking() {
    }

    public Integer getIdBooking() {
        return idBooking;
    }

    public void setIdBooking(Integer idBooking) {
        this.idBooking = idBooking;
    }

    public UnitKontrakan getUnit() {
        return unit;
    }

    public void setUnit(UnitKontrakan unit) {
        this.unit = unit;
    }

    public Penyewa getPenyewa() {
        return penyewa;
    }

    public void setPenyewa(Penyewa penyewa) {
        this.penyewa = penyewa;
    }

    public LocalDate getTanggalCheckin() {
        return tanggalCheckin;
    }

    public void setTanggalCheckin(LocalDate tanggalCheckin) {
        this.tanggalCheckin = tanggalCheckin;
    }

    public LocalDate getTanggalCheckout() {
        return tanggalCheckout;
    }

    public void setTanggalCheckout(LocalDate tanggalCheckout) {
        this.tanggalCheckout = tanggalCheckout;
    }

    public String getStatusBooking() {
        return statusBooking;
    }

    public void setStatusBooking(String statusBooking) {
        this.statusBooking = statusBooking;
    }

    public String getCatatan() {
        return catatan;
    }

    public void setCatatan(String catatan) {
        this.catatan = catatan;
    }
}