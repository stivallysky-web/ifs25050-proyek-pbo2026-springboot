package org.delcom.ifs25050springbootsopanchat.adapter.repository;

import org.delcom.ifs25050springbootsopanchat.domain.entity.DrafPesanWA;
import org.delcom.ifs25050springbootsopanchat.domain.repository.IDrafPesanRepository;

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

public class JdbcDrafPesanRepository implements IDrafPesanRepository {
    private static final String SELECT_COLUMNS =
            "SELECT id, pengajuan_izin_id, user_id, tujuan_penerima, isi_pesan, sumber_generator, created_at FROM draf_pesan_wa ";

    private final DataSource dataSource;

    public JdbcDrafPesanRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public DrafPesanWA save(DrafPesanWA draf) {
        if (draf.getId() == null) {
            return insert(draf);
        }
        return update(draf);
    }

    private DrafPesanWA insert(DrafPesanWA draf) {
        String sql = "INSERT INTO draf_pesan_wa (pengajuan_izin_id, user_id, tujuan_penerima, isi_pesan, sumber_generator, created_at) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, draf.getPengajuanIzinId());
            ps.setInt(2, draf.getUserId());
            ps.setString(3, draf.getTujuanPenerima());
            ps.setString(4, draf.getIsiPesan());
            ps.setString(5, draf.getSumberGenerator());
            ps.setTimestamp(6, Timestamp.valueOf(draf.getCreatedAt()));
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    draf.setId(keys.getInt(1));
                }
            }
            return draf;
        } catch (SQLException e) {
            throw new IllegalStateException("Gagal menyimpan draf pesan.", e);
        }
    }

    private DrafPesanWA update(DrafPesanWA draf) {
        String sql = "UPDATE draf_pesan_wa SET tujuan_penerima=?, isi_pesan=?, sumber_generator=? WHERE id=?";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, draf.getTujuanPenerima());
            ps.setString(2, draf.getIsiPesan());
            ps.setString(3, draf.getSumberGenerator());
            ps.setInt(4, draf.getId());
            ps.executeUpdate();
            return draf;
        } catch (SQLException e) {
            throw new IllegalStateException("Gagal memperbarui draf pesan.", e);
        }
    }

    @Override
    public Optional<DrafPesanWA> findById(Integer id) {
        String sql = SELECT_COLUMNS + "WHERE id = ?";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Gagal mencari draf pesan.", e);
        }
    }

    @Override
    public List<DrafPesanWA> findAll() {
        return queryList(SELECT_COLUMNS + "ORDER BY created_at DESC", null);
    }

    @Override
    public List<DrafPesanWA> findByPengajuanIzinId(Integer pengajuanIzinId) {
        return queryList(SELECT_COLUMNS + "WHERE pengajuan_izin_id = ? ORDER BY created_at DESC", pengajuanIzinId);
    }

    @Override
    public List<DrafPesanWA> findByUserId(Integer userId) {
        return queryList(SELECT_COLUMNS + "WHERE user_id = ? ORDER BY created_at DESC", userId);
    }

    @Override
    public void deleteById(Integer id) {
        executeDelete("DELETE FROM draf_pesan_wa WHERE id = ?", id);
    }

    @Override
    public void deleteByPengajuanIzinId(Integer pengajuanIzinId) {
        executeDelete("DELETE FROM draf_pesan_wa WHERE pengajuan_izin_id = ?", pengajuanIzinId);
    }

    private List<DrafPesanWA> queryList(String sql, Integer param) {
        List<DrafPesanWA> list = new ArrayList<>();
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (param != null) {
                ps.setInt(1, param);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
            return list;
        } catch (SQLException e) {
            throw new IllegalStateException("Gagal membaca daftar draf pesan.", e);
        }
    }

    private void executeDelete(String sql, Integer id) {
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("Gagal menghapus draf pesan.", e);
        }
    }

    private DrafPesanWA mapRow(ResultSet rs) throws SQLException {
        DrafPesanWA draf = new DrafPesanWA();
        draf.setId(rs.getInt("id"));
        draf.setPengajuanIzinId(rs.getInt("pengajuan_izin_id"));
        draf.setUserId(rs.getInt("user_id"));
        draf.setTujuanPenerima(rs.getString("tujuan_penerima"));
        draf.setIsiPesan(rs.getString("isi_pesan"));
        draf.setSumberGenerator(rs.getString("sumber_generator"));
        draf.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        return draf;
    }
}