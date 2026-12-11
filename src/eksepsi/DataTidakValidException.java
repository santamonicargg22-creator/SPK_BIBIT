package eksepsi;

/**
 *
 * @author Lenovo Thinkpad
 */
/**
 * Atribusi AI: Dilempar ketika masukan pengguna atau atribut bibit melanggar aturan domain.
 */
public class DataTidakValidException extends KesalahanAplikasiException {
    private final String namaField;

    public DataTidakValidException(String namaField, String pesan) {
        super(pesan);
        this.namaField = namaField;
    }

    public DataTidakValidException(String pesan) {
        super(pesan);
        this.namaField = null;
    }

    public String getNamaField() {
        return namaField;
    }
}