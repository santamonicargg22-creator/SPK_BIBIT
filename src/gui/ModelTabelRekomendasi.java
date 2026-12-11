package gui;

import java.util.ArrayList;
import java.util.List;
import javax.swing.table.AbstractTableModel;
import model.Bibit;

/**
 *
 * @author Lenovo Thinkpad
 */
// Dibantu AI untuk TableModel hasil rekomendasi SAW bagi Pengguna
public class ModelTabelRekomendasi extends AbstractTableModel {
    private static final String[] KOLOM = {
        "Peringkat", "Rekomendasi", "Kode", "Nama Varietas",
        "Tanaman", "Hasil (t/ha)", "Ketahanan", "Umur (hr)", "Biaya (rb)", "Skor SAW"
    };
    private transient List<Bibit> data = new ArrayList<>();

    public void muat(List<Bibit> baru) {
        this.data = new ArrayList<>(baru);
        fireTableDataChanged();
    }

    public Bibit barisKe(int idx) {
        return (idx >= 0 && idx < data.size()) ? data.get(idx) : null;
    }

    @Override public int getRowCount() { return data.size(); }
    @Override public int getColumnCount() { return KOLOM.length; }
    @Override public String getColumnName(int col) { return KOLOM[col]; }

    @Override
    public Object getValueAt(int row, int col) {
        Bibit b = data.get(row);
        String labelRekomendasi = (row == 0) ? "Sangat Direkomendasikan"
            : (row == 1) ? "Alternatif Baik" : "Cukup Sesuai";
        return switch (col) {
            case 0 -> "#" + (row + 1);
            case 1 -> labelRekomendasi;
            case 2 -> b.getKodeBibit();
            case 3 -> b.getNamaBibit();
            case 4 -> b.getJenisTanaman();
            case 5 -> b.getPotensiHasil();
            case 6 -> b.getKetahananHama();
            case 7 -> b.getUmurPanen();
            case 8 -> b.getBiayaBenih();
            case 9 -> String.format("%.4f", b.getSkorSaw());
            default -> "";
        };
    }

    @Override public boolean isCellEditable(int row, int col) { return false; }
}