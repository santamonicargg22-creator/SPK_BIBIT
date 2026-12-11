package gui;

import eksepsi.KesalahanAplikasiException;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.io.File;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.List;
import javax.imageio.ImageIO;
import javax.swing.*;
import model.Bibit;
import model.BobotPengguna;

/**
 * Jendela khusus Pengguna dengan Menu Utama (Dashboard berlatar belakang gambar), 
 * Manajemen Alternatif Bibit Pangan dengan CRUD lengkap, Menu Laporan, dan Perhitungan SAW terpadu.
 * 
 * @author Lenovo Thinkpad
 */
public class JendelaPengguna extends JFrame {
    private static final Color WARNA_SIDEBAR = new Color(0x8B9A1B);
    private static final Color WARNA_KONTEN = new Color(0x00A600);
    private static final Color WARNA_TOMBOL_MENU = new Color(0x39FF14);

    private static final String URL_FOTO_PENGGUNA =
    "https://rricoid-assets.obs.ap-southeast-4.myhuaweicloud.com/berita/63/1672914820-perusahaan-benih-padi-jagung-jatim.jpg";
    
    private final transient KontrolPenggunaBibit kontrol;
    private final ModelTabelRekomendasi modelTabel = new ModelTabelRekomendasi();
    private final JTable tabel = new JTable(modelTabel);

    private final JComboBox<String> cmbTanaman = new JComboBox<>(
        new String[]{"Semua", "Padi", "Jagung", "Kedelai"}
    );
    private final JTextField txtCari = new JTextField(14);
    private final JTextField txtBobotHasil = new JTextField("35", 4);
    private final JTextField txtBobotHama = new JTextField("30", 4);
    private final JTextField txtBobotUmur = new JTextField("20", 4);
    private final JTextField txtBobotBiaya = new JTextField("15", 4);
    private final JLabel lblStatus = new JLabel(" Siap | Mode Pengguna");

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel panelKonten = new JPanel(cardLayout);

    // Komponen Form Alternatif Bibit Pangan
    private final JTextField txtKodeAlternatif = new JTextField("A005", 14);
    private final JTextField txtNamaVarietas = new JTextField(14);
    private final JTextField txtPotensiHasil = new JTextField(10);
    private final JTextField txtKetahananHama = new JTextField(10);
    private final JTextField txtUmurPanen = new JTextField(10);
    private final JTextField txtBiayaBenih = new JTextField(10);
    private final JTextField txtJenisTanaman = new JTextField(10);
    
    private final JTable tabelAlternatifUtama = new JTable();
    private final JTable tabelAlternatifKecil = new JTable();

