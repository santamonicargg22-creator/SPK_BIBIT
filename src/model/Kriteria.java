/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

/**
 *
 * @author Lenovo Thinkpad
 */
//Dibantu AI Generatif
public class Kriteria {
    private final int id;
    private final String kode;
    private final String nama;
    private final double bobot;
    private final String jenis; // "BENEFIT" atau "COST"

    public Kriteria(int id, String kode, String nama, double bobot, String jenis) {
        this.id = id;
        this.kode = kode;
        this.nama = nama;
        this.bobot = bobot;
        this.jenis = jenis;
    }

    public int getId() { return id; }
    public String getKode() { return kode; }
    public String getNama() { return nama; }
    public double getBobot() { return bobot; }
    public String getJenis() { return jenis; }

    public String getKodeKriteria() {
        return kode;
    }

    public String getNamaKriteria() {
        return nama;
    }
}