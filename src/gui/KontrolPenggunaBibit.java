package gui;

import basisdata.BibitDAO;
import basisdata.KoneksiDB;
import eksepsi.DataTidakValidException;
import eksepsi.KesalahanBasisDataException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.util.List;
import java.util.stream.Collectors;
import layanan.KalkulatorSAW;
import model.Bibit;
import model.BobotPengguna;

/**
 * @author Lenovo Thinkpad
 */
public class KontrolPenggunaBibit {
    private final BibitDAO dao;
    private final KalkulatorSAW kalkulator = new KalkulatorSAW();

    public KontrolPenggunaBibit(BibitDAO dao) {
        this.dao = dao;
    }

    public BibitDAO getDao() {
        return dao;
    }

    public List<Bibit> muatSemuaBibit() throws KesalahanBasisDataException {
        return dao.semuaBibit();
    }

    public void simpanBibit(Bibit bibitBaru) throws KesalahanBasisDataException, DataTidakValidException {
        if (bibitBaru == null) {
            throw new DataTidakValidException("Data bibit tidak boleh kosong.");
        }
        dao.simpanBibit(bibitBaru);
    }

    public void ubahBibit(Bibit bibitUbah) throws KesalahanBasisDataException, DataTidakValidException {
        if (bibitUbah == null) {
            throw new DataTidakValidException("Data bibit yang akan diubah tidak valid.");
        }
        try {
            Connection conn = KoneksiDB.getInstance().getKoneksi();
            String sql = "UPDATE bibit SET nama_bibit = ?, jenis_tanaman = ?, potensi_hasil = ?, "
                       + "ketahanan_hama = ?, umur_panen = ?, biaya_benih = ? WHERE kode_bibit = ?";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, bibitUbah.getNamaBibit());
                ps.setString(2, bibitUbah.getJenisTanaman());
                ps.setDouble(3, bibitUbah.getPotensiHasil());
                ps.setDouble(4, bibitUbah.getKetahananHama());
                ps.setInt(5, bibitUbah.getUmurPanen());
                ps.setDouble(6, bibitUbah.getBiayaBenih());
                ps.setString(7, bibitUbah.getKodeBibit());
                ps.executeUpdate();
            }
        } catch (Exception ex) {
            throw new KesalahanBasisDataException("Gagal mengubah data di basis data: " + ex.getMessage(), ex);
        }
    }

    public void hapusBibit(String kodeBibit) throws KesalahanBasisDataException, DataTidakValidException {
        if (kodeBibit == null || kodeBibit.isBlank()) {
            throw new DataTidakValidException("Kode bibit tidak boleh kosong.");
        }
        dao.hapusBibit(kodeBibit.trim());
    }

    public List<Bibit> hitungRekomendasi(String jenisTanaman, String kataKunci, BobotPengguna bobot)
            throws KesalahanBasisDataException, DataTidakValidException {
        if (bobot == null || bobot.totalBobot() <= 0) {
            throw new DataTidakValidException("bobot", "Total bobot prioritas harus lebih besar dari 0.");
        }

        List<Bibit> sumber = (kataKunci == null || kataKunci.isBlank())
            ? dao.semuaBibit()
            : dao.cariBibit(kataKunci.trim());

        List<Bibit> tersaring = sumber.stream()
            .filter(b -> jenisTanaman == null
                || "Semua".equalsIgnoreCase(jenisTanaman)
                || (b.getJenisTanaman() != null && b.getJenisTanaman().equalsIgnoreCase(jenisTanaman)))
            .collect(Collectors.toList());

        kalkulator.hitungSkorDenganBobot(tersaring, bobot);
        return tersaring;
    }
}