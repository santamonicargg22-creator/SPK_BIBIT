package gui;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.io.File;
import java.net.HttpURLConnection;
import java.net.URL;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;
import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import layanan.PemantauStatusSistem;
import model.Kriteria;
import eksepsi.KesalahanAplikasiException;

/**
 * Jendela khusus Admin dengan menu Utama, Kriteria, dan Subkriteria.
 *
 * @author Lenovo Thinkpad
 */
public class JendelaAdmin extends JFrame {
    private static final Color WARNA_SIDEBAR = new Color(0x8B9A1B);
    private static final Color WARNA_KONTEN = new Color(0x00A600);
    private static final Color WARNA_TOMBOL_MENU = new Color(0x39FF14);

    private static final String URL_FOTO_ADMIN =
    "https://rricoid-assets.obs.ap-southeast-4.myhuaweicloud.com/berita/63/1672914820-perusahaan-benih-padi-jagung-jatim.jpg";
    private final transient KontrolBibit kontrol;
    private final transient PemantauStatusSistem pemantau;
    private final JLabel lblStatus = new JLabel(" Siap | Mode Admin");

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel panelKonten = new JPanel(cardLayout);

    // Komponen Menu Kriteria
    private final JTextField txtKodeKriteria = new JTextField(18);
    private final JComboBox<String> cmbNamaKriteria = new JComboBox<>(new String[]{
        "--Pilih--",
        "Potensi Hasil",
        "Ketahanan Hama",
        "Umur Panen",
        "Biaya Benih"
    });
    private final JComboBox<String> cmbBobotKriteria = new JComboBox<>(new String[]{
        "--Pilih--",
        "5 - Sangat Tinggi (0.35)",
        "4 - Tinggi (0.30)",
        "3 - Cukup (0.20)",
        "2 - Rendah (0.15)",
        "1 - Sangat Rendah (0.10)"
    });
    private final DefaultTableModel modelTabelKriteria = new DefaultTableModel(
        new Object[]{"Kode Kriteria", "Nama Kriteria", "Bobot Kriteria"}, 0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tabelKriteria = new JTable(modelTabelKriteria);
    private final List<Kriteria> daftarKriteria = new ArrayList<>();
    private int barisKriteriaTerpilih = -1;

    // Komponen Menu Subkriteria
    private final JTextField txtKodeSub = new JTextField(18);
    private final JComboBox<String> cmbJenisKriteriaSub = new JComboBox<>(new String[]{"--Pilih--"});
    private final JTextField txtNamaSub = new JTextField(18);
    private final JComboBox<String> cmbBobotSub = new JComboBox<>(new String[]{
        "--Pilih--",
        "5 - Sangat Tinggi",
        "4 - Tinggi",
        "3 - Cukup",
        "2 - Rendah",
        "1 - Sangat Rendah"
    });
    private final DefaultTableModel modelTabelSub = new DefaultTableModel(
        new Object[]{"Kode Subkriteria", "Kriteria", "Subkriteria", "Bobot Subkriteria"}, 0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tabelSub = new JTable(modelTabelSub);
    private int barisSubTerpilih = -1;

    public JendelaAdmin(KontrolBibit kontrol) {
        super("SPK-BIBIT - Panel Admin");
        this.kontrol = kontrol;
        susunTampilan();
        muatDataAwal();

        pemantau = new PemantauStatusSistem(
            15000,
            pesan -> SwingUtilities.invokeLater(() -> lblStatus.setText(" " + pesan))
        );
        pemantau.mulai();

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1020, 620);
        setMinimumSize(new Dimension(880, 540));
        setLocationRelativeTo(null);
    }

    private void susunTampilan() {
        setLayout(new BorderLayout());
        add(buatSidebar(), BorderLayout.WEST);

        panelKonten.add(buatPanelUtama(), "UTAMA");
        panelKonten.add(buatPanelKriteria(), "KRITERIA");
        panelKonten.add(buatPanelSubkriteria(), "SUBKRITERIA");

        add(panelKonten, BorderLayout.CENTER);

        lblStatus.setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));
        add(lblStatus, BorderLayout.SOUTH);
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

