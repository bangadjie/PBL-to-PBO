package backend;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

public class PostgresUserRepository implements UserRepository {
    private static final String SELECT_BASE =
        "SELECT nim, username, nama_lengkap, email, password, role::text AS role, " +
        "jurusan, kelas, no_telepon, status_akun FROM users ";

    // Memetakan baris tabel users menjadi subclass yang tepat secara polimorfik
    private static User fromRow(ResultSet rs) throws SQLException {
        String nim = rs.getString("nim");
        String username = rs.getString("username");
        String nama = rs.getString("nama_lengkap");
        String email = rs.getString("email");
        String role = rs.getString("role");
        String status = rs.getString("status_akun");

        User user;
        if ("Super Admin".equals(role)) {
            user = new SuperAdmin(nim, username, nama, email, status);
        } else if ("Admin".equals(role)) {
            user = new Admin(nim, username, nama, email, status);
        } else {
            user = new Mahasiswa(nim, username, nama, email, status);
        }

        user.setPasswordHash(rs.getString("password"));
        user.setJurusan(rs.getString("jurusan"));
        user.setKelas(rs.getString("kelas"));
        user.setNoTelepon(rs.getString("no_telepon"));
        return user;
    }

    @Override
    public User findByEmail(String email) {
        String sql = SELECT_BASE + "WHERE LOWER(email) = LOWER(?)";
        try (Connection con = AuthDBHelper.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, email.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return fromRow(rs);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Gagal membaca pengguna berdasarkan email: " + e.getMessage(), e);
        }
        return null;
    }

    @Override
    public User findByNim(String nim) {
        String sql = SELECT_BASE + "WHERE nim = ?";
        try (Connection con = AuthDBHelper.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, nim.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return fromRow(rs);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Gagal membaca pengguna berdasarkan NIM: " + e.getMessage(), e);
        }
        return null;
    }

    @Override
    public ArrayList<User> findAll() {
        ArrayList<User> list = new ArrayList<>();
        String sql = SELECT_BASE + "ORDER BY role, nama_lengkap";
        try (Connection con = AuthDBHelper.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(fromRow(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Gagal memuat daftar pengguna: " + e.getMessage(), e);
        }
        return list;
    }

    @Override
    public boolean existsNim(String nim) {
        String sql = "SELECT 1 FROM users WHERE nim = ?";
        try (Connection con = AuthDBHelper.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, nim.trim());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Gagal memeriksa NIM: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean existsEmail(String email) {
        String sql = "SELECT 1 FROM users WHERE LOWER(email) = LOWER(?)";
        try (Connection con = AuthDBHelper.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, email.trim());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Gagal memeriksa email: " + e.getMessage(), e);
        }
    }

    @Override
    public void save(User user) {
        String sql = "INSERT INTO users (nim, username, nama_lengkap, email, password, role, jurusan, kelas, no_telepon, status_akun) " +
                     "VALUES (?, ?, ?, ?, ?, ?::user_role, ?, ?, ?, ?)";
        try (Connection con = AuthDBHelper.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, user.getNim());
            ps.setString(2, user.getUsername());
            ps.setString(3, user.getNamaLengkap());
            ps.setString(4, user.getEmail());
            ps.setString(5, user.getPasswordHash());
            ps.setString(6, user.getRoleName());
            ps.setString(7, user.getJurusan());
            ps.setString(8, user.getKelas());
            ps.setString(9, user.getNoTelepon());
            ps.setString(10, user.getStatusAkun());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Gagal menyimpan pengguna baru: " + e.getMessage(), e);
        }
    }

    @Override
    public void updateRoleAndStatus(String nim, String roleBaru, String statusBaru) {
        String sql = "UPDATE users SET role = ?::user_role, status_akun = ? WHERE nim = ?";
        try (Connection con = AuthDBHelper.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, roleBaru);
            ps.setString(2, statusBaru);
            ps.setString(3, nim);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Gagal memperbarui peran pengguna: " + e.getMessage(), e);
        }
    }
}