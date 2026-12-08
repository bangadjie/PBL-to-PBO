package backend;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

public class PostgresKlaimRepository implements KlaimRepository {
    private static final String SELECT_BASE =
        "SELECT k.*, b.nama_barang, b.status::text AS status_barang, u.nama_lengkap AS nama_claimer " +
        "FROM klaim k " +
        "JOIN barang b ON k.item_id = b.id_barang " +
        "JOIN users u ON k.claimer_id = u.nim ";

    private static Klaim fromRow(ResultSet rs) throws SQLException {
        Klaim k = new Klaim(
            rs.getInt("id_klaim"),
            rs.getString("kode_tiket"),
            rs.getInt("item_id"),
            rs.getString("claimer_id"),
            rs.getString("bukti_kepemilikan"),
            rs.getString("status_klaim")
        );
        k.setAdminNim(rs.getString("admin_id"));
        k.setBuktiSerahTerima(rs.getString("bukti_serah_terima"));
        k.setCiriKhusus(rs.getString("ciri_khusus"));
        k.setRedeemCodeHash(rs.getString("redeem_code_hash"));
        k.setRedeemExpiresAt(rs.getTimestamp("redeem_expires_at"));
        k.setRedeemUsedAt(rs.getTimestamp("redeem_used_at"));
        k.setAlasanPenolakan(rs.getString("alasan_penolakan"));
        k.setNamaBarang(rs.getString("nama_barang"));
        k.setNamaClaimer(rs.getString("nama_claimer"));
        k.setStatusBarang(rs.getString("status_barang"));
        return k;
    }

    @Override
    public void expireOverdue() {
        String sql = "UPDATE klaim SET status_klaim = 'Ditolak', " +
                     "alasan_penolakan = 'Kode redeem kedaluwarsa (24 jam).' " +
                     "WHERE status_klaim = 'Diajukan' AND redeem_expires_at IS NOT NULL AND redeem_expires_at <= NOW()";
        try (Connection con = DBHelper.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Gagal memperbarui klaim kedaluwarsa: " + e.getMessage(), e);
        }
    }

    @Override
    public Klaim findById(int idKlaim) {
        String sql = SELECT_BASE + "WHERE k.id_klaim = ?";
        try (Connection con = DBHelper.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idKlaim);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return fromRow(rs);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Gagal membaca data klaim berdasarkan ID", e);
        }
        return null;
    }

    @Override
    public Klaim findByTicket(String kodeTiket) {
        String sql = SELECT_BASE + "WHERE UPPER(k.kode_tiket) = UPPER(?)";
        try (Connection con = DBHelper.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, kodeTiket.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return fromRow(rs);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Gagal mencari tiket klaim", e);
        }
        return null;
    }

    @Override
    public ArrayList<Klaim> findPending() {
        ArrayList<Klaim> list = new ArrayList<>();
        String sql = SELECT_BASE + "WHERE k.status_klaim = 'Diajukan' ORDER BY k.id_klaim DESC";
        try (Connection con = DBHelper.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(fromRow(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Gagal memuat daftar klaim pending", e);
        }
        return list;
    }

    @Override
    public void simpanPersetujuan(Klaim klaim) throws VerifikasiKlaimException {
        String sqlKlaim = "UPDATE klaim SET status_klaim = 'Disetujui', admin_id = ?, " +
                          "redeem_used_at = NOW(), bukti_serah_terima = ?, alasan_penolakan = NULL " +
                          "WHERE id_klaim = ? AND status_klaim = 'Diajukan'";
        String sqlBarang = "UPDATE barang SET status = 'Selesai' WHERE id_barang = ? AND status = 'Tersedia'";
        String sqlTolakLain = "UPDATE klaim SET status_klaim = 'Ditolak', " +
                              "alasan_penolakan = 'Barang sudah diklaim pengguna lain.' " +
                              "WHERE item_id = ? AND id_klaim <> ? AND status_klaim = 'Diajukan'";

        try (Connection con = DBHelper.getConnection()) {
            try (PreparedStatement ps = con.prepareStatement(sqlKlaim)) {
                ps.setString(1, klaim.getAdminNim());
                ps.setString(2, klaim.getBuktiSerahTerima());
                ps.setInt(3, klaim.getIdKlaim());
                if (ps.executeUpdate() != 1) {
                    throw new VerifikasiKlaimException("Status klaim sudah berubah sebelum disimpan.");
                }
            }

            try (PreparedStatement ps = con.prepareStatement(sqlBarang)) {
                ps.setInt(1, klaim.getItemId());
                if (ps.executeUpdate() != 1) {
                    throw new VerifikasiKlaimException("Barang sudah diklaim pengguna lain.");
                }
            }

            try (PreparedStatement ps = con.prepareStatement(sqlTolakLain)) {
                ps.setInt(1, klaim.getItemId());
                ps.setInt(2, klaim.getIdKlaim());
                ps.executeUpdate();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Gagal menyimpan persetujuan klaim", e);
        }
    }

    @Override
    public void simpanPenolakan(Klaim klaim) throws VerifikasiKlaimException {
        String sql = "UPDATE klaim SET status_klaim = 'Ditolak', alasan_penolakan = ?, admin_id = ? " +
                     "WHERE id_klaim = ? AND status_klaim = 'Diajukan'";
        try (Connection con = DBHelper.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, klaim.getAlasanPenolakan());
            ps.setString(2, klaim.getAdminNim());
            ps.setInt(3, klaim.getIdKlaim());
            if (ps.executeUpdate() != 1) {
                throw new VerifikasiKlaimException("Klaim gagal ditolak atau statusnya sudah berubah.");
            }
        } catch (SQLException e) {
            throw new RuntimeException("Gagal menyimpan penolakan klaim", e);
        }
    }
}