        JLabel lblLogo = new JLabel("ADMIN SPK", SwingConstants.CENTER);
        lblLogo.setAlignmentX(Component.CENTER_ALIGNMENT);
        lblLogo.setOpaque(true);
        lblLogo.setBackground(new Color(0x2E7D32));
        lblLogo.setForeground(Color.WHITE);
        lblLogo.setFont(new Font("SansSerif", Font.BOLD, 16));
        lblLogo.setPreferredSize(new Dimension(120, 120));
        lblLogo.setMaximumSize(new Dimension(120, 120));
        lblLogo.setBorder(BorderFactory.createLineBorder(Color.WHITE, 2));

        JButton btnUtama = buatTombolSidebar("Menu Utama");
        JButton btnKriteria = buatTombolSidebar("Kriteria");
        JButton btnSubkriteria = buatTombolSidebar("Subkriteria");
        JButton btnKeluar = buatTombolSidebar("Keluar");

        btnUtama.addActionListener(e -> cardLayout.show(panelKonten, "UTAMA"));
        btnKriteria.addActionListener(e -> {
            cardLayout.show(panelKonten, "KRITERIA");
            muatKriteria();
        });
        btnSubkriteria.addActionListener(e -> {
            cardLayout.show(panelKonten, "SUBKRITERIA");
            sinkronKriteriaKeSub();
        });
        btnKeluar.addActionListener(e -> aksiGantiPeran());

        sidebar.add(lblLogo);
        sidebar.add(Box.createVerticalStrut(22));
        sidebar.add(btnUtama);
        sidebar.add(Box.createVerticalStrut(12));
        sidebar.add(btnKriteria);
        sidebar.add(Box.createVerticalStrut(12));
        sidebar.add(btnSubkriteria);
        sidebar.add(Box.createVerticalStrut(12));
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
        btn.setFont(new Font("SansSerif", Font.BOLD, 13));
        btn.setFocusPainted(false);
        return btn;
    }


