package basisdata;

import eksepsi.KesalahanBasisDataException;
import java.util.List;
import model.Bibit;
import model.Kriteria;
/**
 *
 * @author Lenovo Thinkpad
 */
/*
 * Atribusi AI: Antarmuka BibitDAO mengadaptasi struktur AlatDAO pada Job Sheet 8
 * agar lapisan atas terpisah dari detail implementasi basis data.
 */
public interface BibitDAO {
    List<Bibit> semuaBibit() throws KesalahanBasisDataException;
    List<Bibit> cariBibit(String kataKunci) throws KesalahanBasisDataException;
    void simpanBibit(Bibit bibit) throws KesalahanBasisDataException;
    void hapusBibit(String kodeBibit) throws KesalahanBasisDataException;
    void perbaruiSkor(String kodeBibit, double skorSaw) throws KesalahanBasisDataException;
    List<Kriteria> semuaKriteria() throws KesalahanBasisDataException;
    void perbaruiBobotKriteria(int idKriteria, double bobotBaru) throws KesalahanBasisDataException;
}