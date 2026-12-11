package eksepsi;

/**
 *
 * @author Lenovo Thinkpad
 */
public class KesalahanBasisDataException extends KesalahanAplikasiException {
    public KesalahanBasisDataException(String pesan, Throwable penyebab) {
        super(pesan, penyebab);
    }

    public KesalahanBasisDataException(String pesan) {
        super(pesan);
    }
}