package gui;

import eksepsi.KesalahanAplikasiException;
import java.awt.*;
import javax.swing.*;
import model.Bibit;

/**
 * @author Lenovo Thinkpad
 */
public class JendelaAlternatif extends JFrame {
    private final transient KontrolPenggunaBibit kontrol;

    // Komponen Form Input Alternatif untuk Bibit Unggul Tanaman Pangan
    private final JTextField txtKodeAlternatif = new JTextField("A005", 14);
    private final JTextField txtNamaVarietas = new JTextField(14);
    private final JTextField txtPotensiHasil = new JTextField(10);
    private final JTextField txtKetahananHama = new JTextField(10);
    private final JTextField txtUmurPanen = new JTextField(10);
    private final JTextField txtBiayaBenih = new JTextField(10);
    private final JTextField txtJenisTanaman = new JTextField(10);

    // Tabel Utama dan Tabel Kecil
    private final JTable tabelUtama = new JTable();
    private final JTable tabelKecil = new JTable();

    public JendelaAlternatif(KontrolPenggunaBibit kontrol) {
        super("SPK-BIBIT - Menu Alternatif Bibit Pangan");
        this.kontrol = kontrol;
        susunTampilan();
        muatDataTabel();

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1020, 600);
        setLocationRelativeTo(null);
    }

    private void susunTampilan() {
        setLayout(new BorderLayout());
        getContentPane().setBackground(new Color(0, 140, 0));

        // Header Atas
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(0x4D7C0F));
        header.setBorder(BorderFactory.createEmptyBorder(12, 18, 12, 18));
        
        JLabel judul = new JLabel("Manajemen Alternatif Bibit Pangan", SwingConstants.CENTER);
        judul.setForeground(Color.WHITE);
        judul.setFont(new Font("SansSerif", Font.BOLD, 16));
        header.add(judul, BorderLayout.CENTER);

        // Sidebar Kiri
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(new Color(0, 166, 0));
        sidebar.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        // Panel Logo / Identitas di Sidebar Atas
        JPanel panelLogo = new JPanel(new GridBagLayout());
        panelLogo.setBackground(new Color(0x4D7C0F));
        panelLogo.setBorder(BorderFactory.createLineBorder(Color.WHITE, 1));
        panelLogo.setMaximumSize(new Dimension(160, 110));
        panelLogo.setPreferredSize(new Dimension(160, 110));
        
        JLabel lblLogoText = new JLabel("<html><center><b>KELOMPOK TANI</b><br>DESA BOJA</center></html>");
        lblLogoText.setForeground(Color.WHITE);
        lblLogoText.setHorizontalAlignment(SwingConstants.CENTER);
        panelLogo.add(lblLogoText);

        sidebar.add(panelLogo);
        sidebar.add(Box.createVerticalStrut(15));

        // Tombol Sidebar disesuaikan dengan JendelaPengguna
        JButton btnMenuUtama = buatTombolSidebar("Menu Utama");
        JButton btnAlternatif = buatTombolSidebar("Alternatif");
        JButton btnHitungSAW = buatTombolSidebar("Hitung SAW");
        JButton btnLaporan = buatTombolSidebar("Laporan");
        JButton btnKeluar = buatTombolSidebar("Keluar");

        // Aksi Tombol Sidebar
        btnMenuUtama.addActionListener(e -> {
            dispose();
            new JendelaPengguna(kontrol).setVisible(true);
        });
        btnAlternatif.addActionListener(e -> {
            // Sudah berada di menu Alternatif
        });
        btnHitungSAW.addActionListener(e -> {
            dispose();
            new JendelaPengguna(kontrol).setVisible(true);
        });
        btnLaporan.addActionListener(e -> {
            JOptionPane.showMessageDialog(this, "Membuka Menu Laporan / Rekapitulasi.", "Informasi", JOptionPane.INFORMATION_MESSAGE);
        });
        btnKeluar.addActionListener(e -> {
            dispose();
            new JendelaMasuk(null).setVisible(true);
        });

        sidebar.add(btnMenuUtama);
        sidebar.add(Box.createVerticalStrut(8));
        sidebar.add(btnAlternatif);
        sidebar.add(Box.createVerticalStrut(8));
        sidebar.add(btnHitungSAW);
        sidebar.add(Box.createVerticalStrut(8));
        sidebar.add(btnLaporan);
        sidebar.add(Box.createVerticalStrut(8));
        sidebar.add(btnKeluar);

        // Panel Form Input di Sisi Kiri Konten
        JPanel panelForm = new JPanel(new GridBagLayout());
        panelForm.setBackground(new Color(0, 166, 0));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(3, 5, 3, 5);
        gbc.anchor = GridBagConstraints.WEST;

        tambahBarisForm(panelForm, gbc, 0, "Kode Alternatif", txtKodeAlternatif, false);
        tambahBarisForm(panelForm, gbc, 1, "Nama Varietas", txtNamaVarietas, false);
        tambahBarisForm(panelForm, gbc, 2, "Potensi Hasil (ton/ha)", txtPotensiHasil, true);
        tambahBarisForm(panelForm, gbc, 3, "Ketahanan Hama (1-10)", txtKetahananHama, true);
        tambahBarisForm(panelForm, gbc, 4, "Umur Panen (hari)", txtUmurPanen, true);
        tambahBarisForm(panelForm, gbc, 5, "Biaya Benih (ribu Rp/kg)", txtBiayaBenih, true);
        tambahBarisForm(panelForm, gbc, 6, "Jenis Tanaman", txtJenisTanaman, true);

        // Tabel Kecil di Kanan Atas
        gbc.gridx = 2; gbc.gridy = 0; gbc.gridheight = 7;
        gbc.fill = GridBagConstraints.BOTH;
        JScrollPane scrollKecil = new JScrollPane(tabelKecil);
        scrollKecil.setPreferredSize(new Dimension(350, 150));
        panelForm.add(scrollKecil, gbc);

        // Tombol Aksi CRUD (SIMPAN, UBAH, HAPUS, BATAL)
        JPanel panelTombolAksi = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 8));
        panelTombolAksi.setBackground(new Color(0, 166, 0));
        
        JButton btnSimpan = new JButton("SIMPAN");
        JButton btnUbah = new JButton("UBAH");
        JButton btnHapus = new JButton("HAPUS");
        JButton btnBatal = new JButton("BATAL");

        panelTombolAksi.add(btnSimpan);
        panelTombolAksi.add(btnUbah);
        panelTombolAksi.add(btnHapus);
        panelTombolAksi.add(btnBatal);

        // Panel Atas (Form + Tombol Aksi)
        JPanel panelAtasKonten = new JPanel(new BorderLayout());
        panelAtasKonten.setBackground(new Color(0, 166, 0));
        panelAtasKonten.add(panelForm, BorderLayout.CENTER);
        panelAtasKonten.add(panelTombolAksi, BorderLayout.SOUTH);

        // Tabel Utama di Bagian Bawah
        JScrollPane scrollUtama = new JScrollPane(tabelUtama);
        scrollUtama.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        JPanel panelTengah = new JPanel(new BorderLayout());
        panelTengah.setBackground(new Color(0, 166, 0));
        panelTengah.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        panelTengah.add(panelAtasKonten, BorderLayout.NORTH);
        panelTengah.add(scrollUtama, BorderLayout.CENTER);

        // Susunan Utama Frame
        JPanel panelUtama = new JPanel(new BorderLayout());
        panelUtama.setBackground(new Color(0, 166, 0));
        panelUtama.add(header, BorderLayout.NORTH);
        panelUtama.add(sidebar, BorderLayout.WEST);
        panelUtama.add(panelTengah, BorderLayout.CENTER);

        add(panelUtama, BorderLayout.CENTER);
    }

    private void muatDataTabel() {
        // Tempat untuk menghubungkan data dari kontrol ke model tabel
    }

    private void tambahBarisForm(JPanel panel, GridBagConstraints gbc, int baris, String labelText, JTextField textField, boolean pakaiTombolCari) {
        gbc.gridx = 0; gbc.gridy = baris;
        JLabel lbl = new JLabel(labelText);
        lbl.setForeground(Color.WHITE);
        panel.add(lbl, gbc);

        if (pakaiTombolCari) {
            JPanel subPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 2, 0));
            subPanel.setBackground(new Color(0, 166, 0));
            subPanel.add(textField);
            
            JButton btnCari = new JButton("Cari");
            btnCari.setPreferredSize(new Dimension(60, 24));
            subPanel.add(btnCari);

            gbc.gridx = 1;
            panel.add(subPanel, gbc);
        } else {
            gbc.gridx = 1;
            panel.add(textField, gbc);
        }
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
}