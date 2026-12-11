package eksepsi;

/**
 *
 * @author Lenovo Thinkpad
 */
// Dibantu AI untuk struktur turunan eksepsi sesuai Job Sheet 8 & 10
public class KesalahanAplikasiException extends Exception {
    public KesalahanAplikasiException(String pesan) {
        super(pesan);
    }

    public KesalahanAplikasiException(String pesan, Throwable penyebab) {
        super(pesan, penyebab);
    }
}