package peminjaman.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import peminjaman.Koneksi;
import peminjaman.model.MuridModel;

public class MuridDAO {

    public String insertMurid(String namaMurid, String kelas) {
        String sql = "INSERT INTO murid (nama_murid, kelas) VALUES (?, ?)";

        try (Connection conn = Koneksi.getKoneksi();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, namaMurid);
            ps.setString(2, kelas);
            ps.executeUpdate();
            return "SUCCESS";
        } catch (Exception e) {
            e.printStackTrace();
            return e.getMessage();
        }
    }

    public List<MuridModel> getAllMurid() {
        List<MuridModel> list = new ArrayList<>();
        String sql = "SELECT id_murid, nama_murid, kelas FROM murid ORDER BY nama_murid";

        try (Connection conn = Koneksi.getKoneksi();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new MuridModel(
                        rs.getInt("id_murid"),
                        rs.getString("nama_murid"),
                        rs.getString("kelas")
                ));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }
}
