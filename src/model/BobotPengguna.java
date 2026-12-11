package model;

/**
 *
 * @author Lenovo Thinkpad
 */
// Dibantu AI untuk merepresentasikan bobot prioritas yang disesuaikan pengguna di mode SAW
public class BobotPengguna {
    private final double bobotHasil;     // C1 (BENEFIT): Potensi hasil panen
    private final double bobotKetahanan; // C2 (BENEFIT): Ketahanan hama/penyakit
    private final double bobotUmur;      // C3 (COST): Umur panen (lebih cepat lebih baik)
    private final double bobotBiaya;     // C4 (COST): Biaya benih (lebih murah lebih baik)

    public BobotPengguna(double bobotHasil, double bobotKetahanan, double bobotUmur, double bobotBiaya) {
        this.bobotHasil = bobotHasil;
        this.bobotKetahanan = bobotKetahanan;
        this.bobotUmur = bobotUmur;
        this.bobotBiaya = bobotBiaya;
    }

    public double getBobotHasil() { return bobotHasil; }
    public double getBobotKetahanan() { return bobotKetahanan; }
    public double getBobotUmur() { return bobotUmur; }
    public double getBobotBiaya() { return bobotBiaya; }

    public double totalBobot() {
        return bobotHasil + bobotKetahanan + bobotUmur + bobotBiaya;
    }
}