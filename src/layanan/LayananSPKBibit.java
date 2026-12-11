package layanan;

import eksepsi.DataTidakValidException;
import eksepsi.KesalahanBasisDataException;
import java.util.ArrayList;
import java.util.List;
import model.Bibit;
import model.BobotPengguna;
import model.Kriteria;
import model.Pengguna;

/**
 * Layanan aturan bisnis dan perhitungan SAW untuk aplikasi SPK-BIBIT.
 * Memisahkan validasi data dan pemrosesan skor dari lapisan View dan basis data.
 *
 * @author Lenovo Thinkpad
 */
// Dibantu AI untuk merapikan validasi dan perhitungan SAW pada LayananSPKBibit
public class LayananSPKBibit {

    private static final double MIN_KETAHANAN_HAMA = 1.0;
    private static final double MAX_KETAHANAN_HAMA = 10.0;
    private static final int MIN_UMUR_PANEN = 30;
    private static final int MAX_UMUR_PANEN = 200;

    private final List<PengamatBibit> pengamat = new ArrayList<>();
    private final KalkulatorSAW kalkulator = new KalkulatorSAW();

    public void tambahPengamat(PengamatBibit p) {
        if (p != null && !pengamat.contains(p)) {
            pengamat.add(p);
        }
    }

    public void beriTahuPengamat(List<Bibit> data) {
        for (PengamatBibit p : pengamat) {
            p.saatDataBerubah(data);
        }
    }

    /**
     * Memvalidasi kelengkapan dan rentang nilai atribut bibit sebelum disimpan.
     *
     * @param b objek bibit yang akan diperiksa
     * @throws DataTidakValidException jika ada field kosong atau di luar batas wajar
     */
    public void validasiBibit(Bibit b) throws DataTidakValidException {
        if (b == null) {
            throw new DataTidakValidException("bibit", "Data bibit tidak boleh kosong.");
        }
        wajibDiisi(b.getKodeBibit(), "kodeBibit", "Kode bibit wajib diisi.");
        wajibDiisi(b.getNamaBibit(), "namaBibit", "Nama varietas bibit wajib diisi.");
        wajibPositif(b.getPotensiHasil(), "potensiHasil", "Potensi hasil harus lebih dari 0 ton/ha.");
        wajibDalamRentang(
            b.getKetahananHama(),
            MIN_KETAHANAN_HAMA,
            MAX_KETAHANAN_HAMA,
            "ketahananHama",
            "Ketahanan hama harus berada di rentang 1 sampai 10."
        );
        wajibDalamRentang(
            b.getUmurPanen(),
            MIN_UMUR_PANEN,
            MAX_UMUR_PANEN,
            "umurPanen",
            "Umur panen harus di antara 30 dan 200 hari."
        );
        wajibPositif(b.getBiayaBenih(), "biayaBenih", "Biaya benih harus lebih besar dari 0.");
    }

    public void prosesHitungSAW(List<Bibit> daftarBibit, List<Kriteria> daftarKriteria)
            throws KesalahanBasisDataException {
        kalkulator.hitungSkor(daftarBibit, daftarKriteria);
        beriTahuPengamat(daftarBibit);
    }

    public void prosesHitungDenganBobot(List<Bibit> daftarBibit, BobotPengguna bobot) {
        kalkulator.hitungSkorDenganBobot(daftarBibit, bobot);
        beriTahuPengamat(daftarBibit);
    }

    public void prosesHitungUntukPengguna(List<Bibit> daftarBibit, Pengguna pengguna) {
        kalkulator.hitungSkorUntukPengguna(daftarBibit, pengguna);
        beriTahuPengamat(daftarBibit);
    }

    private void wajibDiisi(String nilai, String field, String pesan) throws DataTidakValidException {
        if (nilai == null || nilai.isBlank()) {
            throw new DataTidakValidException(field, pesan);
        }
    }

    private void wajibPositif(double nilai, String field, String pesan) throws DataTidakValidException {
        if (nilai <= 0) {
            throw new DataTidakValidException(field, pesan);
        }
    }

    private void wajibDalamRentang(double nilai, double min, double max, String field, String pesan)
            throws DataTidakValidException {
        if (nilai < min || nilai > max) {
            throw new DataTidakValidException(field, pesan);
        }
    }
}