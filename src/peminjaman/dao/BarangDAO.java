package peminjaman.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import peminjaman.Koneksi;
import peminjaman.model.BarangModel;

public class BarangDAO {

    public String insertBarang(String namaBarang) {
        String sql = "INSERT INTO barang (nama_barang, status_pinjam) VALUES (?, 0)";

        try (Connection conn = Koneksi.getKoneksi();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, namaBarang);
            ps.executeUpdate();
            return "SUCCESS";
        } catch (Exception e) {
            e.printStackTrace();
            return e.getMessage();
        }
    }

    public List<BarangModel> getAllBarang() {
        List<BarangModel> list = new ArrayList<>();
        String sql = "SELECT id_barang, nama_barang, status_pinjam FROM barang ORDER BY nama_barang";

        try (Connection conn = Koneksi.getKoneksi();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new BarangModel(
                        rs.getInt("id_barang"),
                        rs.getString("nama_barang"),
                        rs.getBoolean("status_pinjam")
                ));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }

    public List<BarangModel> getAvailableBarang() {
        List<BarangModel> list = new ArrayList<>();
        String sql = "SELECT id_barang, nama_barang, status_pinjam "
                + "FROM barang WHERE status_pinjam = 0 ORDER BY nama_barang";

        try (Connection conn = Koneksi.getKoneksi();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new BarangModel(
                        rs.getInt("id_barang"),
                        rs.getString("nama_barang"),
                        rs.getBoolean("status_pinjam")
                ));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }
}
