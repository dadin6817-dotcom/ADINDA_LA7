/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.kontrakann.entity;

import jakarta.persistence.*;

/**
 *
 * @author adind
 */
@Entity
@Table(name = "penyewa")
public class Penyewa {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_penyewa")
    private Integer idPenyewa;

    @Column(name = "nama_penyewa", nullable = false, length = 100)
    private String namaPenyewa;

    @Column(name = "no_telepon", nullable = false, length = 20)
    private String noTelepon;

    @Column(name = "no_ktp", length = 30)
    private String noKtp;

    @Column(name = "alamat", columnDefinition = "TEXT")
    private String alamat;

    public Penyewa() {
    }

    public Integer getIdPenyewa() {
        return idPenyewa;
    }

    public void setIdPenyewa(Integer idPenyewa) {
        this.idPenyewa = idPenyewa;
    }

    public String getNamaPenyewa() {
        return namaPenyewa;
    }

    public void setNamaPenyewa(String namaPenyewa) {
        this.namaPenyewa = namaPenyewa;
    }

    public String getNoTelepon() {
        return noTelepon;
    }

    public void setNoTelepon(String noTelepon) {
        this.noTelepon = noTelepon;
    }

    public String getNoKtp() {
        return noKtp;
    }

    public void setNoKtp(String noKtp) {
        this.noKtp = noKtp;
    }

    public String getAlamat() {
        return alamat;
    }

    public void setAlamat(String alamat) {
        this.alamat = alamat;
    }

    @Override
    public String toString() {
        return namaPenyewa + " (" + noTelepon + ")";
    }
}