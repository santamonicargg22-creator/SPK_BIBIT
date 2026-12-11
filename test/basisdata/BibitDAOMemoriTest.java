package basisdata;

import eksepsi.KesalahanBasisDataException;
import java.util.List;
import model.Bibit;
import model.Kriteria;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 *
 * @author Lenovo Thinkpad
 */
// Atribusi AI: Kelas uji JUnit 4 untuk BibitDAOMemori sesuai runner pengujian di NetBeans
public class BibitDAOMemoriTest {

    private BibitDAOMemori dao;

    public BibitDAOMemoriTest() {
    }

    @Before
    public void setUp() {
        dao = new BibitDAOMemori();
    }

    @Test
    public void kriteriaBawaanTerisi() throws Exception {
        List<Kriteria> daftar = dao.semuaKriteria();
        assertEquals(4, daftar.size());
        assertEquals("C1", daftar.get(0).getKode());
        assertEquals("C4", daftar.get(3).getKode());
    }

    @Test
    public void crudBibitBerhasil() throws Exception {
        Bibit b1 = new Bibit("PD-01", "Inpari 32 HDB", "Padi", 8.4, 9.0, 115, 14.0, 0.0);
        Bibit b2 = new Bibit("JG-01", "Bima 20 URI", "Jagung", 11.2, 8.5, 100, 28.0, 0.0);

        dao.simpanBibit(b1);
        dao.simpanBibit(b2);
        dao.perbaruiSkor("JG-01", 0.92);

        List<Bibit> semua = dao.semuaBibit();
        assertEquals(2, semua.size());
        assertEquals("JG-01", semua.get(0).getKodeBibit());

        List<Bibit> hasilCari = dao.cariBibit("padi");
        assertEquals(1, hasilCari.size());
        assertEquals("PD-01", hasilCari.get(0).getKodeBibit());

        dao.hapusBibit("PD-01");
        assertEquals(1, dao.semuaBibit().size());
    }

    @Test(expected = KesalahanBasisDataException.class)
    public void gagalSimpanKodeDuplikat() throws Exception {
        Bibit b1 = new Bibit("PD-01", "Inpari 32 HDB", "Padi", 8.4, 9.0, 115, 14.0, 0.0);
        dao.simpanBibit(b1);
        dao.simpanBibit(b1);
    }

    @Test(expected = KesalahanBasisDataException.class)
    public void gagalSimpanKodeKosong() throws Exception {
        Bibit kodeKosong = new Bibit(" ", "Tanpa Kode", "Padi", 7.0, 8.0, 100, 15.0, 0.0);
        dao.simpanBibit(kodeKosong);
    }

    @Test
    public void perbaruiBobotKriteriaBerhasil() throws Exception {
        dao.perbaruiBobotKriteria(1, 0.40);
        assertEquals(0.40, dao.semuaKriteria().get(0).getBobot(), 0.0001);
    }

    @Test(expected = KesalahanBasisDataException.class)
    public void gagalPerbaruiBobotIdTidakAda() throws Exception {
        dao.perbaruiBobotKriteria(99, 0.50);
    }
}