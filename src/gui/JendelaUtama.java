package gui;

import eksepsi.KesalahanAplikasiException;
import java.awt.*;
import java.util.List;
import javax.swing.*;
import layanan.PemantauStatusSistem;
import model.Bibit;

/**
 * @author Lenovo Thinkpad
 */
// Disesuaikan dengan menu sidebar (Logo Kelompok Tani, Halaman Utama, Alternatif, Normalisasi, Laporan, Keluar)
public class JendelaUtama extends JFrame {
    private final transient KontrolBibit kontrol;
    private final boolean modeAdmin;
    private final ModelTabelBibit modelTabel = new ModelTabelBibit();
    private final JTable tabel = new JTable(modelTabel);
    private final JTextField txtCari = new JTextField(16);
    private final JLabel lblStatus = new JLabel(" Memuat data bibit...");
    private final transient PemantauStatusSistem pemantau;

    public JendelaUtama(KontrolBibit kontrol, boolean modeAdmin) {
        super("SPK-BIBIT - Pemilihan Bibit Unggul Tanaman Pangan (SAW)");
        this.kontrol = kontrol;
        this.modeAdmin = modeAdmin;
        susunTampilan();
        muatDataAsync();

        pemantau = new PemantauStatusSistem(15000,
            pesan -> SwingUtilities.invokeLater(() -> lblStatus.setText(" " + pesan))
        );
        pemantau.mulai();

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1020, 600);
        setLocationRelativeTo(null);
    }

    private void susunTampilan() {
        setLayout(new BorderLayout());
        getContentPane().setBackground(new Color(0, 166, 0));

        // Header atas bernuansa hijau
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(0x669900));
        header.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
        JLabel judul = new JLabel(
            "SISTEM PENDUKUNG KEPUTUSAN PEMILIHAN BIBIT UNGGUL TANAMAN PANGAN (" +
            (modeAdmin ? "ADMIN" : "PENGGUNA") + ")"
        );
        judul.setForeground(Color.WHITE);
        judul.setFont(new Font("SansSerif", Font.BOLD, 14));
        header.add(judul, BorderLayout.WEST);

        // Sidebar Kiri (Gaya Panel Hijau Pertanian sesuai Gambar 2-6)
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(new Color(0, 166, 0));
        sidebar.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Panel Logo / Identitas di Sidebar Atas (Menyerupai Gambar 2 & 3)
        JPanel panelLogo = new JPanel(new GridBagLayout());
        panelLogo.setBackground(new Color(0x669900));
        panelLogo.setBorder(BorderFactory.createLineBorder(Color.WHITE, 1));
        panelLogo.setMaximumSize(new Dimension(160, 120));
        panelLogo.setPreferredSize(new Dimension(160, 120));
        
        JLabel lblLogoText = new JLabel("<html><center><b>KELOMPOK TANI</b><br>DESA BOJA</center></html>");
        lblLogoText.setForeground(Color.WHITE);
        lblLogoText.setHorizontalAlignment(SwingConstants.CENTER);
        panelLogo.add(lblLogoText);

        sidebar.add(panelLogo);
        sidebar.add(Box.createVerticalStrut(15));

        // Tombol Sidebar disesuaikan dengan menu di Gambar 2-6
        JButton btnHalamanUtama = buatTombolSidebar("Halaman Utama");
        JButton btnAlternatif = buatTombolSidebar("Alternatif");
        JButton btnNormalisasi = buatTombolSidebar("Normalisasi");
        JButton btnLaporan = buatTombolSidebar("Laporan");
        JButton btnKeluar = buatTombolSidebar("Keluar");

        // Aksi Tombol Sidebar
        btnHalamanUtama.addActionListener(e -> muatDataAsync());
        btnAlternatif.addActionListener(e -> aksiTambah());
        btnNormalisasi.addActionListener(e -> aksiHitungSAW());
        btnLaporan.addActionListener(e -> {
            JOptionPane.showMessageDialog(this, "Membuka Menu Laporan / Rekapitulasi Rangking.", "Laporan", JOptionPane.INFORMATION_MESSAGE);
        });
        btnKeluar.addActionListener(e -> {
            int konfirmasi = JOptionPane.showConfirmDialog(this, "Keluar aplikasi atau ganti peran?", "Keluar", JOptionPane.YES_NO_OPTION);
            if (konfirmasi == JOptionPane.YES_OPTION) {
                aksiGantiPeran();
            }
        });

        sidebar.add(btnHalamanUtama);
        sidebar.add(Box.createVerticalStrut(8));
        sidebar.add(btnAlternatif);
        sidebar.add(Box.createVerticalStrut(8));
        sidebar.add(btnNormalisasi);
        sidebar.add(Box.createVerticalStrut(8));
        sidebar.add(btnLaporan);
        sidebar.add(Box.createVerticalStrut(8));
        sidebar.add(btnKeluar);

        // Panel atas konten tengah (pencarian & aksi CRUD)
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        toolbar.setBackground(new Color(0, 166, 0));

        JButton btnCari = new JButton("Cari");
        JButton btnTambah = new JButton("Tambah");
        JButton btnHapus = new JButton("Hapus");
        JButton btnHitung = new JButton("Hitung SAW");
        JButton btnMuat = new JButton("Muat Ulang");

        btnTambah.setEnabled(true);
        btnHapus.setEnabled(true);

        btnCari.addActionListener(e -> aksiCari());
        txtCari.addActionListener(e -> aksiCari());
        btnTambah.addActionListener(e -> aksiTambah());
        btnHapus.addActionListener(e -> aksiHapus());
        btnHitung.addActionListener(e -> aksiHitungSAW());
        btnMuat.addActionListener(e -> muatDataAsync());

        JLabel lblCari = new JLabel("Cari Bibit:");
        lblCari.setForeground(Color.WHITE);
        toolbar.add(lblCari);
        toolbar.add(txtCari);
        toolbar.add(btnCari);
        toolbar.add(btnTambah);
        toolbar.add(btnHapus);
        toolbar.add(btnHitung);
        toolbar.add(btnMuat);

        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabel.setRowHeight(24);

        JPanel panelTengah = new JPanel(new BorderLayout());
        panelTengah.setBackground(new Color(0, 166, 0));
        panelTengah.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        panelTengah.add(toolbar, BorderLayout.NORTH);
        panelTengah.add(new JScrollPane(tabel), BorderLayout.CENTER);

        JPanel panelUtama = new JPanel(new BorderLayout());
        panelUtama.setBackground(new Color(0, 166, 0));
        panelUtama.add(header, BorderLayout.NORTH);
        panelUtama.add(sidebar, BorderLayout.WEST);
        panelUtama.add(panelTengah, BorderLayout.CENTER);

        lblStatus.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
        lblStatus.setForeground(Color.WHITE);
        
        JPanel panelBawah = new JPanel(new BorderLayout());
        panelBawah.setBackground(new Color(0x669900));
        panelBawah.add(lblStatus, BorderLayout.CENTER);

        add(panelUtama, BorderLayout.CENTER);
        add(panelBawah, BorderLayout.SOUTH);
    }

    private JButton buatTombolSidebar(String teks) {
        JButton btn = new JButton(teks);
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        btn.setMaximumSize(new Dimension(160, 38));
        btn.setPreferredSize(new Dimension(160, 38));
        btn.setBackground(Color.WHITE);
        btn.setForeground(new Color(0, 100, 0));
        btn.setFont(new Font("SansSerif", Font.BOLD, 12));
        btn.setFocusPainted(false);
        return btn;
    }

    private void muatDataAsync() {
        lblStatus.setText(" Memuat data bibit dari basis data...");
        new SwingWorker<List<Bibit>, Void>() {
            @Override
            protected List<Bibit> doInBackground() throws Exception {
                return kontrol.muatSemuaBibit();
            }

            @Override
            protected void done() {
                try {
                    modelTabel.muat(get());
                    lblStatus.setText(" Data berhasil dimuat (" + modelTabel.getRowCount() + " varietas).");
                } catch (Exception ex) {
                    lblStatus.setText(" Gagal memuat data: " + ex.getMessage());
                }
            }
        }.execute();
    }

    private void aksiCari() {
        try {
            modelTabel.muat(kontrol.cariBibit(txtCari.getText()));
            lblStatus.setText(" Menampilkan " + modelTabel.getRowCount() + " hasil pencarian.");
        } catch (KesalahanAplikasiException ex) {
            tampilkanGalat(ex);
        }
    }

    private void aksiTambah() {
        DialogBibit dialog = new DialogBibit(this);
        dialog.setVisible(true);
        Bibit baru = dialog.getHasil();
        if (baru == null) {
            return;
        }
        try {
            List<Bibit> hasil = kontrol.tambahDanHitung(baru);
            modelTabel.muat(hasil);
            lblStatus.setText(" Bibit " + baru.getNamaBibit() + " tersimpan dan skor SAW diperbarui.");
        } catch (KesalahanAplikasiException ex) {
            tampilkanGalat(ex);
        }
    }

    private void aksiHapus() {
        int barisTerpilih = tabel.getSelectedRow();
        Bibit terpilih = modelTabel.barisKe(barisTerpilih);
        if (terpilih == null) {
            JOptionPane.showMessageDialog(
                this,
                "Pilih baris bibit pada tabel terlebih dahulu.",
                "Informasi",
                JOptionPane.INFORMATION_MESSAGE
            );
            return;
        }
        int konfirmasi = JOptionPane.showConfirmDialog(
            this,
            "Hapus bibit " + terpilih.getKodeBibit() + " - " + terpilih.getNamaBibit() + "?",
            "Konfirmasi Hapus",
            JOptionPane.YES_NO_OPTION
        );
        if (konfirmasi != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            List<Bibit> hasil = kontrol.hapusDanHitung(terpilih.getKodeBibit());
            modelTabel.muat(hasil);
            lblStatus.setText(" Bibit " + terpilih.getKodeBibit() + " dihapus dan skor SAW diperbarui.");
        } catch (KesalahanAplikasiException ex) {
            tampilkanGalat(ex);
        }
    }

    private void aksiHitungSAW() {
        try {
            List<Bibit> hasil = kontrol.hitungUlangSAW();
            modelTabel.muat(hasil);
            lblStatus.setText(" Perhitungan & perangkingan SAW selesai (" + modelTabel.getRowCount() + " varietas).");
        } catch (KesalahanAplikasiException ex) {
            lblStatus.setText(" Gagal menghitung SAW: " + ex.getMessage());
            tampilkanGalat(ex);
        }
    }

    private void aksiGantiPeran() {
        dispose();
        new JendelaMasuk(kontrol).setVisible(true);
    }

    private void tampilkanGalat(Exception ex) {
        String pesan = (ex.getMessage() == null || ex.getMessage().isBlank())
            ? ex.getClass().getSimpleName()
            : ex.getMessage();
        JOptionPane.showMessageDialog(
            this,
            pesan,
            "Terjadi Kesalahan",
            JOptionPane.ERROR_MESSAGE
        );
    }

    @Override
    public void dispose() {
        if (pemantau != null) {
            pemantau.hentikan();
        }
        super.dispose();
    }
}