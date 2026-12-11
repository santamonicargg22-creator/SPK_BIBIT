package layanan;

import java.util.List;
import model.Bibit;
/**
 *
 * @author Lenovo Thinkpad
 */
/**
 * Antarmuka pengamat (pola Observer) untuk menerima notifikasi ketika daftar
 * data bibit atau hasil perhitungan SAW berubah pada lapisan layanan.
 *
 * @author Lenovo Thinkpad
 */
// Dibantu AI untuk membuat antarmuka PengamatBibit sesuai pola Observer (Job Sheet 10 & 11)
public interface PengamatBibit {

    /**
     * Dipanggil saat data bibit atau skor rekomendasi SAW diperbarui.
     *
     * @param dataTerbaru daftar bibit terbaru setelah pembaruan atau perhitungan
     */
    void saatDataBerubah(List<Bibit> dataTerbaru);
}