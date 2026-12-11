package layanan;

import eksepsi.DataTidakValidException;
import model.Bibit;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;

// Atribusi AI: Kelas uji wajib LayananSPKBibit (nilai batas & keadaan gagal) sesuai Job Sheet 12 (format JUnit 4)
public class LayananSPKBibitTest {

    private LayananSPKBibit layanan;

    public LayananSPKBibitTest() {
    }

    @Before
    public void setUp() {
        layanan = new LayananSPKBibit();
    }

    @Test
    public void bibitValidDariDB() throws Exception {
        Bibit pd01 = new Bibit("PD-01", "Inpari 32 HDB", "Padi", 8.4, 9.0, 115, 14.0, 0.0);
        Bibit jg01 = new Bibit("JG-01", "Bima 20 URI", "Jagung", 11.2, 8.5, 100, 28.0, 0.0);
        Bibit kd01 = new Bibit("KD-01", "Anjasmoro", "Kedelai", 2.2, 8.0, 88, 16.0, 0.0);

        layanan.validasiBibit(pd01);
        layanan.validasiBibit(jg01);
        layanan.validasiBibit(kd01);
    }

    @Test
    public void nilaiBatasValid() throws Exception {
        Bibit batasBawah = new Bibit("B-MIN", "Uji Min", "Padi", 5.0, 1.0, 30, 10.0, 0.0);
        Bibit batasAtas  = new Bibit("B-MAX", "Uji Max", "Padi", 9.0, 10.0, 200, 25.0, 0.0);

        layanan.validasiBibit(batasBawah);
        layanan.validasiBibit(batasAtas);
    }

    @Test(expected = DataTidakValidException.class)
    public void gagalUmurPanenDiLuarBatas() throws Exception {
        Bibit umurSalah = new Bibit("ERR-1", "Uji Umur", "Padi", 7.0, 8.0, 29, 15.0, 0.0);
        layanan.validasiBibit(umurSalah);
    }

    @Test(expected = DataTidakValidException.class)
    public void gagalBiayaBenihNol() throws Exception {
        Bibit biayaNol = new Bibit("ERR-2", "Uji Biaya", "Padi", 7.0, 8.0, 100, 0.0, 0.0);
        layanan.validasiBibit(biayaNol);
    }
}