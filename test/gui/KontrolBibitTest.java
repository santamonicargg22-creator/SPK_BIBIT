package gui;

import basisdata.BibitDAO;
import basisdata.BibitDAOMemori;
import java.util.List;
import layanan.LayananSPKBibit;
import model.Bibit;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 *
 * @author Lenovo Thinkpad
 */
// Atribusi AI: Kelas uji KontrolBibit menggunakan BibitDAOMemori (format JUnit 4)
public class KontrolBibitTest {

    private KontrolBibit kontrol;

    public KontrolBibitTest() {
    }

    @Before
    public void setUp() {
        BibitDAO dao = new BibitDAOMemori();
        kontrol = new KontrolBibit(dao, new LayananSPKBibit());
    }

    @Test
    public void tambahDanHitungBerhasil() throws Exception {
        kontrol.tambahDanHitung(new Bibit("PD-01", "Inpari 32 HDB", "Padi", 8.4, 9.0, 115, 14.0, 0.0));
        List<Bibit> hasil = kontrol.tambahDanHitung(
            new Bibit("PD-04", "Santa", "Padi", 10.0, 9.0, 100, 10.0, 0.0)
        );

        assertEquals(2, hasil.size());
        assertEquals("PD-04", hasil.get(0).getKodeBibit());
    }

    @Test
    public void hapusDanHitungBerhasil() throws Exception {
        kontrol.tambahDanHitung(new Bibit("PD-01", "Inpari 32 HDB", "Padi", 8.4, 9.0, 115, 14.0, 0.0));
        List<Bibit> sisa = kontrol.hapusDanHitung("PD-01");

        assertTrue(sisa.isEmpty());
    }
}