    public JendelaPengguna(KontrolPenggunaBibit kontrol) {
        super("SPK-BIBIT - Pemilihan Bibit Unggul Tanaman Pangan (SAW)");
        this.kontrol = kontrol;
        susunTampilan();
        aksiHitungRekomendasi();
        muatTabelAlternatif();

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1020, 620);
        setMinimumSize(new Dimension(880, 540));
        setLocationRelativeTo(null);
    }

    private void susunTampilan() {
        setLayout(new BorderLayout());
        add(buatSidebar(), BorderLayout.WEST);

        panelKonten.add(buatPanelUtama(), "UTAMA");
        panelKonten.add(buatPanelAlternatif(), "ALTERNATIF");
        panelKonten.add(buatPanelTabelSAW(), "TABEL_SAW");
        panelKonten.add(buatPanelMenuLaporan(), "LAPORAN"); // Panel Menu Laporan ditambahkan

        add(panelKonten, BorderLayout.CENTER);

        lblStatus.setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));
        add(lblStatus, BorderLayout.SOUTH);

        cardLayout.show(panelKonten, "UTAMA");
    }

    private JPanel buatSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(WARNA_SIDEBAR);
        sidebar.setPreferredSize(new Dimension(190, 0));
        sidebar.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Color.WHITE, 2),
            BorderFactory.createEmptyBorder(14, 14, 14, 14)
        ));

        JLabel lblLogo = new JLabel("<html><center><b>KELOMPOK TANI</b><br>DESA BOJA</center></html>", SwingConstants.CENTER);
        lblLogo.setAlignmentX(Component.CENTER_ALIGNMENT);
        lblLogo.setOpaque(true);
        lblLogo.setBackground(new Color(0x2E7D32));
        lblLogo.setForeground(Color.WHITE);
        lblLogo.setFont(new Font("SansSerif", Font.BOLD, 13));
        lblLogo.setPreferredSize(new Dimension(120, 120));
        lblLogo.setMaximumSize(new Dimension(120, 120));
        lblLogo.setBorder(BorderFactory.createLineBorder(Color.WHITE, 2));

        JButton btnUtama = buatTombolSidebar("Menu Utama");
        JButton btnAlternatif = buatTombolSidebar("Alternatif");
        JButton btnHitungSAW = buatTombolSidebar("Hitung SAW");
        JButton btnLaporan = buatTombolSidebar("Laporan");
        JButton btnKeluar = buatTombolSidebar("Keluar");

        btnUtama.addActionListener(e -> cardLayout.show(panelKonten, "UTAMA"));
        btnAlternatif.addActionListener(e -> {
            cardLayout.show(panelKonten, "ALTERNATIF");
            muatTabelAlternatif();
        });
        btnHitungSAW.addActionListener(e -> {
            cardLayout.show(panelKonten, "TABEL_SAW");
            aksiHitungRekomendasi();
        });
        btnLaporan.addActionListener(e -> cardLayout.show(panelKonten, "LAPORAN")); // Membuka panel menu laporan
        btnKeluar.addActionListener(e -> aksiGantiPeran());

        sidebar.add(lblLogo);
        sidebar.add(Box.createVerticalStrut(18));
        sidebar.add(btnUtama);
        sidebar.add(Box.createVerticalStrut(10));
        sidebar.add(btnAlternatif);
        sidebar.add(Box.createVerticalStrut(10));
        sidebar.add(btnHitungSAW);
        sidebar.add(Box.createVerticalStrut(10));
        sidebar.add(btnLaporan);
        sidebar.add(Box.createVerticalStrut(10));
        sidebar.add(btnKeluar);
        sidebar.add(Box.createVerticalGlue());

        return sidebar;
    }

    private JButton buatTombolSidebar(String teks) {
        JButton btn = new JButton(teks);
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        btn.setMaximumSize(new Dimension(160, 38));
        btn.setPreferredSize(new Dimension(160, 38));
        btn.setBackground(WARNA_TOMBOL_MENU);
        btn.setForeground(Color.BLACK);
        btn.setFont(new Font("SansSerif", Font.BOLD, 12));
        btn.setFocusPainted(false);
        return btn;
    }

    private JPanel buatPanelUtama() {
        JPanel root = new JPanel(new BorderLayout());
        Image gambarBackground = cariGambar(null, URL_FOTO_PENGGUNA);

        JPanel tengah = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (gambarBackground != null) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(
                        RenderingHints.KEY_INTERPOLATION,
                        RenderingHints.VALUE_INTERPOLATION_BILINEAR
                    );
                    g2.drawImage(gambarBackground, 0, 0, getWidth(), getHeight(), this);
                    g2.setColor(new Color(0, 0, 0, 105));
                    g2.fillRect(0, 0, getWidth(), getHeight());
                    g2.dispose();
                } else {
                    g.setColor(new Color(46, 125, 50));
                    g.fillRect(0, 0, getWidth(), getHeight());
                }
            }
        };

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.insets = new Insets(12, 20, 12, 20);

        JLabel lblSalam = new JLabel("SELAMAT DATANG", SwingConstants.CENTER);
        lblSalam.setForeground(Color.WHITE);
        lblSalam.setFont(new Font("SansSerif", Font.BOLD, 32));
        lblSalam.setOpaque(false);

        JLabel lblSub = new JLabel(
            "<html><div style='text-align:center;'>"
            + "di Sistem Pendukung Keputusan<br>"
            + "Pemilihan Bibit Unggul<br>"
            + "Tanaman Pangan (SAW)"
            + "</div></html>",
            SwingConstants.CENTER
        );
        lblSub.setForeground(Color.WHITE);
        lblSub.setFont(new Font("SansSerif", Font.BOLD, 23));
        lblSub.setOpaque(false);

        gbc.gridy = 0;
        tengah.add(lblSalam, gbc);

        gbc.gridy = 1;
        tengah.add(lblSub, gbc);

        root.add(tengah, BorderLayout.CENTER);
        return root;
    }

    private JPanel buatPanelMenuLaporan() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(WARNA_KONTEN);
        root.add(buatBannerJudul("LAPORAN KELOMPOK TANI DESA BOJA"), BorderLayout.NORTH);

        JPanel panelTombol = new JPanel(new GridBagLayout());
        panelTombol.setBackground(WARNA_KONTEN);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.insets = new Insets(12, 0, 12, 0);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JButton btn1 = buatTombolLaporan("1. Data Kriteria");
        JButton btn2 = buatTombolLaporan("2. Data Subkriteria");
        JButton btn3 = buatTombolLaporan("3. Data Alternatif");
        JButton btn4 = buatTombolLaporan("4. Laporan Rangking");

        // Aksi tombol laporan untuk menampilkan pop-up data masing-masing
        btn1.addActionListener(e -> tampilkanDialogLaporan("Data Kriteria Penilaian", muatTabelKriteriaData()));
        btn2.addActionListener(e -> tampilkanDialogLaporan("Data Subkriteria / Atribut", muatTabelSubkriteriaData()));
        btn3.addActionListener(e -> tampilkanDialogLaporan("Data Alternatif Bibit Pangan", muatTabelAlternatifData()));
        btn4.addActionListener(e -> {
            cardLayout.show(panelKonten, "TABEL_SAW");
            aksiHitungRekomendasi();
        });

        gbc.gridy = 0; panelTombol.add(btn1, gbc);
        gbc.gridy = 1; panelTombol.add(btn2, gbc);
        gbc.gridy = 2; panelTombol.add(btn3, gbc);
        gbc.gridy = 3; panelTombol.add(btn4, gbc);

        root.add(panelTombol, BorderLayout.CENTER);
        return root;
    }

    private JButton buatTombolLaporan(String teks) {
        JButton btn = new JButton(teks);
        btn.setPreferredSize(new Dimension(380, 50));
        btn.setBackground(new Color(0x39FF14));
        btn.setForeground(Color.BLACK);
        btn.setFont(new Font("SansSerif", Font.BOLD, 15));
        btn.setFocusPainted(false);
        return btn;
    }

    private void tampilkanDialogLaporan(String judul, JTable tabelLaporan) {
        JDialog dialog = new JDialog(this, judul, true);
        dialog.setSize(750, 420);
        dialog.setLocationRelativeTo(this);
        tabelLaporan.setRowHeight(26);
        dialog.add(new JScrollPane(tabelLaporan));
        dialog.setVisible(true);
    }

    private JTable muatTabelKriteriaData() {
        String[] kolom = {"No", "Kode Kriteria", "Nama Kriteria", "Atribut", "Bobot"};
        Object[][] data = {
            {"1", "C1", "Potensi Hasil", "Benefit", "35%"},
            {"2", "C2", "Ketahanan Hama", "Benefit", "30%"},
            {"3", "C3", "Umur Panen", "Cost", "20%"},
            {"4", "C4", "Biaya Benih", "Cost", "15%"}
        };
        return new JTable(new javax.swing.table.DefaultTableModel(data, kolom));
    }

    private JTable muatTabelSubkriteriaData() {
        String[] kolom = {"No", "Kriteria", "Skala Penilaian", "Keterangan / Bobot Nilai"};
        Object[][] data = {
            {"1", "C1 (Potensi Hasil)", "> 10 ton/ha", "Sangat Tinggi (Skor 5)"},
            {"2", "C1 (Potensi Hasil)", "8 - 10 ton/ha", "Tinggi (Skor 4)"},
            {"3", "C2 (Ketahanan Hama)", "Sangat Tahan", "Skor 9 - 10"},
            {"4", "C2 (Ketahanan Hama)", "Cukup Tahan", "Skor 7 - 8"},
            {"5", "C3 (Umur Panen)", "< 90 Hari", "Sangat Cepat (Skor 5)"},
            {"6", "C4 (Biaya Benih)", "< Rp 15.000", "Sangat Murah (Skor 5)"}
        };
        return new JTable(new javax.swing.table.DefaultTableModel(data, kolom));
    }

    private JTable muatTabelAlternatifData() {
        try {
            List<Bibit> daftarBibit = kontrol.muatSemuaBibit();
            String[] kolom = {"Kode", "Nama Varietas", "Potensi Hasil", "Ketahanan Hama", "Umur Panen", "Biaya", "Jenis Tanaman"};
            Object[][] data = new Object[daftarBibit.size()][7];
            for (int i = 0; i < daftarBibit.size(); i++) {
                Bibit b = daftarBibit.get(i);
                data[i][0] = b.getKodeBibit();
                data[i][1] = b.getNamaBibit();
                data[i][2] = b.getPotensiHasil();
                data[i][3] = b.getKetahananHama();
                data[i][4] = b.getUmurPanen();
                data[i][5] = b.getBiayaBenih();
                data[i][6] = b.getJenisTanaman();
            }
            return new JTable(new javax.swing.table.DefaultTableModel(data, kolom));
        } catch (Exception e) {
            return new JTable();
        }
    }

    private JPanel buatPanelAlternatif() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(WARNA_KONTEN);
        root.add(buatBannerJudul("MANAJEMEN ALTERNATIF BIBIT PANGAN"), BorderLayout.NORTH);

        JPanel panelForm = new JPanel(new GridBagLayout());
        panelForm.setBackground(WARNA_KONTEN);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 6, 4, 6);
        gbc.anchor = GridBagConstraints.WEST;

        tambahBarisForm(panelForm, gbc, 0, "Kode Alternatif", txtKodeAlternatif, false);
        tambahBarisForm(panelForm, gbc, 1, "Nama Varietas", txtNamaVarietas, false);
        tambahBarisForm(panelForm, gbc, 2, "Potensi Hasil (ton/ha)", txtPotensiHasil, true);
        tambahBarisForm(panelForm, gbc, 3, "Ketahanan Hama (1-10)", txtKetahananHama, true);
        tambahBarisForm(panelForm, gbc, 4, "Umur Panen (hari)", txtUmurPanen, true);
        tambahBarisForm(panelForm, gbc, 5, "Biaya Benih (ribu Rp/kg)", txtBiayaBenih, true);
        tambahBarisForm(panelForm, gbc, 6, "Jenis Tanaman", txtJenisTanaman, true);

        muatTabelKecilKriteria();

        gbc.gridx = 2; gbc.gridy = 0; gbc.gridheight = 7;
        gbc.fill = GridBagConstraints.BOTH;
        JScrollPane scrollKecil = new JScrollPane(tabelAlternatifKecil);
        scrollKecil.setPreferredSize(new Dimension(320, 150));
        panelForm.add(scrollKecil, gbc);

        JPanel panelTombolAksi = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 6));
        panelTombolAksi.setBackground(WARNA_KONTEN);
        
        JButton btnSimpan = new JButton("SIMPAN");
        JButton btnUbah = new JButton("UBAH");
        JButton btnHapus = new JButton("HAPUS");
        JButton btnBatal = new JButton("BATAL");

        btnSimpan.addActionListener(e -> aksiSimpanAlternatif());
        btnUbah.addActionListener(e -> aksiUbahAlternatif());
        btnHapus.addActionListener(e -> aksiHapusAlternatif());
        btnBatal.addActionListener(e -> aksiBersihkanForm());

        tabelAlternatifUtama.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int baris = tabelAlternatifUtama.getSelectedRow();
                if (baris != -1) {
                    txtKodeAlternatif.setText(tabelAlternatifUtama.getValueAt(baris, 0).toString());
                    txtNamaVarietas.setText(tabelAlternatifUtama.getValueAt(baris, 1).toString());
                    txtPotensiHasil.setText(tabelAlternatifUtama.getValueAt(baris, 2).toString());
                    txtKetahananHama.setText(tabelAlternatifUtama.getValueAt(baris, 3).toString());
                    txtUmurPanen.setText(tabelAlternatifUtama.getValueAt(baris, 4).toString());
                    txtBiayaBenih.setText(tabelAlternatifUtama.getValueAt(baris, 5).toString());
                    txtJenisTanaman.setText(tabelAlternatifUtama.getValueAt(baris, 6).toString());
                }
            }
        });

        panelTombolAksi.add(btnSimpan);
        panelTombolAksi.add(btnUbah);
        panelTombolAksi.add(btnHapus);
        panelTombolAksi.add(btnBatal);

        JPanel panelAtasKonten = new JPanel(new BorderLayout());
        panelAtasKonten.setBackground(WARNA_KONTEN);
        panelAtasKonten.add(panelForm, BorderLayout.CENTER);
        panelAtasKonten.add(panelTombolAksi, BorderLayout.SOUTH);

        JScrollPane scrollUtama = new JScrollPane(tabelAlternatifUtama);
        scrollUtama.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        JPanel panelTengah = new JPanel(new BorderLayout());
        panelTengah.setBackground(WARNA_KONTEN);
        panelTengah.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        panelTengah.add(panelAtasKonten, BorderLayout.NORTH);
        panelTengah.add(scrollUtama, BorderLayout.CENTER);

        root.add(panelTengah, BorderLayout.CENTER);
        return root;
    }

    private void muatTabelKecilKriteria() {
        String[] kolomKecil = {"Kriteria", "Atribut", "Bobot"};
        Object[][] dataKecil = {
            {"Potensi Hasil", "C1 (Benefit)", "35%"},
            {"Ketahanan Hama", "C2 (Benefit)", "30%"},
            {"Umur Panen", "C3 (Cost)", "20%"},
            {"Biaya Benih", "C4 (Cost)", "15%"}
        };
        tabelAlternatifKecil.setModel(new javax.swing.table.DefaultTableModel(dataKecil, kolomKecil));
    }

    private void aksiSimpanAlternatif() {
        try {
            String kode = txtKodeAlternatif.getText().trim();
            String nama = txtNamaVarietas.getText().trim();
            double hasil = Double.parseDouble(txtPotensiHasil.getText().trim());
            double ketahanan = Double.parseDouble(txtKetahananHama.getText().trim());
            int umur = Integer.parseInt(txtUmurPanen.getText().trim());
            double biaya = Double.parseDouble(txtBiayaBenih.getText().trim());
            String jenis = txtJenisTanaman.getText().trim();

            if (kode.isEmpty() || nama.isEmpty() || jenis.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Kode, Nama Varietas, dan Jenis Tanaman wajib diisi.", "Peringatan", JOptionPane.WARNING_MESSAGE);
                return;
            }

            Bibit bibitBaru = new Bibit(kode, nama, jenis, hasil, ketahanan, umur, biaya, 0.0);
            kontrol.simpanBibit(bibitBaru);

            JOptionPane.showMessageDialog(this, "Data alternatif berhasil disimpan!", "Sukses", JOptionPane.INFORMATION_MESSAGE);
            muatTabelAlternatif();
            aksiBersihkanForm();

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Pastikan Potensi Hasil, Ketahanan, Umur, dan Biaya berupa angka yang valid.", "Format Angka Salah", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Gagal menyimpan data: " + ex.getMessage(), "Kesalahan Basis Data", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void aksiUbahAlternatif() {
        try {
            String kode = txtKodeAlternatif.getText().trim();
            String nama = txtNamaVarietas.getText().trim();
            double hasil = Double.parseDouble(txtPotensiHasil.getText().trim());
            double ketahanan = Double.parseDouble(txtKetahananHama.getText().trim());
            int umur = Integer.parseInt(txtUmurPanen.getText().trim());
            double biaya = Double.parseDouble(txtBiayaBenih.getText().trim());
            String jenis = txtJenisTanaman.getText().trim();

            if (kode.isEmpty() || nama.isEmpty() || jenis.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Pilih data pada tabel atau pastikan Kode terisi untuk diubah.", "Peringatan", JOptionPane.WARNING_MESSAGE);
                return;
            }

            Bibit bibitUbah = new Bibit(kode, nama, jenis, hasil, ketahanan, umur, biaya, 0.0);
            kontrol.ubahBibit(bibitUbah);

            JOptionPane.showMessageDialog(this, "Data alternatif berhasil diubah!", "Sukses", JOptionPane.INFORMATION_MESSAGE);
            muatTabelAlternatif();
            aksiBersihkanForm();

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Pastikan Potensi Hasil, Ketahanan, Umur, dan Biaya berupa angka yang valid.", "Format Angka Salah", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Gagal mengubah data: " + ex.getMessage(), "Kesalahan Basis Data", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void aksiHapusAlternatif() {
        try {
            int barisPilih = tabelAlternatifUtama.getSelectedRow();
            String kode = "";
            
            if (barisPilih != -1) {
                kode = tabelAlternatifUtama.getValueAt(barisPilih, 0).toString();
            } else {
                kode = txtKodeAlternatif.getText().trim();
            }

            if (kode.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Pilih baris pada tabel di bawah atau isi Kode Alternatif yang ingin dihapus.", "Peringatan", JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            int konfirmasi = JOptionPane.showConfirmDialog(this, "Yakin ingin menghapus alternatif dengan kode " + kode + "?", "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION);
            if (konfirmasi == JOptionPane.YES_OPTION) {
                kontrol.hapusBibit(kode);
                JOptionPane.showMessageDialog(this, "Data berhasil dihapus.", "Sukses", JOptionPane.INFORMATION_MESSAGE);
                muatTabelAlternatif();
                aksiBersihkanForm();
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Gagal menghapus data: " + ex.getMessage(), "Kesalahan", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void aksiBersihkanForm() {
        txtKodeAlternatif.setText("");
        txtNamaVarietas.setText("");
        txtPotensiHasil.setText("");
        txtKetahananHama.setText("");
        txtUmurPanen.setText("");
        txtBiayaBenih.setText("");
        txtJenisTanaman.setText("");
        tabelAlternatifUtama.clearSelection();
    }

    private void muatTabelAlternatif() {
        try {
            List<Bibit> daftarBibit = kontrol.muatSemuaBibit();
            String[] kolom = {"Kode Alternatif", "Nama Varietas", "Potensi Hasil (ton/ha)", "Ketahanan Hama", "Umur Panen (hr)", "Biaya (rb)", "Jenis Tanaman"};
            Object[][] data = new Object[daftarBibit.size()][7];

            for (int i = 0; i < daftarBibit.size(); i++) {
                Bibit b = daftarBibit.get(i);
                data[i][0] = b.getKodeBibit();
                data[i][1] = b.getNamaBibit();
                data[i][2] = b.getPotensiHasil();
                data[i][3] = b.getKetahananHama();
                data[i][4] = b.getUmurPanen();
                data[i][5] = b.getBiayaBenih();
                data[i][6] = b.getJenisTanaman();
            }

            tabelAlternatifUtama.setModel(new javax.swing.table.DefaultTableModel(data, kolom));
        } catch (Exception ex) {
            // Tangani error muat tabel
        }
    }

    private void tambahBarisForm(JPanel panel, GridBagConstraints gbc, int baris, String labelText, JTextField textField, boolean pakaiTombolCari) {
        gbc.gridx = 0; gbc.gridy = baris;
        JLabel lbl = new JLabel(labelText);
        lbl.setForeground(Color.WHITE);
        panel.add(lbl, gbc);

        if (pakaiTombolCari) {
            JPanel subPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 2, 0));
            subPanel.setBackground(WARNA_KONTEN);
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

    private JPanel buatPanelTabelSAW() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(WARNA_KONTEN);
        root.add(buatBannerJudul("PERHITUNGAN REKOMENDASI SAW"), BorderLayout.NORTH);

        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        toolbar.setBackground(WARNA_KONTEN);

        JButton btnProses = new JButton("Proses SAW");
        btnProses.addActionListener(e -> aksiHitungRekomendasi());
        txtCari.addActionListener(e -> aksiHitungRekomendasi());

        JLabel lblTanaman = new JLabel("Komoditas:");
        lblTanaman.setForeground(Color.WHITE);
        JLabel lblCari = new JLabel("Cari Varietas:");
        lblCari.setForeground(Color.WHITE);

        toolbar.add(lblTanaman);
        toolbar.add(cmbTanaman);
        toolbar.add(lblCari);
        toolbar.add(txtCari);
        toolbar.add(btnProses);

        JPanel panelBobot = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        panelBobot.setBackground(new Color(0x4D7C0F));
        JLabel lblPrioritas = new JLabel("Prioritas (%) -> Hasil (C1):");
        lblPrioritas.setForeground(Color.WHITE);
        JLabel lblKet = new JLabel("Ketahanan (C2):");
        lblKet.setForeground(Color.WHITE);
        JLabel lblUmur = new JLabel("Umur Cepat (C3):");
        lblUmur.setForeground(Color.WHITE);
        JLabel lblBiaya = new JLabel("Biaya Murah (C4):");
        lblBiaya.setForeground(Color.WHITE);

        panelBobot.add(lblPrioritas);
        panelBobot.add(txtBobotHasil);
        panelBobot.add(lblKet);
        panelBobot.add(txtBobotHama);
        panelBobot.add(lblUmur);
        panelBobot.add(txtBobotUmur);
        panelBobot.add(lblBiaya);
        panelBobot.add(txtBobotBiaya);

        JPanel panelAtasKonten = new JPanel(new BorderLayout());
        panelAtasKonten.add(toolbar, BorderLayout.NORTH);
        panelAtasKonten.add(panelBobot, BorderLayout.SOUTH);

        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabel.setRowHeight(26);

        JPanel panelTengah = new JPanel(new BorderLayout());
        panelTengah.setBackground(WARNA_KONTEN);
        panelTengah.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        panelTengah.add(panelAtasKonten, BorderLayout.NORTH);
        panelTengah.add(new JScrollPane(tabel), BorderLayout.CENTER);

        root.add(panelTengah, BorderLayout.CENTER);
        return root;
    }

    private JPanel buatBannerJudul(String teksJudul) {
        JPanel banner = new JPanel(new BorderLayout());
        banner.setBackground(WARNA_SIDEBAR);
        banner.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Color.WHITE, 2),
            BorderFactory.createEmptyBorder(10, 16, 10, 16)
        ));
        JLabel judul = new JLabel(teksJudul, SwingConstants.CENTER);
        judul.setForeground(Color.WHITE);
        judul.setFont(new Font("SansSerif", Font.BOLD, 18));
        banner.add(judul, BorderLayout.CENTER);
        return banner;
    }

    private Image cariGambar(String namaBerkas, String urlCadangan) {
        if (namaBerkas != null && !namaBerkas.isBlank()) {
            String[] kandidatLokasi = {
                namaBerkas,
                "src/" + namaBerkas,
                "img/" + namaBerkas,
                "resources/" + namaBerkas,
                "src/resources/" + namaBerkas,
                "src/gui/" + namaBerkas
            };
            for (String lokasi : kandidatLokasi) {
                File f = new File(lokasi);
                if (f.exists() && f.isFile()) {
                    try {
                        BufferedImage img = ImageIO.read(f);
                        if (img != null) {
                            return img;
                        }
                    } catch (Exception ignored) {
                        ImageIcon icon = new ImageIcon(f.getAbsolutePath());
                        if (icon.getIconWidth() > 0) {
                            return icon.getImage();
                        }
                    }
                }
                URL url = getClass().getResource("/" + lokasi);
                if (url != null) {
                    try {
                        BufferedImage img = ImageIO.read(url);
                        if (img != null) {
                            return img;
                        }
                    } catch (Exception ignored) {
                        ImageIcon icon = new ImageIcon(url);
                        if (icon.getIconWidth() > 0) {
                            return icon.getImage();
                        }
                    }
                }
            }
        }

        if (urlCadangan != null && !urlCadangan.isBlank()) {
            try {
                URL targetUrl = new URL(urlCadangan);
                HttpURLConnection conn = (HttpURLConnection) targetUrl.openConnection();
                conn.setConnectTimeout(4000);
                conn.setReadTimeout(4000);
                conn.setRequestProperty("User-Agent", "Mozilla/5.0");
                try (var inputStream = conn.getInputStream()) {
                    BufferedImage img = ImageIO.read(inputStream);
                    if (img != null) {
                        return img;
                    }
                }
            } catch (Exception ignored) {
                // Offline fallback
            }
        }
        return null;
    }

    private BobotPengguna ambilBobotDariForm() {
        double h = Double.parseDouble(txtBobotHasil.getText().trim());
        double k = Double.parseDouble(txtBobotHama.getText().trim());
        double u = Double.parseDouble(txtBobotUmur.getText().trim());
        double b = Double.parseDouble(txtBobotBiaya.getText().trim());
        return new BobotPengguna(h, k, u, b);
    }

    private void aksiHitungRekomendasi() {
        try {
            String tanaman = (String) cmbTanaman.getSelectedItem();
            String kata = txtCari.getText();
            BobotPengguna bobot = ambilBobotDariForm();
            List<Bibit> hasil = kontrol.hitungRekomendasi(tanaman, kata, bobot);
            modelTabel.muat(hasil);
            tampilkanRingkasanTerbaik(hasil);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(
                this,
                "Nilai bobot prioritas harus berupa angka (contoh: 35, 30, 20, 15).",
                "Masukan Bobot Tidak Valid",
                JOptionPane.WARNING_MESSAGE
            );
        } catch (KesalahanAplikasiException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Kesalahan", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void tampilkanRingkasanTerbaik(List<Bibit> hasil) {
        if (hasil.isEmpty()) {
            lblStatus.setText(" Tidak ada data bibit yang sesuai dengan filter.");
            return;
        }
        Bibit terbaik = hasil.get(0);
        lblStatus.setText(String.format(
            " Rekomendasi Terbaik: %s (%s) | Skor SAW: %.4f | Total Kandidat: %d",
            terbaik.getNamaBibit(), terbaik.getKodeBibit(), terbaik.getSkorSaw(), hasil.size()
        ));
    }

   private void aksiGantiPeran() {
        dispose();
        // Kirimkan KontrolBibit yang membawa DAO aktif agar tidak null
        layanan.LayananSPKBibit layanan = new layanan.LayananSPKBibit();
        KontrolBibit kb = new KontrolBibit(kontrol.getDao(), layanan);
        new JendelaMasuk(kb).setVisible(true);
    }
}