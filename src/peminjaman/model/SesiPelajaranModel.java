package peminjaman.model;

import java.sql.Time;

public class SesiPelajaranModel {

    private int idSesi;
    private String namaSesi;
    private Time jamMulai;
    private Time jamSelesai;

    public SesiPelajaranModel() {
    }

    public SesiPelajaranModel(int idSesi, String namaSesi, Time jamMulai, Time jamSelesai) {
        this.idSesi = idSesi;
        this.namaSesi = namaSesi;
        this.jamMulai = jamMulai;
        this.jamSelesai = jamSelesai;
    }

    public int getIdSesi() {
        return idSesi;
    }

    public void setIdSesi(int idSesi) {
        this.idSesi = idSesi;
    }

    public String getNamaSesi() {
        return namaSesi;
    }

    public void setNamaSesi(String namaSesi) {
        this.namaSesi = namaSesi;
    }

    public Time getJamMulai() {
        return jamMulai;
    }

    public void setJamMulai(Time jamMulai) {
        this.jamMulai = jamMulai;
    }

    public Time getJamSelesai() {
        return jamSelesai;
    }

    public void setJamSelesai(Time jamSelesai) {
        this.jamSelesai = jamSelesai;
    }
}
