package gui;

import basisdata.BibitDAO;
import basisdata.KoneksiDB;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.io.File;
import java.net.HttpURLConnection;
import java.net.URL;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javax.imageio.ImageIO;
import javax.swing.*;
import model.Pengguna;
// Tambahkan import berikut di bagian atas file JendelaMasuk.java:
import gui.KontrolBibit;
import layanan.LayananSPKBibit;

/**
 * Jendela masuk aplikasi SPK Pemilihan Bibit Unggul Tanaman Pangan (SAW)
 * dengan dukungan masuk sebagai Pengguna, masuk sebagai Admin, dan registrasi akun.
 *
 * @author Lenovo Thinkpad
 */
// Dibantu AI untuk integrasi gambar logo/pengguna, tata letak masuk, dan dialog registrasi JendelaMasuk
public class JendelaMasuk extends JFrame {

    private static final String FILE_LOGO = "images (2).jpg";
    private static final String FILE_PENGGUNA = "petani-cangkul.jpg";
    private static final String FILE_PENGGUNA_CADANGAN = "images.jpg";
    private static final String URL_LOGO_TANI_MERDEKA =
        "https://tanimerdeka.com/wp-content/uploads/2025/04/476333512_122192776112108874_4190153581724796825_n.jpg";
    private static final String URL_GAMBAR_PENGGUNA =
        "https://img.magnific.com/vektor-gratis/ilustrasi-ikon-vektor-kartun-petani-pria-lucu-memegang-cangkul-konsep-ikon-alam-orang-terpencil_138676-8060.jpg";

    private final transient KontrolBibit kontrol;
    private final JTextField txtAdmin = new JTextField(16);
    private final JPasswordField txtSandi = new JPasswordField(16);
    private Pengguna penggunaAktif;

    public JendelaMasuk(KontrolBibit kontrol) {
        super("Masuk - SPK Pemilihan Bibit Unggul Tanaman Pangan");
        this.kontrol = kontrol;
        susunTampilan();
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(860, 480);
        setMinimumSize(new Dimension(760, 440));
        setLocationRelativeTo(null);
    }

    public JendelaMasuk(KontrolBibit kontrol, Pengguna penggunaAktif) {
        super("Masuk - SPK Pemilihan Bibit Unggul Tanaman Pangan");
        this.kontrol = kontrol;
        this.penggunaAktif = penggunaAktif;
        susunTampilan();
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(860, 480);
        setMinimumSize(new Dimension(760, 440));
        setLocationRelativeTo(null);
    }

    public Pengguna getPenggunaAktif() {
        return penggunaAktif;
    }

