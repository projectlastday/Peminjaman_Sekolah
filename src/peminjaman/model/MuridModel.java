package peminjaman.model;

public class MuridModel {

    private int idMurid;
    private String namaMurid;
    private String kelas;

    public MuridModel() {
    }

    public MuridModel(int idMurid, String namaMurid, String kelas) {
        this.idMurid = idMurid;
        this.namaMurid = namaMurid;
        this.kelas = kelas;
    }

    public int getIdMurid() {
        return idMurid;
    }

    public void setIdMurid(int idMurid) {
        this.idMurid = idMurid;
    }

    public String getNamaMurid() {
        return namaMurid;
    }

    public void setNamaMurid(String namaMurid) {
        this.namaMurid = namaMurid;
    }

    public String getKelas() {
        return kelas;
    }

    public void setKelas(String kelas) {
        this.kelas = kelas;
    }

    @Override
    public String toString() {
        return namaMurid;
    }
}
