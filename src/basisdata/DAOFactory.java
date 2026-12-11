package basisdata;

/**
 * Pabrik pembuatan objek BibitDAO berdasarkan sumber data yang dipilih.
 *
 * @author Lenovo Thinkpad
 */
// Atribusi AI: Menambahkan opsi MEMORI (BibitDAOMemori) pada DAOFactory sesuai Job Sheet 8
public class DAOFactory {
    public enum Sumber {
        MYSQL,
        MEMORI
    }

    public static BibitDAO buatBibitDAO(Sumber sumber) {
        if (sumber == Sumber.MYSQL) {
            return new BibitDAOMySQL();
        }
        if (sumber == Sumber.MEMORI) {
            return new BibitDAOMemori();
        }
        throw new IllegalArgumentException("Sumber data tidak didukung.");
    }
}