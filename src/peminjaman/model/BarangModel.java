package peminjaman.model;

public class BarangModel {

    private int idBarang;
    private String namaBarang;
    private boolean statusPinjam;

    public BarangModel() {
    }

    public BarangModel(int idBarang, String namaBarang, boolean statusPinjam) {
        this.idBarang = idBarang;
        this.namaBarang = namaBarang;
        this.statusPinjam = statusPinjam;
    }

    public int getIdBarang() {
        return idBarang;
    }

    public void setIdBarang(int idBarang) {
        this.idBarang = idBarang;
    }

    public String getNamaBarang() {
        return namaBarang;
    }

    public void setNamaBarang(String namaBarang) {
        this.namaBarang = namaBarang;
    }

    public boolean isStatusPinjam() {
        return statusPinjam;
    }

    public void setStatusPinjam(boolean statusPinjam) {
        this.statusPinjam = statusPinjam;
    }

    @Override
    public String toString() {
        return namaBarang;
    }
}
