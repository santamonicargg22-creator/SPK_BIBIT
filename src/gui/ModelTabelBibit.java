package gui;

import java.util.ArrayList;
import java.util.List;
import javax.swing.table.AbstractTableModel;
import model.Bibit;
/**
 *
 * @author Lenovo Thinkpad
 */
// Dibantu AI untuk TableModel rekomendasi bibit unggul metode SAW
public class ModelTabelBibit extends AbstractTableModel {
    private static final String[] KOLOM = {
        "Peringkat", "Kode", "Nama Varietas", "Tanaman",
        "Hasil (t/ha)", "Ketahanan", "Umur (hr)", "Biaya (rb)", "Skor SAW"
    };
    private transient List<Bibit> data = new ArrayList<>();

    public void muat(List<Bibit> baru) {
        this.data = new ArrayList<>(baru);
        fireTableDataChanged();
    }

    public Bibit barisKe(int indeks) {
        return (indeks >= 0 && indeks < data.size()) ? data.get(indeks) : null;
    }

    @Override
    public int getRowCount() {
        return data.size();
    }

    @Override
    public int getColumnCount() {
        return KOLOM.length;
    }

    @Override
    public String getColumnName(int col) {
        return KOLOM[col];
    }

    @Override
    public Object getValueAt(int row, int col) {
        Bibit b = data.get(row);
        return switch (col) {
            case 0 -> "Rank " + (row + 1);
            case 1 -> b.getKodeBibit();
            case 2 -> b.getNamaBibit();
            case 3 -> b.getJenisTanaman();
            case 4 -> b.getPotensiHasil();
            case 5 -> b.getKetahananHama();
            case 6 -> b.getUmurPanen();
            case 7 -> b.getBiayaBenih();
            case 8 -> String.format("%.4f", b.getSkorSaw());
            default -> "";
        };
    }

    @Override
    public boolean isCellEditable(int row, int col) {
        return false;
    }
}