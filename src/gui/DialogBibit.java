package gui;

import java.awt.*;
import javax.swing.*;
import model.Bibit;
/**
 *
 * @author Lenovo Thinkpad
 */
// Dibantu AI untuk JDialog modal tambah data bibit dengan GridLayout
public class DialogBibit extends JDialog {
    private final JTextField txtKode = new JTextField(12);
    private final JTextField txtNama = new JTextField(20);
    private final JComboBox<String> cmbTanaman = new JComboBox<>(
        new String[]{"Padi", "Jagung", "Kedelai"}
    );
    private final JTextField txtHasil = new JTextField(10);
    private final JTextField txtHama = new JTextField(10);
    private final JTextField txtUmur = new JTextField(10);
    private final JTextField txtBiaya = new JTextField(10);
    private transient Bibit hasil;

    public DialogBibit(Frame induk) {
        super(induk, "Tambah Bibit Unggul Tanaman Pangan", true);
        susunTampilan();
        pack();
        setLocationRelativeTo(induk);
    }

    private void susunTampilan() {
        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.setBackground(new Color(0x8CC63F));
        form.setBorder(BorderFactory.createEmptyBorder(14, 14, 8, 14));

        form.add(new JLabel("Kode Bibit"));
        form.add(txtKode);
        form.add(new JLabel("Nama Varietas"));
        form.add(txtNama);
        form.add(new JLabel("Jenis Tanaman Pangan"));
        form.add(cmbTanaman);
        form.add(new JLabel("Potensi Hasil (ton/ha)"));
        form.add(txtHasil);
        form.add(new JLabel("Ketahanan Hama (1-10)"));
        form.add(txtHama);
        form.add(new JLabel("Umur Panen (hari)"));
        form.add(txtUmur);
        form.add(new JLabel("Biaya Benih (ribu Rp/kg)"));
        form.add(txtBiaya);

        JButton btnSimpan = new JButton("Simpan");
        JButton btnBatal = new JButton("Batal");
        btnSimpan.addActionListener(e -> prosesSimpan());
        btnBatal.addActionListener(e -> dispose());

        JPanel panelBawah = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 8));
        panelBawah.setBackground(new Color(0x6BA32B));
        panelBawah.add(btnBatal);
        panelBawah.add(btnSimpan);

        setLayout(new BorderLayout());
        add(form, BorderLayout.CENTER);
        add(panelBawah, BorderLayout.SOUTH);
    }

    private void prosesSimpan() {
        try {
            double hasilPanen = Double.parseDouble(txtHasil.getText().trim());
            double ketahanan = Double.parseDouble(txtHama.getText().trim());
            int umur = Integer.parseInt(txtUmur.getText().trim());
            double biaya = Double.parseDouble(txtBiaya.getText().trim());

            hasil = new Bibit(
                txtKode.getText().trim(),
                txtNama.getText().trim(),
                (String) cmbTanaman.getSelectedItem(),
                hasilPanen,
                ketahanan,
                umur,
                biaya,
                0.0
            );
            dispose();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(
                this,
                "Pastikan hasil panen, ketahanan, umur panen, dan biaya benih diisi angka valid.",
                "Masukan Tidak Valid",
                JOptionPane.WARNING_MESSAGE
            );
        }
    }

    public Bibit getHasil() {
        return hasil;
    }
}