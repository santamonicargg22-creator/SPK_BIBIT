package basisdata;

import eksepsi.KesalahanBasisDataException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import model.Bibit;
import model.Kriteria;

/**
 * Implementasi BibitDAO berbasis koleksi di memori (Map) tanpa basis data eksternal.
 *
 * @author Lenovo Thinkpad
 */
// Atribusi AI: Implementasi BibitDAOMemori menyesuaikan method BibitDAO dan pola DAO memori Job Sheet 8
public class BibitDAOMemori implements BibitDAO {

    private final Map<String, Bibit> penyimpananBibit = new LinkedHashMap<>();
    private final Map<Integer, Kriteria> penyimpananKriteria = new LinkedHashMap<>();

    public BibitDAOMemori() {
        isiKriteriaBawaan();
    }

    private void isiKriteriaBawaan() {
        penyimpananKriteria.put(1, new Kriteria(1, "C1", "Potensi Hasil", 0.35, "BENEFIT"));
        penyimpananKriteria.put(2, new Kriteria(2, "C2", "Ketahanan Hama", 0.30, "BENEFIT"));
        penyimpananKriteria.put(3, new Kriteria(3, "C3", "Umur Panen", 0.20, "COST"));
        penyimpananKriteria.put(4, new Kriteria(4, "C4", "Biaya Benih", 0.15, "COST"));
    }

    @Override
    public List<Bibit> semuaBibit() throws KesalahanBasisDataException {
        List<Bibit> hasil = new ArrayList<>(penyimpananBibit.values());
        hasil.sort(Comparator.comparingDouble(Bibit::getSkorSaw).reversed()
                .thenComparing(Bibit::getKodeBibit));
        return hasil;
    }

    @Override
    public List<Bibit> cariBibit(String kataKunci) throws KesalahanBasisDataException {
        String aman = (kataKunci == null) ? "" : kataKunci.trim().toLowerCase();
        if (aman.isEmpty()) {
            return semuaBibit();
        }
        List<Bibit> hasil = new ArrayList<>();
        for (Bibit b : penyimpananBibit.values()) {
            boolean cocokKode = b.getKodeBibit() != null
                    && b.getKodeBibit().toLowerCase().contains(aman);
            boolean cocokNama = b.getNamaBibit() != null
                    && b.getNamaBibit().toLowerCase().contains(aman);
            boolean cocokJenis = b.getJenisTanaman() != null
                    && b.getJenisTanaman().toLowerCase().contains(aman);
            if (cocokKode || cocokNama || cocokJenis) {
                hasil.add(b);
            }
        }
        hasil.sort(Comparator.comparingDouble(Bibit::getSkorSaw).reversed()
                .thenComparing(Bibit::getKodeBibit));
        return hasil;
    }

    @Override
    public void simpanBibit(Bibit bibit) throws KesalahanBasisDataException {
        if (bibit == null || bibit.getKodeBibit() == null || bibit.getKodeBibit().isBlank()) {
            throw new KesalahanBasisDataException("Kode bibit wajib diisi sebelum disimpan ke memori.");
        }
        String kunci = bibit.getKodeBibit().trim();
        if (penyimpananBibit.containsKey(kunci)) {
            throw new KesalahanBasisDataException("Bibit dengan kode " + kunci + " sudah ada di memori.");
        }
        penyimpananBibit.put(kunci, bibit);
    }

    @Override
    public void hapusBibit(String kodeBibit) throws KesalahanBasisDataException {
        if (kodeBibit == null || kodeBibit.isBlank()) {
            return;
        }
        penyimpananBibit.remove(kodeBibit.trim());
    }

    @Override
    public void perbaruiSkor(String kodeBibit, double skorSaw) throws KesalahanBasisDataException {
        if (kodeBibit == null || kodeBibit.isBlank()) {
            return;
        }
        Bibit b = penyimpananBibit.get(kodeBibit.trim());
        if (b != null) {
            b.setSkorSaw(skorSaw);
        }
    }

    @Override
    public List<Kriteria> semuaKriteria() throws KesalahanBasisDataException {
        List<Kriteria> hasil = new ArrayList<>(penyimpananKriteria.values());
        hasil.sort(Comparator.comparingInt(Kriteria::getId));
        return hasil;
    }

    @Override
    public void perbaruiBobotKriteria(int idKriteria, double bobotBaru) throws KesalahanBasisDataException {
        Kriteria lama = penyimpananKriteria.get(idKriteria);
        if (lama == null) {
            throw new KesalahanBasisDataException("Kriteria dengan ID " + idKriteria + " tidak ditemukan.");
        }
        Kriteria diperbarui = new Kriteria(
                lama.getId(),
                lama.getKode(),
                lama.getNama(),
                bobotBaru,
                lama.getJenis()
        );
        penyimpananKriteria.put(idKriteria, diperbarui);
    }
}