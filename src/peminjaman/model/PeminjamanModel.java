package peminjaman.model;

import java.sql.Date;
import java.sql.Timestamp;

public class PeminjamanModel {

    private int idPeminjaman;
    private int idMurid;
    private int idBarang;
    private Date tanggalPinjam;
    private boolean statusPengembalian;
    private Timestamp tanggalKembali;

    public int getIdPeminjaman() {
        return idPeminjaman;
    }

    public void setIdPeminjaman(int idPeminjaman) {
        this.idPeminjaman = idPeminjaman;
    }

    public int getIdMurid() {
        return idMurid;
    }

    public void setIdMurid(int idMurid) {
        this.idMurid = idMurid;
    }

    public int getIdBarang() {
        return idBarang;
    }

    public void setIdBarang(int idBarang) {
        this.idBarang = idBarang;
    }

    public Date getTanggalPinjam() {
        return tanggalPinjam;
    }

    public void setTanggalPinjam(Date tanggalPinjam) {
        this.tanggalPinjam = tanggalPinjam;
    }

    public boolean isStatusPengembalian() {
        return statusPengembalian;
    }

    public void setStatusPengembalian(boolean statusPengembalian) {
        this.statusPengembalian = statusPengembalian;
    }

    public Timestamp getTanggalKembali() {
        return tanggalKembali;
    }

    public void setTanggalKembali(Timestamp tanggalKembali) {
        this.tanggalKembali = tanggalKembali;
    }
}
