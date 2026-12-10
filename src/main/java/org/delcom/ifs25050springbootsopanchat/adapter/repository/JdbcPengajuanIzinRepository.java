package org.delcom.ifs25050springbootsopanchat.adapter.repository;

import org.delcom.ifs25050springbootsopanchat.domain.entity.JenisIzin;
import org.delcom.ifs25050springbootsopanchat.domain.entity.PengajuanIzin;
import org.delcom.ifs25050springbootsopanchat.domain.entity.StatusIzin;
import org.delcom.ifs25050springbootsopanchat.domain.repository.IPengajuanIzinRepository;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class JdbcPengajuanIzinRepository implements IPengajuanIzinRepository {
    private static final String SELECT_COLUMNS =
            "SELECT id, user_id, jenis_izin, keperluan, detail_spesifik, mata_kuliah_terdampak, "
            + "tanggal_mulai, tanggal_selesai, ada_surat_klinik, status, proof_path, created_at, updated_at FROM pengajuan_izin ";

    private final DataSource dataSource;

    public JdbcPengajuanIzinRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public PengajuanIzin save(PengajuanIzin izin) {
        if (izin.getId() == null) {
            return insert(izin);
        }
        return update(izin);
    }

    private PengajuanIzin insert(PengajuanIzin izin) {
        String sql = "INSERT INTO pengajuan_izin (user_id, jenis_izin, keperluan, detail_spesifik, "
                + "mata_kuliah_terdampak, tanggal_mulai, tanggal_selesai, ada_surat_klinik, status, proof_path, created_at, updated_at) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, izin.getUserId());
            ps.setString(2, izin.getJenisIzin().name());
            ps.setString(3, izin.getKeperluan());
            ps.setString(4, izin.getDetailSpesifik());
            ps.setString(5, izin.getMataKuliahTerdampak());
            setNullableTimestamp(ps, 6, izin.getTanggalMulai());
            setNullableTimestamp(ps, 7, izin.getTanggalSelesai());
            ps.setBoolean(8, izin.isAdaSuratKlinik());
            ps.setString(9, izin.getStatus().name());
            ps.setString(10, izin.getProofPath());
            ps.setTimestamp(11, Timestamp.valueOf(izin.getCreatedAt()));
            ps.setTimestamp(12, Timestamp.valueOf(izin.getUpdatedAt()));
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    izin.setId(keys.getInt(1));
                }
            }
            return izin;
        } catch (SQLException e) {
            throw new IllegalStateException("Gagal menyimpan pengajuan izin.", e);
        }
    }

    private PengajuanIzin update(PengajuanIzin izin) {
        String sql = "UPDATE pengajuan_izin SET jenis_izin=?, keperluan=?, detail_spesifik=?, "
                + "mata_kuliah_terdampak=?, tanggal_mulai=?, tanggal_selesai=?, ada_surat_klinik=?, "
                + "status=?, proof_path=?, updated_at=? WHERE id=?";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, izin.getJenisIzin().name());
            ps.setString(2, izin.getKeperluan());
            ps.setString(3, izin.getDetailSpesifik());
            ps.setString(4, izin.getMataKuliahTerdampak());
            setNullableTimestamp(ps, 5, izin.getTanggalMulai());
            setNullableTimestamp(ps, 6, izin.getTanggalSelesai());
            ps.setBoolean(7, izin.isAdaSuratKlinik());
            ps.setString(8, izin.getStatus().name());
            ps.setString(9, izin.getProofPath());
            ps.setTimestamp(10, Timestamp.valueOf(izin.getUpdatedAt()));
            ps.setInt(11, izin.getId());
            ps.executeUpdate();
            return izin;
        } catch (SQLException e) {
            throw new IllegalStateException("Gagal memperbarui pengajuan izin.", e);
        }
    }

    @Override
    public Optional<PengajuanIzin> findById(Integer id) {
        String sql = SELECT_COLUMNS + "WHERE id = ?";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Gagal mencari pengajuan izin.", e);
        }
    }

    @Override
    public List<PengajuanIzin> findByUserId(Integer userId) {
        String sql = SELECT_COLUMNS + "WHERE user_id = ? ORDER BY created_at DESC";
        List<PengajuanIzin> list = new ArrayList<>();
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
            return list;
        } catch (SQLException e) {
            throw new IllegalStateException("Gagal mengambil pengajuan izin user.", e);
        }
    }

    @Override
    public List<PengajuanIzin> findAll() {
        String sql = SELECT_COLUMNS + "ORDER BY created_at DESC";
        List<PengajuanIzin> list = new ArrayList<>();
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
            return list;
        } catch (SQLException e) {
            throw new IllegalStateException("Gagal mengambil semua pengajuan izin.", e);
        }
    }

    @Override
    public void deleteById(Integer id) {
        String sql = "DELETE FROM pengajuan_izin WHERE id = ?";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("Gagal menghapus pengajuan izin.", e);
        }
    }

    private static void setNullableTimestamp(PreparedStatement ps, int idx, java.time.LocalDateTime dt) throws SQLException {
        if (dt == null) {
            ps.setNull(idx, Types.TIMESTAMP);
        } else {
            ps.setTimestamp(idx, Timestamp.valueOf(dt));
        }
    }

    private PengajuanIzin mapRow(ResultSet rs) throws SQLException {
        PengajuanIzin izin = new PengajuanIzin();
        izin.setId(rs.getInt("id"));
        izin.setUserId(rs.getInt("user_id"));
        izin.setJenisIzin(JenisIzin.valueOf(rs.getString("jenis_izin")));
        izin.setKeperluan(rs.getString("keperluan"));
        izin.setDetailSpesifik(rs.getString("detail_spesifik"));
        izin.setMataKuliahTerdampak(rs.getString("mata_kuliah_terdampak"));
        Timestamp mulai = rs.getTimestamp("tanggal_mulai");
        Timestamp selesai = rs.getTimestamp("tanggal_selesai");
        izin.setTanggalMulai(mulai != null ? mulai.toLocalDateTime() : null);
        izin.setTanggalSelesai(selesai != null ? selesai.toLocalDateTime() : null);
        izin.setAdaSuratKlinik(rs.getBoolean("ada_surat_klinik"));
        izin.setStatus(StatusIzin.valueOf(rs.getString("status")));
        izin.setProofPath(rs.getString("proof_path"));
        izin.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        izin.setUpdatedAt(rs.getTimestamp("updated_at").toLocalDateTime());
        return izin;
    }
}