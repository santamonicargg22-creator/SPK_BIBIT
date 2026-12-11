package layanan;

import java.util.Comparator;
import java.util.List;
import model.Bibit;
import model.BobotPengguna;
import model.Kriteria;
import model.Pengguna;

/**
 * Menghitung dan mengurutkan skor preferensi bibit unggul tanaman pangan
 * menggunakan metode Simple Additive Weighting (SAW).
 *
 * @author Lenovo Thinkpad
 */
// Dibantu AI untuk memperbaiki normalisasi bobot, penanganan nilai batas/nol, dan urutan SAW
public class KalkulatorSAW {

    private static final double BOBOT_BAWAAN_HASIL = 0.35;
    private static final double BOBOT_BAWAAN_HAMA = 0.30;
    private static final double BOBOT_BAWAAN_UMUR = 0.20;
    private static final double BOBOT_BAWAAN_BIAYA = 0.15;
    private static final double SKALA_DESIMAL = 10000.0;

    public void hitungSkor(List<Bibit> daftarBibit, List<Kriteria> daftarKriteria) {
        if (daftarBibit == null || daftarBibit.isEmpty() || daftarKriteria == null || daftarKriteria.isEmpty()) {
            return;
        }

        double rawHasil = cariBobot(daftarKriteria, "C1", BOBOT_BAWAAN_HASIL);
        double rawHama  = cariBobot(daftarKriteria, "C2", BOBOT_BAWAAN_HAMA);
        double rawUmur  = cariBobot(daftarKriteria, "C3", BOBOT_BAWAAN_UMUR);
        double rawBiaya = cariBobot(daftarKriteria, "C4", BOBOT_BAWAAN_BIAYA);

        double totalBobot = rawHasil + rawHama + rawUmur + rawBiaya;
        if (totalBobot <= 0.0) {
            totalBobot = 1.0;
        }

        hitungDenganBobotTernormalisasi(
            daftarBibit,
            rawHasil / totalBobot,
            rawHama / totalBobot,
            rawUmur / totalBobot,
            rawBiaya / totalBobot
        );
    }

    public void hitungSkorDenganBobot(List<Bibit> daftarBibit, BobotPengguna bobot) {
        if (daftarBibit == null || daftarBibit.isEmpty() || bobot == null) {
            return;
        }

        double total = bobot.totalBobot() <= 0.0 ? 1.0 : bobot.totalBobot();
        double wHasil = Math.max(0.0, bobot.getBobotHasil()) / total;
        double wHama  = Math.max(0.0, bobot.getBobotKetahanan()) / total;
        double wUmur  = Math.max(0.0, bobot.getBobotUmur()) / total;
        double wBiaya = Math.max(0.0, bobot.getBobotBiaya()) / total;

        hitungDenganBobotTernormalisasi(daftarBibit, wHasil, wHama, wUmur, wBiaya);
    }

    public void hitungSkorUntukPengguna(List<Bibit> daftarBibit, Pengguna pengguna) {
        if (daftarBibit == null || daftarBibit.isEmpty() || pengguna == null) {
            return;
        }

        BobotPengguna bobotDariProfil = new BobotPengguna(
            pengguna.getBobotHasil(),
            pengguna.getBobotKetahanan(),
            pengguna.getBobotUmur(),
            pengguna.getBobotBiaya()
        );
        hitungSkorDenganBobot(daftarBibit, bobotDariProfil);
    }

    private void hitungDenganBobotTernormalisasi(List<Bibit> daftarBibit,
                                                double wHasil, double wHama,
                                                double wUmur, double wBiaya) {
        double maxHasil = nilaiMaksimumPositif(
            daftarBibit.stream().mapToDouble(Bibit::getPotensiHasil).max().orElse(1.0)
        );
        double maxHama = nilaiMaksimumPositif(
            daftarBibit.stream().mapToDouble(Bibit::getKetahananHama).max().orElse(1.0)
        );
        double minUmur = nilaiMinimumPositif(
            daftarBibit.stream().mapToInt(Bibit::getUmurPanen).filter(n -> n > 0).min().orElse(1)
        );
        double minBiaya = nilaiMinimumPositif(
            daftarBibit.stream().mapToDouble(Bibit::getBiayaBenih).filter(n -> n > 0).min().orElse(1.0)
        );

        for (Bibit b : daftarBibit) {
            double rHasil = (maxHasil <= 0.0) ? 0.0 : Math.max(0.0, b.getPotensiHasil()) / maxHasil;
            double rHama  = (maxHama <= 0.0)  ? 0.0 : Math.max(0.0, b.getKetahananHama()) / maxHama;
            double rUmur  = (b.getUmurPanen() <= 0)   ? 0.0 : minUmur / b.getUmurPanen();
            double rBiaya = (b.getBiayaBenih() <= 0.0) ? 0.0 : minBiaya / b.getBiayaBenih();

            double skor = (wHasil * rHasil) + (wHama * rHama) + (wUmur * rUmur) + (wBiaya * rBiaya);
            double dibulatkan = Math.round(skor * SKALA_DESIMAL) / SKALA_DESIMAL;
            b.setSkorSaw(dibulatkan);
        }

        daftarBibit.sort(Comparator.comparingDouble(Bibit::getSkorSaw).reversed());
    }

    private double nilaiMaksimumPositif(double nilai) {
        return (Double.isNaN(nilai) || nilai <= 0.0) ? 1.0 : nilai;
    }

    private double nilaiMinimumPositif(double nilai) {
        return (Double.isNaN(nilai) || nilai <= 0.0) ? 1.0 : nilai;
    }

    private double cariBobot(List<Kriteria> daftarKriteria, String kode, double bawaan) {
        for (Kriteria k : daftarKriteria) {
            if (k != null && kode.equalsIgnoreCase(k.getKode())) {
                return Math.max(0.0, k.getBobot());
            }
        }
        return bawaan;
    }
}