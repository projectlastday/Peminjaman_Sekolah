package peminjaman.dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import peminjaman.Koneksi;
import peminjaman.model.PeminjamanModel;

public class PeminjamanDAO {

    public String savePeminjaman(PeminjamanModel peminjaman, List<Integer> sesiIds) {
        Connection conn = null;

        try {
            conn = Koneksi.getKoneksi();
            conn.setAutoCommit(false);

            int affectedBarang = reserveBarang(conn, peminjaman.getIdBarang());
            if (affectedBarang == 0) {
                throw new SQLException("Barang sudah dipinjam dan tidak tersedia.");
            }

            int idPeminjaman = insertPeminjaman(conn, peminjaman);
            insertSesi(conn, idPeminjaman, sesiIds);

            conn.commit();
            return "SUCCESS";
        } catch (Exception e) {
            e.printStackTrace();
            rollbackQuietly(conn);
            return e.getMessage();
        } finally {
            closeQuietly(conn);
        }
    }

    public List<String[]> getPeminjamanHariIni() {
        List<String[]> list = new ArrayList<>();
        String sql = "SELECT m.nama_murid, m.kelas, b.nama_barang, "
                + "COALESCE(GROUP_CONCAT(CONCAT(sp.nama_sesi, ' (', "
                + "TIME_FORMAT(sp.jam_mulai, '%H:%i'), ' - ', TIME_FORMAT(sp.jam_selesai, '%H:%i'), ')') "
                + "ORDER BY sp.jam_mulai SEPARATOR ', '), '-') AS daftar_sesi, "
                + "CASE WHEN p.status_pengembalian = 1 THEN 'Sudah Kembali' ELSE 'Sedang Dipinjam' END AS status_label "
                + "FROM peminjaman p "
                + "JOIN murid m ON m.id_murid = p.id_murid "
                + "JOIN barang b ON b.id_barang = p.id_barang "
                + "LEFT JOIN peminjaman_sesi ps ON ps.id_peminjaman = p.id_peminjaman "
                + "LEFT JOIN sesi_pelajaran sp ON sp.id_sesi = ps.id_sesi "
                + "WHERE p.tanggal_pinjam = CURDATE() "
                + "GROUP BY p.id_peminjaman, m.nama_murid, m.kelas, b.nama_barang, p.status_pengembalian "
                + "ORDER BY p.id_peminjaman DESC";

        try (Connection conn = Koneksi.getKoneksi();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new String[]{
                    rs.getString("nama_murid"),
                    rs.getString("kelas"),
                    rs.getString("nama_barang"),
                    rs.getString("daftar_sesi"),
                    rs.getString("status_label")
                });
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }

    public List<String[]> getActivePeminjaman() {
        List<String[]> list = new ArrayList<>();
        String sql = "SELECT p.id_peminjaman, p.tanggal_pinjam, m.nama_murid, m.kelas, b.nama_barang, "
                + "COALESCE(GROUP_CONCAT(CONCAT(sp.nama_sesi, ' (', "
                + "TIME_FORMAT(sp.jam_mulai, '%H:%i'), ' - ', TIME_FORMAT(sp.jam_selesai, '%H:%i'), ')') "
                + "ORDER BY sp.jam_mulai SEPARATOR ', '), '-') AS daftar_sesi "
                + "FROM peminjaman p "
                + "JOIN murid m ON m.id_murid = p.id_murid "
                + "JOIN barang b ON b.id_barang = p.id_barang "
                + "LEFT JOIN peminjaman_sesi ps ON ps.id_peminjaman = p.id_peminjaman "
                + "LEFT JOIN sesi_pelajaran sp ON sp.id_sesi = ps.id_sesi "
                + "WHERE p.status_pengembalian = 0 "
                + "GROUP BY p.id_peminjaman, p.tanggal_pinjam, m.nama_murid, m.kelas, b.nama_barang "
                + "ORDER BY p.tanggal_pinjam DESC, p.id_peminjaman DESC";

        try (Connection conn = Koneksi.getKoneksi();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new String[]{
                    String.valueOf(rs.getInt("id_peminjaman")),
                    String.valueOf(rs.getDate("tanggal_pinjam")),
                    rs.getString("nama_murid"),
                    rs.getString("kelas"),
                    rs.getString("nama_barang"),
                    rs.getString("daftar_sesi")
                });
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }

