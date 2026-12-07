package org.delcom.ifs25050springbootsopanchat.adapter;

import org.delcom.ifs25050springbootsopanchat.adapter.repository.*;
import org.delcom.ifs25050springbootsopanchat.domain.entity.*;
import org.h2.jdbcx.JdbcDataSource;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import javax.sql.DataSource;
import java.io.PrintWriter;
import java.lang.reflect.Proxy;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.UUID;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.*;

class JdbcRepositoryH2Test {
    private JdbcUserRepository userRepo;
    private JdbcPengajuanIzinRepository pengajuanRepo;
    private JdbcDrafPesanRepository drafRepo;

    @BeforeEach
    void setUp() {
        JdbcDataSource ds = new JdbcDataSource();
        ds.setURL("jdbc:h2:mem:test_" + UUID.randomUUID() + ";MODE=PostgreSQL;DB_CLOSE_DELAY=-1");
        ds.setUser("sa");
        ds.setPassword("");
        new SchemaInitializer(ds).initialize();
        userRepo = new JdbcUserRepository(ds);
        pengajuanRepo = new JdbcPengajuanIzinRepository(ds);
        drafRepo = new JdbcDrafPesanRepository(ds);
    }

    @Test
    void testJdbcCrudEndToEndOnH2PostgresMode() {
        assertTrue(userRepo.findById(999).isEmpty());
        assertTrue(userRepo.findByUsername("missing").isEmpty());
        assertTrue(pengajuanRepo.findById(999).isEmpty());
        assertTrue(drafRepo.findById(999).isEmpty());

        User user = new User();
        user.setUsername("11S25050");
        user.setPasswordHash("hashed");
        user.setFullName("Stivent Allysky");
        user.setRole(Role.USER);
        user.setTipeMahasiswa(TipeMahasiswa.REGULER);
        user.setProdi("S-1 Informatika");
        user.setKelas("12S");
        user.setNamaAsrama("Pniel");
        user.setNomorKamar("101");
        user.setNamaKontakAsrama("Pak Roy");
        user.setNamaDosenWali("Ibu Eka");
        userRepo.save(user);
        assertNotNull(user.getId());

        user.setFullName("Stivent Updated");
        userRepo.save(user);
        assertEquals("Stivent Updated", userRepo.findById(user.getId()).orElseThrow().getFullName());
        assertTrue(userRepo.findByUsername("11S25050").isPresent());
        assertEquals(1, userRepo.findAll().size());

        PengajuanIzin izin = new PengajuanIzin();
        izin.setUserId(user.getId());
        izin.setJenisIzin(JenisIzin.KELUAR);
        izin.setKeperluan("Beli komponen");
        izin.setDetailSpesifik("Balige");
        izin.setMataKuliahTerdampak("PBO");
        izin.setTanggalMulai(LocalDateTime.of(2026, 12, 8, 9, 0));
        izin.setTanggalSelesai(LocalDateTime.of(2026, 12, 8, 12, 0));
        izin.setStatus(StatusIzin.DIAJUKAN);
        pengajuanRepo.save(izin);
        assertNotNull(izin.getId());
        assertEquals(1, pengajuanRepo.findAll().size());

        izin.setKeperluan("Beli komponen praktikum");
        izin.setTanggalMulai(null);
        izin.setTanggalSelesai(null);
        pengajuanRepo.save(izin);
        PengajuanIzin reloaded = pengajuanRepo.findById(izin.getId()).orElseThrow();
        assertNull(reloaded.getTanggalMulai());
        assertNull(reloaded.getTanggalSelesai());
        assertEquals(1, pengajuanRepo.findByUserId(user.getId()).size());

        DrafPesanWA draf = new DrafPesanWA(izin.getId(), user.getId(), "Pembina", "Selamat pagi", "AI");
        drafRepo.save(draf);
        assertNotNull(draf.getId());
        draf.setIsiPesan("Selamat siang");
        drafRepo.save(draf);
        assertEquals("Selamat siang", drafRepo.findById(draf.getId()).orElseThrow().getIsiPesan());
        assertEquals(1, drafRepo.findAll().size());
        assertEquals(1, drafRepo.findByPengajuanIzinId(izin.getId()).size());
        assertEquals(1, drafRepo.findByUserId(user.getId()).size());

        drafRepo.deleteById(draf.getId());
        assertTrue(drafRepo.findById(draf.getId()).isEmpty());
        drafRepo.deleteByPengajuanIzinId(izin.getId());
        pengajuanRepo.deleteById(izin.getId());
        assertTrue(pengajuanRepo.findById(izin.getId()).isEmpty());
        userRepo.deleteById(user.getId());
        assertTrue(userRepo.findById(user.getId()).isEmpty());
    }

