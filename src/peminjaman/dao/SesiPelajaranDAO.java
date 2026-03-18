package peminjaman.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import peminjaman.Koneksi;
import peminjaman.model.SesiPelajaranModel;

public class SesiPelajaranDAO {

    public List<SesiPelajaranModel> getAllSesi() {
        List<SesiPelajaranModel> list = new ArrayList<>();
        String sql = "SELECT id_sesi, nama_sesi, jam_mulai, jam_selesai "
                + "FROM sesi_pelajaran ORDER BY jam_mulai, id_sesi";

        try (Connection conn = Koneksi.getKoneksi();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new SesiPelajaranModel(
                        rs.getInt("id_sesi"),
                        rs.getString("nama_sesi"),
                        rs.getTime("jam_mulai"),
                        rs.getTime("jam_selesai")
                ));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }
}
