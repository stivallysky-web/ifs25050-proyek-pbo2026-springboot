package org.delcom.ifs25050springbootsopanchat.adapter.repository;

import org.delcom.ifs25050springbootsopanchat.domain.entity.Role;
import org.delcom.ifs25050springbootsopanchat.domain.entity.TipeMahasiswa;
import org.delcom.ifs25050springbootsopanchat.domain.entity.User;
import org.delcom.ifs25050springbootsopanchat.domain.repository.IUserRepository;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class JdbcUserRepository implements IUserRepository {
    private static final String SELECT_COLUMNS =
            "SELECT id, username, password_hash, full_name, role, tipe_mahasiswa, "
            + "prodi, kelas, nama_asrama, nomor_kamar, nama_kontak_asrama, nama_dosen_wali, photo_path, created_at FROM users ";

    private final DataSource dataSource;

    public JdbcUserRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public User save(User user) {
        if (user.getId() == null) {
            return insert(user);
        }
        return update(user);
    }

    private User insert(User user) {
        String sql = "INSERT INTO users (username, password_hash, full_name, role, tipe_mahasiswa, "
                + "prodi, kelas, nama_asrama, nomor_kamar, nama_kontak_asrama, nama_dosen_wali, photo_path, created_at) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, user.getUsername());
            ps.setString(2, user.getPasswordHash());
            ps.setString(3, user.getFullName());
            ps.setString(4, user.getRole().name());
            ps.setString(5, user.getTipeMahasiswa().name());
            ps.setString(6, user.getProdi());
            ps.setString(7, user.getKelas());
            ps.setString(8, user.getNamaAsrama());
            ps.setString(9, user.getNomorKamar());
            ps.setString(10, user.getNamaKontakAsrama());
            ps.setString(11, user.getNamaDosenWali());
            ps.setString(12, user.getPhotoPath());
            ps.setTimestamp(13, Timestamp.valueOf(user.getCreatedAt()));
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    user.setId(keys.getInt(1));
                }
            }
            return user;
        } catch (SQLException e) {
            throw new IllegalStateException("Gagal menyimpan user.", e);
        }
    }

    private User update(User user) {
        String sql = "UPDATE users SET full_name=?, password_hash=?, role=?, tipe_mahasiswa=?, "
                + "prodi=?, kelas=?, nama_asrama=?, nomor_kamar=?, nama_kontak_asrama=?, nama_dosen_wali=?, photo_path=? "
                + "WHERE id=?";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, user.getFullName());
            ps.setString(2, user.getPasswordHash());
            ps.setString(3, user.getRole().name());
            ps.setString(4, user.getTipeMahasiswa().name());
            ps.setString(5, user.getProdi());
            ps.setString(6, user.getKelas());
            ps.setString(7, user.getNamaAsrama());
            ps.setString(8, user.getNomorKamar());
            ps.setString(9, user.getNamaKontakAsrama());
            ps.setString(10, user.getNamaDosenWali());
            ps.setString(11, user.getPhotoPath());
            ps.setInt(12, user.getId());
            ps.executeUpdate();
            return user;
        } catch (SQLException e) {
            throw new IllegalStateException("Gagal memperbarui user.", e);
        }
    }

    @Override
    public Optional<User> findById(Integer id) {
        String sql = SELECT_COLUMNS + "WHERE id = ?";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Gagal mencari user berdasarkan id.", e);
        }
    }

    @Override
    public Optional<User> findByUsername(String username) {
        String sql = SELECT_COLUMNS + "WHERE username = ?";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Gagal mencari user berdasarkan username.", e);
        }
    }

    @Override
    public List<User> findAll() {
        String sql = SELECT_COLUMNS + "ORDER BY id ASC";
        List<User> list = new ArrayList<>();
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
            return list;
        } catch (SQLException e) {
            throw new IllegalStateException("Gagal mengambil daftar user.", e);
        }
    }

    @Override
    public void deleteById(Integer id) {
        String sql = "DELETE FROM users WHERE id = ?";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("Gagal menghapus user.", e);
        }
    }

    private User mapRow(ResultSet rs) throws SQLException {
        User user = new User();
        user.setId(rs.getInt("id"));
        user.setUsername(rs.getString("username"));
        user.setPasswordHash(rs.getString("password_hash"));
        user.setFullName(rs.getString("full_name"));
        user.setRole(Role.valueOf(rs.getString("role")));
        user.setTipeMahasiswa(TipeMahasiswa.valueOf(rs.getString("tipe_mahasiswa")));
        user.setProdi(rs.getString("prodi"));
        user.setKelas(rs.getString("kelas"));
        user.setNamaAsrama(rs.getString("nama_asrama"));
        user.setNomorKamar(rs.getString("nomor_kamar"));
        user.setNamaKontakAsrama(rs.getString("nama_kontak_asrama"));
        user.setNamaDosenWali(rs.getString("nama_dosen_wali"));
        user.setPhotoPath(rs.getString("photo_path"));
        user.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        return user;
    }
}