    @Test
    void testJdbcSqlExceptionAndEmptyGeneratedKeysBranches() {
        DataSource failingDs = failingDataSource();
        assertThrows(IllegalStateException.class, () -> new SchemaInitializer(failingDs).initialize());

        JdbcUserRepository badUser = new JdbcUserRepository(failingDs);
        User u = new User();
        u.setUsername("u");
        u.setPasswordHash("p");
        u.setFullName("n");
        assertThrows(IllegalStateException.class, () -> badUser.save(u));
        u.setId(1);
        assertThrows(IllegalStateException.class, () -> badUser.save(u));
        assertThrows(IllegalStateException.class, () -> badUser.findById(1));
        assertThrows(IllegalStateException.class, () -> badUser.findByUsername("u"));
        assertThrows(IllegalStateException.class, badUser::findAll);
        assertThrows(IllegalStateException.class, () -> badUser.deleteById(1));

        JdbcPengajuanIzinRepository badIzin = new JdbcPengajuanIzinRepository(failingDs);
        PengajuanIzin p = new PengajuanIzin();
        p.setUserId(1);
        p.setJenisIzin(JenisIzin.KELUAR);
        p.setKeperluan("k");
        assertThrows(IllegalStateException.class, () -> badIzin.save(p));
        p.setId(1);
        assertThrows(IllegalStateException.class, () -> badIzin.save(p));
        assertThrows(IllegalStateException.class, () -> badIzin.findById(1));
        assertThrows(IllegalStateException.class, () -> badIzin.findByUserId(1));
        assertThrows(IllegalStateException.class, badIzin::findAll);
        assertThrows(IllegalStateException.class, () -> badIzin.deleteById(1));

        JdbcDrafPesanRepository badDraf = new JdbcDrafPesanRepository(failingDs);
        DrafPesanWA d = new DrafPesanWA(1, 1, "t", "i", "AI");
        assertThrows(IllegalStateException.class, () -> badDraf.save(d));
        d.setId(1);
        assertThrows(IllegalStateException.class, () -> badDraf.save(d));
        assertThrows(IllegalStateException.class, () -> badDraf.findById(1));
        assertThrows(IllegalStateException.class, badDraf::findAll);
        assertThrows(IllegalStateException.class, () -> badDraf.deleteById(1));

        // Empty generated keys branch
        DataSource noKeysDs = noKeysDataSource();
        User u2 = new User();
        u2.setUsername("u2");
        u2.setPasswordHash("p");
        u2.setFullName("n");
        assertNull(new JdbcUserRepository(noKeysDs).save(u2).getId());

        PengajuanIzin p2 = new PengajuanIzin();
        p2.setUserId(1);
        p2.setJenisIzin(JenisIzin.KELUAR);
        p2.setKeperluan("k");
        assertNull(new JdbcPengajuanIzinRepository(noKeysDs).save(p2).getId());

        DrafPesanWA d2 = new DrafPesanWA(1, 1, "t", "i", "AI");
        assertNull(new JdbcDrafPesanRepository(noKeysDs).save(d2).getId());
    }

    private static DataSource failingDataSource() {
        return (DataSource) Proxy.newProxyInstance(
                DataSource.class.getClassLoader(),
                new Class<?>[]{DataSource.class},
                (proxy, method, args) -> {
                    if ("getConnection".equals(method.getName())) {
                        throw new SQLException("Simulated SQL error");
                    }
                    return null;
                });
    }

    private static DataSource noKeysDataSource() {
        ResultSet emptyRs = (ResultSet) Proxy.newProxyInstance(
                ResultSet.class.getClassLoader(),
                new Class<?>[]{ResultSet.class},
                (p, m, a) -> "next".equals(m.getName()) ? Boolean.FALSE : null);
        PreparedStatement ps = (PreparedStatement) Proxy.newProxyInstance(
                PreparedStatement.class.getClassLoader(),
                new Class<?>[]{PreparedStatement.class},
                (p, m, a) -> switch (m.getName()) {
                    case "executeUpdate" -> 1;
                    case "getGeneratedKeys" -> emptyRs;
                    default -> null;
                });
        Connection conn = (Connection) Proxy.newProxyInstance(
                Connection.class.getClassLoader(),
                new Class<?>[]{Connection.class},
                (p, m, a) -> "prepareStatement".equals(m.getName()) ? ps : null);
        return (DataSource) Proxy.newProxyInstance(
                DataSource.class.getClassLoader(),
                new Class<?>[]{DataSource.class},
                (p, m, a) -> "getConnection".equals(m.getName()) ? conn : null);
    }
}
