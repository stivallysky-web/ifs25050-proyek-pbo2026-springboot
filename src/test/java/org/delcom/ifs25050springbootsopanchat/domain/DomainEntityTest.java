package org.delcom.ifs25050springbootsopanchat.domain;

import org.delcom.ifs25050springbootsopanchat.domain.entity.*;
import org.delcom.ifs25050springbootsopanchat.domain.exception.DomainException;
import org.delcom.ifs25050springbootsopanchat.domain.exception.EntityNotFoundException;
import org.delcom.ifs25050springbootsopanchat.domain.exception.ValidationException;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class DomainEntityTest {

    @Test
    void testEnumsAndExceptions() {
        assertEquals("MABA (Tingkat 1 - Asrama Dalam)", TipeMahasiswa.MABA.getLabel());
        assertEquals("Mahasiswa Reguler (Tingkat 2 - 4)", TipeMahasiswa.REGULER.getLabel());
        assertEquals("Izin Keluar (IK)", JenisIzin.KELUAR.getLabel());
        assertEquals(Role.ADMIN, Role.valueOf("ADMIN"));
        assertEquals(StatusIzin.DRAFT, StatusIzin.valueOf("DRAFT"));

        DomainException de = new DomainException("err", new RuntimeException("cause"));
        assertEquals("err", de.getMessage());
        assertNotNull(de.getCause());
        assertEquals("not found", new EntityNotFoundException("not found").getMessage());
        assertEquals("invalid", new ValidationException("invalid").getMessage());
    }

    @Test
    void testUserAllBranches() {
        User maba = new User();
        maba.setId(1);
        maba.setUsername("11S25050");
        maba.setFullName("Stivent Allysky");
        maba.setTipeMahasiswa(TipeMahasiswa.MABA);
        assertEquals("Abang/Kakak Asuh (Abang/Kakak Asuh)", maba.getKontakAsramaUtama());
        assertTrue(maba.getIdentitasLengkap().contains("- / Kelas - - Asrama - Kamar -"));

        maba.setNamaKontakAsrama("  ");
        maba.setProdi("  ");
        maba.setKelas("  ");
        maba.setNamaAsrama("  ");
        maba.setNomorKamar("  ");
        assertEquals("Abang/Kakak Asuh (Abang/Kakak Asuh)", maba.getKontakAsramaUtama());
        assertTrue(maba.getIdentitasLengkap().contains("- / Kelas - - Asrama - Kamar -"));

        maba.setNamaKontakAsrama("Bang Samuel");
        maba.setProdi("S-1 Informatika");
        maba.setKelas("12S");
        maba.setNamaAsrama("Pniel");
        maba.setNomorKamar("204");
        maba.setNamaDosenWali("Ibu Eka");
        maba.setPhotoPath("/uploads/a.png");
        assertEquals("Abang/Kakak Asuh (Bang Samuel)", maba.getKontakAsramaUtama());
        assertTrue(maba.getIdentitasLengkap().contains("Asrama Pniel Kamar 204"));
        assertEquals("/uploads/a.png", maba.getPhotoPath());

        User reg = new User();
        reg.setTipeMahasiswa(TipeMahasiswa.REGULER);
        assertEquals("Pembina Asrama (Bapak/Ibu Pembina Asrama)", reg.getKontakAsramaUtama());
        reg.setNamaKontakAsrama("  ");
        assertEquals("Pembina Asrama (Bapak/Ibu Pembina Asrama)", reg.getKontakAsramaUtama());
        reg.setNamaKontakAsrama("Pak Roy");
        assertEquals("Pembina Asrama (Pak Roy)", reg.getKontakAsramaUtama());
    }

    @Test
    void testPengajuanIzinAllBranches() {
        User mhsNoWali = new User();
        mhsNoWali.setUsername("11S25050");
        mhsNoWali.setFullName("Stivent");
        mhsNoWali.setTipeMahasiswa(TipeMahasiswa.REGULER);
        mhsNoWali.setNamaKontakAsrama("Pak Roy");
        mhsNoWali.setNamaDosenWali(null);

        PengajuanIzin ikEmpty = new PengajuanIzin();
        ikEmpty.setJenisIzin(JenisIzin.KELUAR);
        ikEmpty.setKeperluan("Beli buku");
        ikEmpty.setDetailSpesifik("  ");
        ikEmpty.setMataKuliahTerdampak("  ");
        assertEquals(1, ikEmpty.tentukanDaftarPenerima(mhsNoWali).size());
        assertTrue(ikEmpty.bangunKonteksSpesifik(mhsNoWali).contains("Tidak ada mata kuliah terdampak"));

        mhsNoWali.setNamaDosenWali("  ");
        assertEquals(1, ikEmpty.tentukanDaftarPenerima(mhsNoWali).size());

        User mhs = new User();
        mhs.setUsername("11S25050");
        mhs.setFullName("Stivent");
        mhs.setTipeMahasiswa(TipeMahasiswa.REGULER);
        mhs.setNamaKontakAsrama("Pak Roy");
        mhs.setNamaDosenWali("Ibu Eka");

        PengajuanIzin ik = new PengajuanIzin();
        ik.setJenisIzin(JenisIzin.KELUAR);
        ik.setKeperluan("Beli buku");
        ik.setDetailSpesifik("Balige");
        ik.setMataKuliahTerdampak("PBO");
        ik.setTanggalMulai(LocalDateTime.of(2026, 12, 8, 9, 0));
        ik.setTanggalSelesai(LocalDateTime.of(2026, 12, 8, 12, 0));
        assertEquals(3, ik.tentukanDaftarPenerima(mhs).size());
        assertTrue(ik.bangunKonteksSpesifik(mhs).contains("Izin Keluar (IK)"));

        PengajuanIzin sakitTanpaSurat = new PengajuanIzin();
        sakitTanpaSurat.setJenisIzin(JenisIzin.SAKIT);
        sakitTanpaSurat.setKeperluan("Pusing");
        sakitTanpaSurat.setAdaSuratKlinik(false);
        sakitTanpaSurat.setMataKuliahTerdampak("Basis Data");
        assertEquals(2, sakitTanpaSurat.tentukanDaftarPenerima(mhs).size());

        PengajuanIzin sakitKlinik = new PengajuanIzin();
        sakitKlinik.setJenisIzin(JenisIzin.SAKIT);
        sakitKlinik.setKeperluan("Demam");
        sakitKlinik.setAdaSuratKlinik(true);
        assertEquals(List.of("Pembina Asrama"), sakitKlinik.tentukanDaftarPenerima(mhs));
        assertTrue(sakitKlinik.bangunKonteksSpesifik(mhs).contains("Ada lampiran"));

        PengajuanIzin ruangan = new PengajuanIzin();
        ruangan.setJenisIzin(JenisIzin.RUANGAN);
        ruangan.setKeperluan("Rapat HIMASTI");
        assertEquals(List.of("BAAK Institut Teknologi Del"), ruangan.tentukanDaftarPenerima(mhs));

        PengajuanIzin kolab = new PengajuanIzin();
        kolab.setJenisIzin(JenisIzin.KOLABORATIF);
        kolab.setKeperluan("Belajar kelompok");
        assertEquals(List.of("BAAK Institut Teknologi Del"), kolab.tentukanDaftarPenerima(mhs));

        PengajuanIzin ib = new PengajuanIzin();
        ib.setJenisIzin(JenisIzin.BERMALAM);
        ib.setKeperluan("Pulang");
        assertEquals(2, ib.tentukanDaftarPenerima(mhs).size());
    }

    @Test
    void testDrafPesanWAAndRecords() {
        DrafPesanWA draf = new DrafPesanWA(1, 2, "Pembina Asrama", "  Halo Pak  ", "AI");
        draf.setId(10);
        assertEquals("Halo Pak", draf.formatSiapSalin());
        assertEquals("WhatsApp ke: Pembina Asrama", draf.getRingkasanTujuan());
        draf.setIsiPesan(null);
        assertEquals("", draf.formatSiapSalin());

        GeneratedDraft gd = new GeneratedDraft("BAAK", "Subjek", "Isi", "Sopan");
        assertEquals("BAAK", gd.tujuanPenerima());
        DashboardSummary summary = new DashboardSummary(5, 3, 2, 1);
        assertEquals(5, summary.totalPengajuan());
    }
}
