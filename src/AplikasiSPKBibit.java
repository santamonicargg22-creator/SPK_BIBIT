/**
 *
 * @author Lenovo Thinkpad
 */
/*
 * Atribusi AI: Kelas peluncur AplikasiSPKBibit mengadaptasi AplikasiSIPALAB
 * dari Job Sheet 9 menggunakan SwingUtilities.invokeLater serta menginisialisasi
 * model Pengguna setelah kelas Pengguna ditambahkan ke paket model.
 */
import basisdata.BibitDAO;
import basisdata.DAOFactory;
import basisdata.KoneksiDB;
import gui.JendelaMasuk;
import gui.KontrolBibit;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import layanan.LayananSPKBibit;
import model.Pengguna;

public class AplikasiSPKBibit {

    private static final String DB_URL =
        "jdbc:mysql://localhost:3306/spk_bibit?serverTimezone=Asia/Jakarta";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "";

    public static void main(String[] args) {
        aturLookAndFeel();
        pasangPenangkapGalatGlobal();

        // Sesuaikan jika MySQL XAMPP menggunakan password tertentu
        KoneksiDB.getInstance().atur(DB_URL, DB_USER, DB_PASSWORD);

        SwingUtilities.invokeLater(() -> {
            try {
                BibitDAO dao = DAOFactory.buatBibitDAO(DAOFactory.Sumber.MYSQL);
                LayananSPKBibit layanan = new LayananSPKBibit();
                KontrolBibit kontrol = new KontrolBibit(dao, layanan);

                // Profil pengguna bawaan sebelum login spesifik dipilih
                Pengguna penggunaAktif = new Pengguna(
                    0,
                    "pengguna_umum",
                    "",
                    "PENGGUNA",
                    35.0,
                    30.0,
                    20.0,
                    15.0
                );

                JendelaMasuk masuk = new JendelaMasuk(kontrol, penggunaAktif);
                masuk.setVisible(true);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(
                    null,
                    "Gagal memulai aplikasi SPK-BIBIT: " + ex.getMessage(),
                    "Kesalahan Inisialisasi",
                    JOptionPane.ERROR_MESSAGE
                );
            }
        });
    }

    private static void aturLookAndFeel() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // Menggunakan Look and Feel bawaan jika gagal
        }
    }

    private static void pasangPenangkapGalatGlobal() {
        Thread.setDefaultUncaughtExceptionHandler((thread, throwable) -> {
            String pesan = (throwable.getMessage() == null || throwable.getMessage().isBlank())
                ? throwable.getClass().getSimpleName()
                : throwable.getMessage();
            SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(
                null,
                "Terjadi kesalahan tak terduga (" + thread.getName() + "): " + pesan,
                "Kesalahan Aplikasi",
                JOptionPane.ERROR_MESSAGE
            ));
        });
    }
}