private JPanel buatPanelUtama() {

    JPanel root = new JPanel(new BorderLayout());

    // Memuat foto sebagai background
    Image gambarBackground = cariGambar(null, URL_FOTO_ADMIN);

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

                g2.drawImage(
                    gambarBackground,
                    0, 0,
                    getWidth(),
                    getHeight(),
                    this
                );

                // Lapisan gelap agar tulisan mudah dibaca
                g2.setColor(new Color(0, 0, 0, 105));
                g2.fillRect(
                    0, 0,
                    getWidth(),
                    getHeight()
                );

                g2.dispose();

            } else {
                g.setColor(new Color(46, 125, 50));
                g.fillRect(
                    0, 0,
                    getWidth(),
                    getHeight()
                );
            }
        }
    };

    GridBagConstraints gbc = new GridBagConstraints();

    gbc.gridx = 0;
    gbc.anchor = GridBagConstraints.CENTER;
    gbc.insets = new Insets(12, 20, 12, 20);

    // Tulisan SELAMAT DATANG
    JLabel lblSalam = new JLabel(
        "SELAMAT DATANG",
        SwingConstants.CENTER
    );

    lblSalam.setForeground(Color.WHITE);
    lblSalam.setFont(
        new Font("SansSerif", Font.BOLD, 32)
    );
    lblSalam.setOpaque(false);

    // Tulisan judul sistem
    JLabel lblSub = new JLabel(
        "<html><div style='text-align:center;'>"
        + "di Sistem Pendukung Keputusan<br>"
        + "Pemilihan Bibit Unggul<br>"
        + "Tanaman Pangan (SAW)"
        + "</div></html>",
        SwingConstants.CENTER
    );

    lblSub.setForeground(Color.WHITE);
    lblSub.setFont(
        new Font("SansSerif", Font.BOLD, 23)
    );
    lblSub.setOpaque(false);

    // Menampilkan tulisan di tengah background
    gbc.gridy = 0;
    tengah.add(lblSalam, gbc);

    gbc.gridy = 1;
    tengah.add(lblSub, gbc);

    root.add(tengah, BorderLayout.CENTER);

    return root;
}
        private ImageIcon muatIkonDiskalakan(
        String namaBerkas,
        String urlCadangan,
        int lebar,
        int tinggi,
        String teksCadangan
    ) {
        Image gambar = cariGambar(namaBerkas, urlCadangan);
        if (gambar != null) {
            Image skala = gambar.getScaledInstance(lebar, tinggi, Image.SCALE_SMOOTH);
            return new ImageIcon(skala);
        }

        BufferedImage placeholder = new BufferedImage(lebar, tinggi, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = placeholder.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(new Color(0x2E7D32));
        g2.fillRoundRect(2, 2, lebar - 4, tinggi - 4, 16, 16);
        g2.setColor(Color.WHITE);
        g2.setFont(new Font("SansSerif", Font.BOLD, 13));
        FontMetrics fm = g2.getFontMetrics();
        int x = (lebar - fm.stringWidth(teksCadangan)) / 2;
        int y = ((tinggi - fm.getHeight()) / 2) + fm.getAscent();
        g2.drawString(teksCadangan, x, y);
        g2.dispose();
        return new ImageIcon(placeholder);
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

            URL urlLokal = getClass().getResource(namaBerkas);
            if (urlLokal != null) {
                try {
                    BufferedImage img = ImageIO.read(urlLokal);
                    if (img != null) {
                        return img;
                    }
                } catch (Exception ignored) {
                    ImageIcon icon = new ImageIcon(urlLokal);
                    if (icon.getIconWidth() > 0) {
                        return icon.getImage();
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
                // Jika offline atau gagal diunduh, gunakan placeholder
            }
        }

        return null;
    }

    private JPanel buatPanelKriteria() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(WARNA_KONTEN);
        root.add(buatBannerJudul("KRITERIA DAN BOBOT"), BorderLayout.NORTH);

        JPanel area = new JPanel(new GridBagLayout());
        area.setBackground(WARNA_KONTEN);
        area.setBorder(BorderFactory.createEmptyBorder(16, 24, 16, 24));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(7, 8, 7, 8);
        gbc.anchor = GridBagConstraints.WEST;

        txtKodeKriteria.setEditable(false);
        txtKodeKriteria.setBackground(new Color(0xE0E0E0));

        JLabel lblKode = buatLabelForm("Kode Kriteria");
        JLabel lblNama = buatLabelForm("Nama Kriteria");
        JLabel lblBobot = buatLabelForm("Bobot Kriteria");

        gbc.gridx = 0; gbc.gridy = 0; area.add(lblKode, gbc);
        gbc.gridx = 1; gbc.gridy = 0; area.add(txtKodeKriteria, gbc);

        gbc.gridx = 0; gbc.gridy = 1; area.add(lblNama, gbc);
        gbc.gridx = 1; gbc.gridy = 1; area.add(cmbNamaKriteria, gbc);

        gbc.gridx = 0; gbc.gridy = 2; area.add(lblBobot, gbc);
        gbc.gridx = 1; gbc.gridy = 2; area.add(cmbBobotKriteria, gbc);

        JPanel panelKet = buatPanelKeterangan();
        gbc.gridx = 2; gbc.gridy = 0; gbc.gridheight = 3;
        gbc.insets = new Insets(4, 36, 4, 8);
        area.add(panelKet, gbc);
        gbc.gridheight = 1;

        JPanel panelTombol = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 6));
        panelTombol.setOpaque(false);

        JButton btnSimpan = buatTombolAksi("SIMPAN");
        JButton btnUbah = buatTombolAksi("UBAH");
        JButton btnHapus = buatTombolAksi("HAPUS");
        JButton btnBatal = buatTombolAksi("BATAL");

        btnSimpan.addActionListener(e -> simpanKriteria());
        btnUbah.addActionListener(e -> ubahKriteria());
        btnHapus.addActionListener(e -> hapusKriteria());
        btnBatal.addActionListener(e -> resetFormKriteria());

        panelTombol.add(btnSimpan);
        panelTombol.add(btnUbah);
        panelTombol.add(btnHapus);
        panelTombol.add(btnBatal);

        gbc.gridx = 1; gbc.gridy = 3; gbc.gridwidth = 2;
        gbc.insets = new Insets(10, 8, 10, 8);
        area.add(panelTombol, gbc);

        tabelKriteria.setRowHeight(24);
        tabelKriteria.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabelKriteria.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = tabelKriteria.getSelectedRow();
                if (row >= 0) {
                    pilihBarisKriteria(row);
                }
            }
        });

        JScrollPane scrollTabel = new JScrollPane(tabelKriteria);
        scrollTabel.setPreferredSize(new Dimension(680, 180));

        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 3;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weightx = 1.0; gbc.weighty = 1.0;
        area.add(scrollTabel, gbc);

        root.add(area, BorderLayout.CENTER);
        return root;
    }

    private JPanel buatPanelSubkriteria() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(WARNA_KONTEN);
        root.add(buatBannerJudul("SUBKRITERIA"), BorderLayout.NORTH);

        JPanel area = new JPanel(new GridBagLayout());
        area.setBackground(WARNA_KONTEN);
        area.setBorder(BorderFactory.createEmptyBorder(16, 24, 16, 24));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 8, 6, 8);
        gbc.anchor = GridBagConstraints.WEST;

        txtKodeSub.setEditable(false);
        txtKodeSub.setBackground(new Color(0xE0E0E0));

        JLabel lblKodeSub = buatLabelForm("Kode Subkriteria");
        JLabel lblJenis = buatLabelForm("Jenis Kriteria");
        JLabel lblSub = buatLabelForm("Subkriteria");
        JLabel lblBobotSub = buatLabelForm("Bobot Subkriteria");

        gbc.gridx = 0; gbc.gridy = 0; area.add(lblKodeSub, gbc);
        gbc.gridx = 1; gbc.gridy = 0; area.add(txtKodeSub, gbc);

        gbc.gridx = 0; gbc.gridy = 1; area.add(lblJenis, gbc);
        gbc.gridx = 1; gbc.gridy = 1; area.add(cmbJenisKriteriaSub, gbc);

        gbc.gridx = 0; gbc.gridy = 2; area.add(lblSub, gbc);
        gbc.gridx = 1; gbc.gridy = 2; area.add(txtNamaSub, gbc);

        gbc.gridx = 0; gbc.gridy = 3; area.add(lblBobotSub, gbc);
        gbc.gridx = 1; gbc.gridy = 3; area.add(cmbBobotSub, gbc);

        JPanel panelKet = buatPanelKeterangan();
        gbc.gridx = 2; gbc.gridy = 0; gbc.gridheight = 4;
        gbc.insets = new Insets(4, 36, 4, 8);
        area.add(panelKet, gbc);
        gbc.gridheight = 1;

        JPanel panelTombol = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 6));
        panelTombol.setOpaque(false);

        JButton btnSimpan = buatTombolAksi("SIMPAN");
        JButton btnUbah = buatTombolAksi("UBAH");
        JButton btnHapus = buatTombolAksi("HAPUS");
        JButton btnBatal = buatTombolAksi("BATAL");

        btnSimpan.addActionListener(e -> simpanSubkriteria());
        btnUbah.addActionListener(e -> ubahSubkriteria());
        btnHapus.addActionListener(e -> hapusSubkriteria());
        btnBatal.addActionListener(e -> resetFormSubkriteria());

        panelTombol.add(btnSimpan);
        panelTombol.add(btnUbah);
        panelTombol.add(btnHapus);
        panelTombol.add(btnBatal);

        gbc.gridx = 1; gbc.gridy = 4; gbc.gridwidth = 2;
        gbc.insets = new Insets(8, 8, 8, 8);
        area.add(panelTombol, gbc);

        tabelSub.setRowHeight(24);
        tabelSub.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabelSub.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = tabelSub.getSelectedRow();
                if (row >= 0) {
                    pilihBarisSub(row);
                }
            }
        });

        JScrollPane scrollTabel = new JScrollPane(tabelSub);
        scrollTabel.setPreferredSize(new Dimension(680, 175));

        gbc.gridx = 0; gbc.gridy = 5; gbc.gridwidth = 3;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weightx = 1.0; gbc.weighty = 1.0;
        area.add(scrollTabel, gbc);

        root.add(area, BorderLayout.CENTER);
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

    private JLabel buatLabelForm(String teks) {
        JLabel lbl = new JLabel(teks);
        lbl.setForeground(Color.BLACK);
        lbl.setFont(new Font("SansSerif", Font.BOLD, 13));
        return lbl;
    }

    private JButton buatTombolAksi(String teks) {
        JButton btn = new JButton(teks);
        btn.setBackground(Color.WHITE);
        btn.setForeground(Color.BLACK);
        btn.setFont(new Font("SansSerif", Font.BOLD, 11));
        btn.setPreferredSize(new Dimension(88, 30));
        return btn;
    }

    private JPanel buatPanelKeterangan() {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setOpaque(false);

        JLabel judul = new JLabel("Keterangan");
        judul.setForeground(Color.BLACK);
        judul.setFont(new Font("SansSerif", Font.BOLD, 13));

        String[] baris = {
            "Sangat Tinggi   = 5",
            "Tinggi            = 4",
            "Cukup             = 3",
            "Rendah           = 2",
            "Sangat Rendah = 1"
        };

        p.add(judul);
        p.add(Box.createVerticalStrut(6));
        for (String b : baris) {
            JLabel l = new JLabel(b);
            l.setForeground(Color.BLACK);
            l.setFont(new Font("SansSerif", Font.BOLD, 12));
            p.add(l);
            p.add(Box.createVerticalStrut(2));
        }
        return p;
    }

    private void muatDataAwal() {
        muatKriteria();
        resetFormSubkriteria();
    }

    private void muatKriteria() {
        daftarKriteria.clear();
        modelTabelKriteria.setRowCount(0);
        DecimalFormat df = new DecimalFormat("0.##");
        if (kontrol != null) {
            try {
                List<Kriteria> dariDb = kontrol.muatSemuaKriteria();
                if (dariDb != null) {
                    daftarKriteria.addAll(dariDb);
                }
            } catch (Exception ex) {
                lblStatus.setText(" Gagal memuat kriteria: " + ex.getMessage());
            }
        }

        for (Kriteria k : daftarKriteria) {
            modelTabelKriteria.addRow(new Object[]{
                k.getKodeKriteria(),
                k.getNamaKriteria(),
                df.format(k.getBobot())
            });
        }
        resetFormKriteria();
        sinkronKriteriaKeSub();
    }

    private void resetFormKriteria() {
        barisKriteriaTerpilih = -1;
        tabelKriteria.clearSelection();
        txtKodeKriteria.setText("C" + (modelTabelKriteria.getRowCount() + 1));
        cmbNamaKriteria.setSelectedIndex(0);
        cmbBobotKriteria.setSelectedIndex(0);
    }

    private void pilihBarisKriteria(int row) {
        barisKriteriaTerpilih = row;
        txtKodeKriteria.setText(String.valueOf(modelTabelKriteria.getValueAt(row, 0)));
        String nama = String.valueOf(modelTabelKriteria.getValueAt(row, 1));
        cmbNamaKriteria.setSelectedItem(nama);
        if (!nama.equals(cmbNamaKriteria.getSelectedItem())) {
            cmbNamaKriteria.setSelectedIndex(0);
        }
        cmbBobotKriteria.setSelectedIndex(0);
    }

    private double ekstrakBobotKriteria() {
        int idx = cmbBobotKriteria.getSelectedIndex();
        return switch (idx) {
            case 1 -> 0.35;
            case 2 -> 0.30;
            case 3 -> 0.20;
            case 4 -> 0.15;
            case 5 -> 0.10;
            default -> -1.0;
        };
    }

    private void simpanKriteria() {
        String nama = String.valueOf(cmbNamaKriteria.getSelectedItem());
        double bobot = ekstrakBobotKriteria();
        if ("--Pilih--".equals(nama) || bobot < 0) {
            JOptionPane.showMessageDialog(this, "Pilih Nama Kriteria dan Bobot Kriteria terlebih dahulu.");
            return;
        }
        String kode = txtKodeKriteria.getText().trim();
        DecimalFormat df = new DecimalFormat("0.##");
        modelTabelKriteria.addRow(new Object[]{kode, nama, df.format(bobot)});
        sinkronKriteriaKeSub();
        resetFormKriteria();
        lblStatus.setText(" Kriteria " + kode + " ditambahkan.");
    }

    private void ubahKriteria() {
        if (barisKriteriaTerpilih < 0 || barisKriteriaTerpilih >= modelTabelKriteria.getRowCount()) {
            JOptionPane.showMessageDialog(this, "Pilih baris kriteria pada tabel untuk diubah.");
            return;
        }
        String nama = String.valueOf(cmbNamaKriteria.getSelectedItem());
        double bobot = ekstrakBobotKriteria();
        if ("--Pilih--".equals(nama) || bobot < 0) {
            JOptionPane.showMessageDialog(this, "Pilih Nama Kriteria dan Bobot Kriteria terlebih dahulu.");
            return;
        }

        if (kontrol != null && barisKriteriaTerpilih < daftarKriteria.size()) {
            Kriteria k = daftarKriteria.get(barisKriteriaTerpilih);
            try {
                kontrol.perbaruiBobotKriteria(k.getId(), bobot);
            } catch (KesalahanAplikasiException ex) {
                tampilkanGalat(ex);
                return;
            }
        }

        DecimalFormat df = new DecimalFormat("0.##");
        modelTabelKriteria.setValueAt(nama, barisKriteriaTerpilih, 1);
        modelTabelKriteria.setValueAt(df.format(bobot), barisKriteriaTerpilih, 2);
        sinkronKriteriaKeSub();
        resetFormKriteria();
        lblStatus.setText(" Kriteria berhasil diubah.");
    }

    private void hapusKriteria() {
        if (barisKriteriaTerpilih < 0 || barisKriteriaTerpilih >= modelTabelKriteria.getRowCount()) {
            JOptionPane.showMessageDialog(this, "Pilih baris kriteria pada tabel untuk dihapus.");
            return;
        }
        String kode = String.valueOf(modelTabelKriteria.getValueAt(barisKriteriaTerpilih, 0));
        int konfirmasi = JOptionPane.showConfirmDialog(
            this,
            "Hapus kriteria " + kode + "?",
            "Konfirmasi Hapus",
            JOptionPane.YES_NO_OPTION
        );
        if (konfirmasi == JOptionPane.YES_OPTION) {
            modelTabelKriteria.removeRow(barisKriteriaTerpilih);
            sinkronKriteriaKeSub();
            resetFormKriteria();
            lblStatus.setText(" Kriteria " + kode + " dihapus.");
        }
    }

    private void sinkronKriteriaKeSub() {
        String pilihanSaatIni = String.valueOf(cmbJenisKriteriaSub.getSelectedItem());
        cmbJenisKriteriaSub.removeAllItems();
        cmbJenisKriteriaSub.addItem("--Pilih--");
        for (int i = 0; i < modelTabelKriteria.getRowCount(); i++) {
            cmbJenisKriteriaSub.addItem(String.valueOf(modelTabelKriteria.getValueAt(i, 1)));
        }
        cmbJenisKriteriaSub.setSelectedItem(pilihanSaatIni);
        if (cmbJenisKriteriaSub.getSelectedIndex() < 0) {
            cmbJenisKriteriaSub.setSelectedIndex(0);
        }
    }

    private void resetFormSubkriteria() {
        barisSubTerpilih = -1;
        tabelSub.clearSelection();
        int nomor = modelTabelSub.getRowCount() + 1;
        txtKodeSub.setText(String.format("SK%03d", nomor));
        cmbJenisKriteriaSub.setSelectedIndex(0);
        txtNamaSub.setText("");
        cmbBobotSub.setSelectedIndex(0);
    }

    private void pilihBarisSub(int row) {
        barisSubTerpilih = row;
        txtKodeSub.setText(String.valueOf(modelTabelSub.getValueAt(row, 0)));
        cmbJenisKriteriaSub.setSelectedItem(String.valueOf(modelTabelSub.getValueAt(row, 1)));
        txtNamaSub.setText(String.valueOf(modelTabelSub.getValueAt(row, 2)));
        String bobotVal = String.valueOf(modelTabelSub.getValueAt(row, 3));
        for (int i = 1; i < cmbBobotSub.getItemCount(); i++) {
            if (cmbBobotSub.getItemAt(i).startsWith(bobotVal)) {
                cmbBobotSub.setSelectedIndex(i);
                return;
            }
        }
        cmbBobotSub.setSelectedIndex(0);
    }

    private String ekstrakNilaiBobotSub() {
        int idx = cmbBobotSub.getSelectedIndex();
        return idx <= 0 ? "" : String.valueOf(6 - idx);
    }

    private void simpanSubkriteria() {
        String jenis = String.valueOf(cmbJenisKriteriaSub.getSelectedItem());
        String sub = txtNamaSub.getText().trim();
        String bobot = ekstrakNilaiBobotSub();
        if ("--Pilih--".equals(jenis) || sub.isEmpty() || bobot.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Lengkapi Jenis Kriteria, Subkriteria, dan Bobot Subkriteria.");
            return;
        }
        String kode = txtKodeSub.getText().trim();
        modelTabelSub.addRow(new Object[]{kode, jenis, sub, bobot});
        resetFormSubkriteria();
        lblStatus.setText(" Subkriteria " + kode + " ditambahkan.");
    }

    private void ubahSubkriteria() {
        if (barisSubTerpilih < 0 || barisSubTerpilih >= modelTabelSub.getRowCount()) {
            JOptionPane.showMessageDialog(this, "Pilih baris subkriteria pada tabel untuk diubah.");
            return;
        }
        String jenis = String.valueOf(cmbJenisKriteriaSub.getSelectedItem());
        String sub = txtNamaSub.getText().trim();
        String bobot = ekstrakNilaiBobotSub();
        if ("--Pilih--".equals(jenis) || sub.isEmpty() || bobot.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Lengkapi Jenis Kriteria, Subkriteria, dan Bobot Subkriteria.");
            return;
        }
        modelTabelSub.setValueAt(jenis, barisSubTerpilih, 1);
        modelTabelSub.setValueAt(sub, barisSubTerpilih, 2);
        modelTabelSub.setValueAt(bobot, barisSubTerpilih, 3);
        resetFormSubkriteria();
        lblStatus.setText(" Subkriteria berhasil diubah.");
    }

    private void hapusSubkriteria() {
        if (barisSubTerpilih < 0 || barisSubTerpilih >= modelTabelSub.getRowCount()) {
            JOptionPane.showMessageDialog(this, "Pilih baris subkriteria pada tabel untuk dihapus.");
            return;
        }
        String kode = String.valueOf(modelTabelSub.getValueAt(barisSubTerpilih, 0));
        int konfirmasi = JOptionPane.showConfirmDialog(
            this,
            "Hapus subkriteria " + kode + "?",
            "Konfirmasi Hapus",
            JOptionPane.YES_NO_OPTION
        );
        if (konfirmasi == JOptionPane.YES_OPTION) {
            modelTabelSub.removeRow(barisSubTerpilih);
            resetFormSubkriteria();
            lblStatus.setText(" Subkriteria " + kode + " dihapus.");
        }
    }

    private void aksiGantiPeran() {
        dispose();
        new JendelaMasuk(kontrol).setVisible(true);
    }

    private void tampilkanGalat(Exception ex) {
        JOptionPane.showMessageDialog(
            this,
            ex.getMessage(),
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