package layanan;

import java.util.ArrayList;
import java.util.List;
import model.Bibit;
import model.BobotPengguna;
import model.Kriteria;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 *
 * @author Lenovo Thinkpad
 */
// Atribusi AI: Kelas uji wajib KalkulatorSAW sesuai kriteria dan data pada spk_bibit (format JUnit 4)
public class KalkulatorSAWTest {

    private KalkulatorSAW kalkulator;
    private List<Kriteria> kriteriaDB;

    public KalkulatorSAWTest() {
    }

    @Before
    public void setUp() {
        kalkulator = new KalkulatorSAW();
        kriteriaDB = List.of(
            new Kriteria(1, "C1", "Potensi Hasil", 0.35, "BENEFIT"),
            new Kriteria(2, "C2", "Ketahanan Hama", 0.30, "BENEFIT"),
            new Kriteria(3, "C3", "Umur Panen", 0.35, "COST"),
            new Kriteria(4, "C4", "Biaya Benih", 0.15, "COST")
        );
    }

    @Test
    public void hitungDanUrutkanSkorSAW() {
        List<Bibit> daftar = new ArrayList<>(List.of(
            new Bibit("PD-01", "Inpari 32 HDB", "Padi", 8.4, 9.0, 115, 14.0, 0.0),
            new Bibit("PD-04", "Santa", "Padi", 10.0, 9.0, 100, 10.0, 0.0),
            new Bibit("A005", "rani", "jagung", 16.0, 8.0, 180, 200.0, 0.0)
        ));

        kalkulator.hitungSkor(daftar, kriteriaDB);

        assertEquals("PD-04", daftar.get(0).getKodeBibit());
        assertTrue(daftar.get(0).getSkorSaw() >= daftar.get(1).getSkorSaw());
        assertTrue(daftar.get(1).getSkorSaw() >= daftar.get(2).getSkorSaw());
    }

    @Test
    public void hitungDenganBobotPengguna() {
        List<Bibit> daftar = new ArrayList<>(List.of(
            new Bibit("JG-01", "Bima 20 URI", "Jagung", 11.2, 8.5, 100, 28.0, 0.0),
            new Bibit("KD-01", "Anjasmoro", "Kedelai", 2.2, 8.0, 88, 16.0, 0.0)
        ));

        kalkulator.hitungSkorDenganBobot(daftar, new BobotPengguna(40, 30, 20, 10));

        assertTrue(daftar.get(0).getSkorSaw() > 0.0);
    }
}