    public List<String[]> getPeminjamanByDateRange(Date tanggalMulai, Date tanggalSelesai) {
        List<String[]> list = new ArrayList<>();
        String sql = "SELECT p.tanggal_pinjam, m.nama_murid, m.kelas, b.nama_barang, "
                + "COALESCE(GROUP_CONCAT(CONCAT(sp.nama_sesi, ' (', "
                + "TIME_FORMAT(sp.jam_mulai, '%H:%i'), ' - ', TIME_FORMAT(sp.jam_selesai, '%H:%i'), ')') "
                + "ORDER BY sp.jam_mulai SEPARATOR ', '), '-') AS daftar_sesi, "
                + "CASE WHEN p.status_pengembalian = 1 THEN 'Sudah Kembali' ELSE 'Sedang Dipinjam' END AS status_label, "
                + "COALESCE(DATE_FORMAT(p.tanggal_kembali, '%Y-%m-%d %H:%i'), '-') AS tanggal_kembali_label "
                + "FROM peminjaman p "
                + "JOIN murid m ON m.id_murid = p.id_murid "
                + "JOIN barang b ON b.id_barang = p.id_barang "
                + "LEFT JOIN peminjaman_sesi ps ON ps.id_peminjaman = p.id_peminjaman "
                + "LEFT JOIN sesi_pelajaran sp ON sp.id_sesi = ps.id_sesi "
                + "WHERE p.tanggal_pinjam BETWEEN ? AND ? "
                + "GROUP BY p.id_peminjaman, p.tanggal_pinjam, m.nama_murid, m.kelas, b.nama_barang, p.status_pengembalian, p.tanggal_kembali "
                + "ORDER BY p.tanggal_pinjam DESC, p.id_peminjaman DESC";

        try (Connection conn = Koneksi.getKoneksi();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, tanggalMulai);
            ps.setDate(2, tanggalSelesai);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new String[]{
                        String.valueOf(rs.getDate("tanggal_pinjam")),
                        rs.getString("nama_murid"),
                        rs.getString("kelas"),
                        rs.getString("nama_barang"),
                        rs.getString("daftar_sesi"),
                        rs.getString("status_label"),
                        rs.getString("tanggal_kembali_label")
                    });
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }

    public String kembalikan(int idPeminjaman) {
        Connection conn = null;

        try {
            conn = Koneksi.getKoneksi();
            conn.setAutoCommit(false);

            int idBarang = getActiveBarangId(conn, idPeminjaman);

            try (PreparedStatement ps = conn.prepareStatement(
                    "UPDATE peminjaman SET status_pengembalian = 1, tanggal_kembali = NOW() "
                    + "WHERE id_peminjaman = ? AND status_pengembalian = 0")) {
                ps.setInt(1, idPeminjaman);
                if (ps.executeUpdate() == 0) {
                    throw new SQLException("Peminjaman sudah dikembalikan atau tidak ditemukan.");
                }
            }

            try (PreparedStatement ps = conn.prepareStatement(
                    "UPDATE barang SET status_pinjam = 0 WHERE id_barang = ?")) {
                ps.setInt(1, idBarang);
                ps.executeUpdate();
            }

            conn.commit();
            return "SUCCESS";
        } catch (Exception e) {
            e.printStackTrace();
            rollbackQuietly(conn);
            return e.getMessage();
        } finally {
            closeQuietly(conn);
        }
    }

    private int reserveBarang(Connection conn, int idBarang) throws SQLException {
        String sql = "UPDATE barang SET status_pinjam = 1 WHERE id_barang = ? AND status_pinjam = 0";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idBarang);
            return ps.executeUpdate();
        }
    }

    private int insertPeminjaman(Connection conn, PeminjamanModel peminjaman) throws SQLException {
        boolean hasKodeColumn = hasKodePeminjamanColumn(conn);
        String sql;
        if (hasKodeColumn) {
            sql = "INSERT INTO peminjaman "
                    + "(kode_peminjaman, id_murid, id_barang, tanggal_pinjam, status_pengembalian) "
                    + "VALUES (?, ?, ?, ?, 0)";
        } else {
            sql = "INSERT INTO peminjaman "
                    + "(id_murid, id_barang, tanggal_pinjam, status_pengembalian) "
                    + "VALUES (?, ?, ?, 0)";
        }

        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            int idx = 1;
            if (hasKodeColumn) {
                ps.setString(idx++, "PJM-" + System.currentTimeMillis());
            }
            ps.setInt(idx++, peminjaman.getIdMurid());
            ps.setInt(idx++, peminjaman.getIdBarang());
            ps.setDate(idx, peminjaman.getTanggalPinjam());
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }

        throw new SQLException("Gagal membuat data peminjaman.");
    }

    private boolean hasKodePeminjamanColumn(Connection conn) {
        String sql = "SELECT COUNT(1) AS cnt "
                + "FROM information_schema.columns "
                + "WHERE table_schema = DATABASE() "
                + "AND table_name = 'peminjaman' "
                + "AND column_name = 'kode_peminjaman'";
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getInt("cnt") > 0;
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
        return false;
    }

    private void insertSesi(Connection conn, int idPeminjaman, List<Integer> sesiIds) throws SQLException {
        String sql = "INSERT INTO peminjaman_sesi (id_peminjaman, id_sesi) VALUES (?, ?)";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (Integer sesiId : sesiIds) {
                ps.setInt(1, idPeminjaman);
                ps.setInt(2, sesiId);
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    private int getActiveBarangId(Connection conn, int idPeminjaman) throws SQLException {
        String sql = "SELECT id_barang FROM peminjaman "
                + "WHERE id_peminjaman = ? AND status_pengembalian = 0 FOR UPDATE";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idPeminjaman);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("id_barang");
                }
            }
        }

        throw new SQLException("Data peminjaman aktif tidak ditemukan.");
    }

    private void rollbackQuietly(Connection conn) {
        if (conn != null) {
            try {
                conn.rollback();
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
        }
    }

    private void closeQuietly(Connection conn) {
        if (conn != null) {
            try {
                conn.setAutoCommit(true);
                conn.close();
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
        }
    }
}
