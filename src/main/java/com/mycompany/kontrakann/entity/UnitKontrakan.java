/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.kontrakann.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

/**
 *
 * @author adind
 */
@Entity
@Table(name = "unit_kontrakan")
public class UnitKontrakan {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_unit")
    private Integer idUnit;

    @Column(name = "kode_unit", nullable = false, unique = true, length = 20)
    private String kodeUnit;

    @Column(name = "nama_unit", nullable = false, length = 100)
    private String namaUnit;

    @Column(name = "harga_bulanan", nullable = false, precision = 12, scale = 2)
    private BigDecimal hargaBulanan;

    @Column(name = "status_unit", nullable = false, length = 20)
    private String statusUnit;

    @Column(name = "keterangan", columnDefinition = "TEXT")
    private String keterangan;

    public UnitKontrakan() {
    }

    public Integer getIdUnit() {
        return idUnit;
    }

    public void setIdUnit(Integer idUnit) {
        this.idUnit = idUnit;
    }

    public String getKodeUnit() {
        return kodeUnit;
    }

    public void setKodeUnit(String kodeUnit) {
        this.kodeUnit = kodeUnit;
    }

    public String getNamaUnit() {
        return namaUnit;
    }

    public void setNamaUnit(String namaUnit) {
        this.namaUnit = namaUnit;
    }

    public BigDecimal getHargaBulanan() {
        return hargaBulanan;
    }

    public void setHargaBulanan(BigDecimal hargaBulanan) {
        this.hargaBulanan = hargaBulanan;
    }

    public String getStatusUnit() {
        return statusUnit;
    }

    public void setStatusUnit(String statusUnit) {
        this.statusUnit = statusUnit;
    }

    public String getKeterangan() {
        return keterangan;
    }

    public void setKeterangan(String keterangan) {
        this.keterangan = keterangan;
    }

    @Override
    public String toString() {
        return kodeUnit + " - " + namaUnit;
    }
}