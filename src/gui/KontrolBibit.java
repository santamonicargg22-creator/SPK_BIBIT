package gui;
import basisdata.BibitDAO;
import eksepsi.DataTidakValidException;
import eksepsi.KesalahanBasisDataException;
import java.util.List;
import java.util.Objects;
import layanan.LayananSPKBibit;
import model.Bibit;
import model.Kriteria;

/**
 *
 * @author Lenovo Thinkpad
 */
// Dibantu AI untuk Controller MVC KontrolBibit agar View bebas dari logika perhitungan & SQL
public class KontrolBibit {
    private final BibitDAO dao;
    private final LayananSPKBibit layanan;

    public KontrolBibit(BibitDAO dao, LayananSPKBibit layanan) {
        this.dao = Objects.requireNonNull(dao, "BibitDAO tidak boleh null");
        this.layanan = Objects.requireNonNull(layanan, "LayananSPKBibit tidak boleh null");
    }

    public BibitDAO getDao() {
        return dao;
    }

    public List<Bibit> muatSemuaBibit() throws KesalahanBasisDataException {
        return dao.semuaBibit();
    }

    public List<Bibit> cariBibit(String kata) throws KesalahanBasisDataException {
        if (kata == null || kata.isBlank()) {
            return dao.semuaBibit();
        }
        return dao.cariBibit(kata.trim());
    }

    public List<Bibit> tambahDanHitung(Bibit bibitBaru)
            throws KesalahanBasisDataException, DataTidakValidException {
        if (bibitBaru == null) {
            throw new DataTidakValidException("Data bibit baru tidak boleh kosong.");
        }
        layanan.validasiBibit(bibitBaru);
        dao.simpanBibit(bibitBaru);
        return hitungUlangSAW();
    }

    public List<Bibit> hapusDanHitung(String kodeBibit)
            throws KesalahanBasisDataException, DataTidakValidException {
        if (kodeBibit == null || kodeBibit.isBlank()) {
            throw new DataTidakValidException("Kode bibit tidak boleh kosong.");
        }
        dao.hapusBibit(kodeBibit.trim());
        return hitungUlangSAW();
    }

    public List<Bibit> hitungUlangSAW() throws KesalahanBasisDataException {
        List<Bibit> daftar = dao.semuaBibit();
        List<Kriteria> kriteria = dao.semuaKriteria();
        if (kriteria == null || kriteria.isEmpty()) {
            throw new KesalahanBasisDataException(
                "Daftar kriteria kosong. Pastikan tabel kriteria di basis data sudah terisi."
            );
        }
        layanan.prosesHitungSAW(daftar, kriteria);
        for (Bibit b : daftar) {
            dao.perbaruiSkor(b.getKodeBibit(), b.getSkorSaw());
        }
        return dao.semuaBibit();
    }

    public List<Kriteria> muatSemuaKriteria() throws KesalahanBasisDataException {
        return dao.semuaKriteria();
    }

    public void perbaruiBobotKriteria(int idKriteria, double bobotBaru) throws KesalahanBasisDataException {
        dao.perbaruiBobotKriteria(idKriteria, bobotBaru);
    }
}