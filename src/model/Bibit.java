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
public class Bibit {
    private final String kodeBibit;
    private final String namaBibit;
    private final String jenisTanaman;
    private final double potensiHasil;
    private final double ketahananHama;
    private final int umurPanen;
    private final double biayaBenih;
    private double skorSaw;

    public Bibit(String kodeBibit, String namaBibit, String jenisTanaman,
                 double potensiHasil, double ketahananHama, int umurPanen,
                 double biayaBenih, double skorSaw) {
        this.kodeBibit = kodeBibit;
        this.namaBibit = namaBibit;
        this.jenisTanaman = jenisTanaman;
        this.potensiHasil = potensiHasil;
        this.ketahananHama = ketahananHama;
        this.umurPanen = umurPanen;
        this.biayaBenih = biayaBenih;
        this.skorSaw = skorSaw;
    }

    public String getKodeBibit() { return kodeBibit; }
    public String getNamaBibit() { return namaBibit; }
    public String getJenisTanaman() { return jenisTanaman; }
    public double getPotensiHasil() { return potensiHasil; }
    public double getKetahananHama() { return ketahananHama; }
    public int getUmurPanen() { return umurPanen; }
    public double getBiayaBenih() { return biayaBenih; }
    public double getSkorSaw() { return skorSaw; }
    public void setSkorSaw(double skorSaw) { this.skorSaw = skorSaw; }
}