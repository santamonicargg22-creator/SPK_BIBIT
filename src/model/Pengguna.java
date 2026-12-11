package model;

/**
 *
 * @author Lenovo Thinkpad
 */
// Dibantu AI untuk membuat kelas model Pengguna pada paket model (SPK-BIBIT)
public class Pengguna {
    private final int idPengguna;
    private final String namaPengguna;
    private final String kataSandi;
    private final String peran; // "PENGGUNA" atau "ADMIN"
    private final double bobotHasil;
    private final double bobotKetahanan;
    private final double bobotUmur;
    private final double bobotBiaya;

    public Pengguna(int idPengguna, String namaPengguna, String kataSandi, String peran,
                    double bobotHasil, double bobotKetahanan,
                    double bobotUmur, double bobotBiaya) {
        this.idPengguna = idPengguna;
        this.namaPengguna = namaPengguna;
        this.kataSandi = kataSandi;
        this.peran = peran;
        this.bobotHasil = bobotHasil;
        this.bobotKetahanan = bobotKetahanan;
        this.bobotUmur = bobotUmur;
        this.bobotBiaya = bobotBiaya;
    }

    public int getIdPengguna() {
        return idPengguna;
    }

    public String getNamaPengguna() {
        return namaPengguna;
    }

    public String getKataSandi() {
        return kataSandi;
    }

    public String getPeran() {
        return peran;
    }

    public double getBobotHasil() {
        return bobotHasil;
    }

    public double getBobotKetahanan() {
        return bobotKetahanan;
    }

    public double getBobotUmur() {
        return bobotUmur;
    }

    public double getBobotBiaya() {
        return bobotBiaya;
    }

    public boolean adalahAdmin() {
        return "ADMIN".equalsIgnoreCase(peran);
    }

    public double totalBobot() {
        return bobotHasil + bobotKetahanan + bobotUmur + bobotBiaya;
    }
}