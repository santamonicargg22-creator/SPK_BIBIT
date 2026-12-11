package basisdata;

import eksepsi.KesalahanBasisDataException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import model.Bibit;
import model.Kriteria;

/**
 * @author Lenovo Thinkpad
 */
public class BibitDAOMySQL implements BibitDAO {

    private Connection koneksi() throws SQLException {
        return KoneksiDB.getInstance().getKoneksi();
    }

    @Override
    public List<Bibit> semuaBibit() throws KesalahanBasisDataException {
        String sql = "SELECT * FROM bibit ORDER BY skor_saw DESC, kode_bibit ASC";
        List<Bibit> daftar = new ArrayList<>();
        try (PreparedStatement ps = koneksi().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                daftar.add(bentukBibit(rs));
            }
            return daftar;
        } catch (SQLException e) {
            throw new KesalahanBasisDataException("Gagal memuat data bibit: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Bibit> cariBibit(String kataKunci) throws KesalahanBasisDataException {
        String sql = "SELECT * FROM bibit WHERE nama_bibit LIKE ? OR jenis_tanaman LIKE ? OR kode_bibit LIKE ? ORDER BY skor_saw DESC";
        List<Bibit> daftar = new ArrayList<>();
        String aman = (kataKunci == null) ? "" : kataKunci.trim();
        String pola = "%" + aman + "%";
        try (PreparedStatement ps = koneksi().prepareStatement(sql)) {
            ps.setString(1, pola);
            ps.setString(2, pola);
            ps.setString(3, pola);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    daftar.add(bentukBibit(rs));
                }
            }
            return daftar;
        } catch (SQLException e) {
            throw new KesalahanBasisDataException("Gagal mencari data bibit: " + e.getMessage(), e);
        }
    }

    @Override
    public void simpanBibit(Bibit b) throws KesalahanBasisDataException {
        String sql = "INSERT INTO bibit (kode_bibit, nama_bibit, jenis_tanaman, potensi_hasil, ketahanan_hama, umur_panen, biaya_benih, skor_saw) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = koneksi().prepareStatement(sql)) {
            ps.setString(1, b.getKodeBibit());
            ps.setString(2, b.getNamaBibit());
            ps.setString(3, b.getJenisTanaman());
            ps.setDouble(4, b.getPotensiHasil());
            ps.setDouble(5, b.getKetahananHama());
            ps.setInt(6, b.getUmurPanen());
            ps.setDouble(7, b.getBiayaBenih());
            ps.setDouble(8, b.getSkorSaw());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new KesalahanBasisDataException("Gagal menyimpan bibit " + b.getKodeBibit() + ": " + e.getMessage(), e);
        }
    }

    @Override
    public void hapusBibit(String kodeBibit) throws KesalahanBasisDataException {
        String sql = "DELETE FROM bibit WHERE kode_bibit = ?";
        try (PreparedStatement ps = koneksi().prepareStatement(sql)) {
            ps.setString(1, kodeBibit);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new KesalahanBasisDataException("Gagal menghapus bibit " + kodeBibit + ": " + e.getMessage(), e);
        }
    }

    @Override
    public void perbaruiSkor(String kodeBibit, double skorSaw) throws KesalahanBasisDataException {
        String sql = "UPDATE bibit SET skor_saw = ? WHERE kode_bibit = ?";
        try (PreparedStatement ps = koneksi().prepareStatement(sql)) {
            ps.setDouble(1, skorSaw);
            ps.setString(2, kodeBibit);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new KesalahanBasisDataException("Gagal memperbarui skor SAW untuk " + kodeBibit + ": " + e.getMessage(), e);
        }
    }

    @Override
    public List<Kriteria> semuaKriteria() throws KesalahanBasisDataException {
        String sql = "SELECT * FROM kriteria ORDER BY id_kriteria ASC";
        List<Kriteria> daftar = new ArrayList<>();
        try (PreparedStatement ps = koneksi().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String kodeKriteria = rs.getString("kode");
                daftar.add(new Kriteria(
                    rs.getInt("id_kriteria"),
                    kodeKriteria,
                    rs.getString("nama_kriteria"),
                    rs.getDouble("bobot"),
                    rs.getString("jenis")
                ));
            }
            return daftar;
        } catch (SQLException e) {
            throw new KesalahanBasisDataException("Gagal memuat daftar kriteria: " + e.getMessage(), e);
        }
    }

    @Override
    public void perbaruiBobotKriteria(int idKriteria, double bobotBaru) throws KesalahanBasisDataException {
        String sql = "UPDATE kriteria SET bobot = ? WHERE id_kriteria = ?";
        try (PreparedStatement ps = koneksi().prepareStatement(sql)) {
            ps.setDouble(1, bobotBaru);
            ps.setInt(2, idKriteria);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new KesalahanBasisDataException("Gagal memperbarui bobot kriteria: " + e.getMessage(), e);
        }
    }

    private Bibit bentukBibit(ResultSet rs) throws SQLException {
        return new Bibit(
            rs.getString("kode_bibit"),
            rs.getString("nama_bibit"),
            rs.getString("jenis_tanaman"),
            rs.getDouble("potensi_hasil"),
            rs.getDouble("ketahanan_hama"),
            rs.getInt("umur_panen"),
            rs.getDouble("biaya_benih"),
            rs.getDouble("skor_saw")
        );
    }
}