    private void susunTampilan() {
        getContentPane().removeAll();
        setLayout(new BorderLayout(8, 8));
        getContentPane().setBackground(new Color(0x8CC63F));

        // 1. Banner atas dengan logo di ujung kiri dan judul di tengah
        JPanel banner = new JPanel(new BorderLayout(12, 0));
        banner.setBackground(new Color(0x8B9A1B));
        banner.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Color.WHITE, 2),
            BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));

        JLabel lblLogo = new JLabel(muatIkonDiskalakan(FILE_LOGO, URL_LOGO_TANI_MERDEKA, 78, 78, "LOGO"));
        lblLogo.setHorizontalAlignment(SwingConstants.CENTER);
        lblLogo.setPreferredSize(new Dimension(84, 80));

        JPanel panelJudul = new JPanel(new GridLayout(3, 1, 0, 2));
        panelJudul.setOpaque(false);

        JLabel l1 = new JLabel("SELAMAT DATANG DI APLIKASI", SwingConstants.CENTER);
        JLabel l2 = new JLabel("PEMILIHAN BIBIT UNGGUL TANAMAN PANGAN", SwingConstants.CENTER);
        JLabel l3 = new JLabel("METODE SIMPLE ADDITIVE WEIGHTING (SAW)", SwingConstants.CENTER);

        l1.setForeground(Color.WHITE);
        l2.setForeground(Color.WHITE);
        l3.setForeground(Color.WHITE);
        l1.setFont(new Font("SansSerif", Font.BOLD, 16));
        l2.setFont(new Font("SansSerif", Font.BOLD, 15));
        l3.setFont(new Font("SansSerif", Font.BOLD, 14));

        panelJudul.add(l1);
        panelJudul.add(l2);
        panelJudul.add(l3);

        JLabel spacerKanan = new JLabel();
        spacerKanan.setPreferredSize(new Dimension(84, 80));

        banner.add(lblLogo, BorderLayout.WEST);
        banner.add(panelJudul, BorderLayout.CENTER);
        banner.add(spacerKanan, BorderLayout.EAST);

        // 2. Panel kiri: Masuk Sebagai Pengguna + gambar petani
        JPanel panelPengguna = new JPanel(new GridBagLayout());
        panelPengguna.setBackground(new Color(0x00FF00));
        panelPengguna.setBorder(BorderFactory.createLineBorder(Color.WHITE, 2));

        GridBagConstraints gbcKiri = new GridBagConstraints();
        gbcKiri.gridx = 0;
        gbcKiri.insets = new Insets(8, 12, 8, 12);
        gbcKiri.anchor = GridBagConstraints.CENTER;

        JLabel lblJudulPengguna = new JLabel("Masuk Sebagai Pengguna");
        lblJudulPengguna.setFont(new Font("SansSerif", Font.BOLD, 18));
        lblJudulPengguna.setForeground(new Color(0x0B2E0B));

        ImageIcon ikonPengguna = muatIkonDiskalakan(FILE_PENGGUNA, URL_GAMBAR_PENGGUNA, 140, 140, "PETANI");
        if (ikonPengguna.getIconWidth() <= 0) {
            ikonPengguna = muatIkonDiskalakan(FILE_PENGGUNA_CADANGAN, URL_GAMBAR_PENGGUNA, 140, 140, "PETANI");
        }
        JLabel lblIlustrasiPengguna = new JLabel(ikonPengguna);
        lblIlustrasiPengguna.setHorizontalAlignment(SwingConstants.CENTER);

        JButton btnPengguna = new JButton("Masuk Sebagai Pengguna");
        btnPengguna.setFont(new Font("SansSerif", Font.BOLD, 13));
        btnPengguna.setPreferredSize(new Dimension(220, 34));
        btnPengguna.addActionListener(e -> masukSebagaiPengguna());

        gbcKiri.gridy = 0;
        panelPengguna.add(lblJudulPengguna, gbcKiri);
        gbcKiri.gridy = 1;
        panelPengguna.add(lblIlustrasiPengguna, gbcKiri);
        gbcKiri.gridy = 2;
        panelPengguna.add(btnPengguna, gbcKiri);

        // 3. Panel kanan: Masuk Sebagai Admin + tautan registrasi
        JPanel panelAdmin = new JPanel(new GridBagLayout());
        panelAdmin.setBackground(new Color(0x00A600));
        panelAdmin.setBorder(BorderFactory.createLineBorder(Color.WHITE, 2));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel lblJudulAdmin = new JLabel("Masuk Sebagai Admin", SwingConstants.CENTER);
        lblJudulAdmin.setFont(new Font("SansSerif", Font.BOLD, 18));
        lblJudulAdmin.setForeground(Color.WHITE);

        JLabel lblUser = new JLabel("Masukkan Nama Admin:");
        lblUser.setForeground(Color.WHITE);
        lblUser.setFont(new Font("SansSerif", Font.BOLD, 12));

        JLabel lblPass = new JLabel("Masukkan Kata Sandi:");
        lblPass.setForeground(Color.WHITE);
        lblPass.setFont(new Font("SansSerif", Font.BOLD, 12));

        txtAdmin.setPreferredSize(new Dimension(180, 28));
        txtSandi.setPreferredSize(new Dimension(180, 28));
        txtSandi.addActionListener(e -> prosesLoginAdmin());

        JButton btnAdmin = new JButton("Masuk Sebagai Admin");
        btnAdmin.setFont(new Font("SansSerif", Font.BOLD, 13));
        btnAdmin.setPreferredSize(new Dimension(220, 34));
        btnAdmin.addActionListener(e -> prosesLoginAdmin());
        getRootPane().setDefaultButton(btnAdmin);

        JLabel lblDaftar = new JLabel(
            "<html><center>Belum Memiliki Akun? Registrasi dengan Klik <b><u>Disini</u></b> untuk Mendaftar</center></html>",
            SwingConstants.CENTER
        );
        lblDaftar.setForeground(new Color(0xE8FFE8));
        lblDaftar.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblDaftar.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        lblDaftar.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                bukaDialogRegistrasi();
            }
        });

        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        gbc.insets = new Insets(0, 6, 18, 6);
        panelAdmin.add(lblJudulAdmin, gbc);

        gbc.gridwidth = 1;
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.gridx = 0; gbc.gridy = 1; panelAdmin.add(lblUser, gbc);
        gbc.gridx = 1; gbc.gridy = 1; panelAdmin.add(txtAdmin, gbc);

        gbc.gridx = 0; gbc.gridy = 2; panelAdmin.add(lblPass, gbc);
        gbc.gridx = 1; gbc.gridy = 2; panelAdmin.add(txtSandi, gbc);

        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2;
        gbc.insets = new Insets(12, 6, 6, 6);
        panelAdmin.add(btnAdmin, gbc);

        gbc.gridy = 4;
        gbc.insets = new Insets(6, 6, 0, 6);
        panelAdmin.add(lblDaftar, gbc);

        // 4. Gabungkan bagian tengah
        JPanel tengah = new JPanel(new GridLayout(1, 2, 10, 10));
        tengah.setBackground(new Color(0x8CC63F));
        tengah.setBorder(BorderFactory.createEmptyBorder(4, 12, 12, 12));
        tengah.add(panelPengguna);
        tengah.add(panelAdmin);

        add(banner, BorderLayout.NORTH);
        add(tengah, BorderLayout.CENTER);
        revalidate();
        repaint();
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

        // Fallback jika berkas gambar maupun URL belum dapat dimuat
        BufferedImage placeholder =
            new BufferedImage(lebar, tinggi, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = placeholder.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(new Color(0x2E7D32));
        g2.fillRoundRect(2, 2, lebar - 4, tinggi - 4, 16, 16);
        g2.setColor(Color.WHITE);
        g2.setFont(new Font("SansSerif", Font.BOLD, 12));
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
                // Jika tidak ada internet atau server menolak koneksi, jatuh ke placeholder
            }
        }

        return null;
    }

    private void masukSebagaiPengguna() {
        penggunaAktif = new Pengguna(0, "pengguna", "", "PENGGUNA", 35.0, 30.0, 20.0, 15.0);
        bukaUtama(false);
    }

    private void prosesLoginAdmin() {
        String user = txtAdmin.getText().trim();
        String pass = new String(txtSandi.getPassword());

        if (user.isEmpty() || pass.isEmpty()) {
            JOptionPane.showMessageDialog(
                this,
                "Nama admin dan kata sandi wajib diisi.",
                "Peringatan",
                JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        // Coba autentikasi lewat tabel pengguna di database jika koneksi tersedia
        try {
            Connection conn = KoneksiDB.getInstance().getKoneksi();
            if (conn != null && !conn.isClosed()) {
                String sql = "SELECT id_pengguna, nama_pengguna, kata_sandi, peran, "
                           + "bobot_hasil, bobot_ketahanan, bobot_umur, bobot_biaya "
                           + "FROM pengguna WHERE nama_pengguna = ? AND kata_sandi = ? LIMIT 1";
                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setString(1, user);
                    ps.setString(2, pass);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            penggunaAktif = new Pengguna(
                                rs.getInt("id_pengguna"),
                                rs.getString("nama_pengguna"),
                                rs.getString("kata_sandi"),
                                rs.getString("peran"),
                                rs.getDouble("bobot_hasil"),
                                rs.getDouble("bobot_ketahanan"),
                                rs.getDouble("bobot_umur"),
                                rs.getDouble("bobot_biaya")
                            );
                            if (penggunaAktif.adalahAdmin()) {
                                txtSandi.setText("");
                                bukaUtama(true);
                            } else {
                                JOptionPane.showMessageDialog(
                                    this,
                                    "Akun '" + user + "' bukan akun Admin. Gunakan tombol Masuk Sebagai Pengguna.",
                                    "Akses Ditolak",
                                    JOptionPane.WARNING_MESSAGE
                                );
                            }
                            return;
                        }
                    }
                }
            }
        } catch (Exception ignored) {
            // Jika database belum aktif/terhubung, gunakan kredensial bawaan sebagai cadangan
        }

        if ("admin".equals(user) && "admin123".equals(pass)) {
            penggunaAktif = new Pengguna(1, "admin", "admin123", "ADMIN", 35.0, 30.0, 20.0, 15.0);
            txtSandi.setText("");
            bukaUtama(true);
        } else {
            JOptionPane.showMessageDialog(
                this,
                "Nama admin atau kata sandi salah (bawaan: admin / admin123).",
                "Gagal Masuk",
                JOptionPane.WARNING_MESSAGE
            );
        }
    }

    private void bukaDialogRegistrasi() {
        JTextField tfUsername = new JTextField(16);
        JPasswordField pfPassword = new JPasswordField(16);
        JTextField tfNamaLengkap = new JTextField(16);

        JPanel form = new JPanel(new GridLayout(3, 2, 8, 8));
        form.add(new JLabel("Nama Pengguna:"));
        form.add(tfUsername);
        form.add(new JLabel("Kata Sandi:"));
        form.add(pfPassword);
        form.add(new JLabel("Nama Lengkap:"));
        form.add(tfNamaLengkap);

        int hasil = JOptionPane.showConfirmDialog(
            this,
            form,
            "Registrasi Akun Pengguna Baru",
            JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.PLAIN_MESSAGE
        );

        if (hasil != JOptionPane.OK_OPTION) {
            return;
        }

        String username = tfUsername.getText().trim();
        String password = new String(pfPassword.getPassword()).trim();
        String namaLengkap = tfNamaLengkap.getText().trim();

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(
                this,
                "Nama pengguna dan kata sandi wajib diisi.",
                "Data Belum Lengkap",
                JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        if (namaLengkap.isEmpty()) {
            namaLengkap = username;
        }

        try {
            Connection conn = KoneksiDB.getInstance().getKoneksi();
            String sql = "INSERT INTO pengguna "
                       + "(nama_pengguna, kata_sandi, nama_lengkap, peran, bobot_hasil, bobot_ketahanan, bobot_umur, bobot_biaya) "
                       + "VALUES (?, ?, ?, 'PENGGUNA', 35.0, 30.0, 20.0, 15.0)";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, username);
                ps.setString(2, password);
                ps.setString(3, namaLengkap);
                ps.executeUpdate();
            }

            penggunaAktif = new Pengguna(0, username, password, "PENGGUNA", 35.0, 30.0, 20.0, 15.0);
            JOptionPane.showMessageDialog(
                this,
                "Registrasi berhasil untuk akun '" + username + "'. Silakan masuk.",
                "Berhasil",
                JOptionPane.INFORMATION_MESSAGE
            );
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(
                this,
                "Gagal mendaftar (pastikan database aktif dan nama pengguna belum dipakai): " + ex.getMessage(),
                "Kesalahan Registrasi",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }


    private void bukaUtama(boolean admin) {
        dispose();
        // Pengaman jika kontrol bernilai null saat berpindah peran dengan parameter lengkap
        KontrolBibit kb = (this.kontrol != null) 
            ? this.kontrol 
            : new KontrolBibit(new basisdata.BibitDAOMySQL(), new layanan.LayananSPKBibit());
        if (admin) {
            new JendelaAdmin(kb).setVisible(true);
        } else {
            KontrolPenggunaBibit kontrolPengguna = new KontrolPenggunaBibit(kb.getDao());
            JendelaPengguna jendelaPengguna = new JendelaPengguna(kontrolPengguna);
            jendelaPengguna.setVisible(true);
        }
    }
}