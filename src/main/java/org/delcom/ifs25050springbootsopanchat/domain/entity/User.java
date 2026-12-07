package org.delcom.ifs25050springbootsopanchat.domain.entity;

import java.time.LocalDateTime;

public class User {
    private Integer id;
    private String username;
    private String passwordHash;
    private String fullName;
    private Role role;
    private TipeMahasiswa tipeMahasiswa;
    private String prodi;
    private String kelas;
    private String namaAsrama;
    private String nomorKamar;
    private String namaKontakAsrama;
    private String namaDosenWali;
    private String photoPath;
    private LocalDateTime createdAt;

    public User() {
        this.role = Role.USER;
        this.tipeMahasiswa = TipeMahasiswa.REGULER;
        this.createdAt = LocalDateTime.now();
    }

    public String getKontakAsramaUtama() {
        if (tipeMahasiswa == TipeMahasiswa.MABA) {
            String nama = isBlank(namaKontakAsrama) ? "Abang/Kakak Asuh" : namaKontakAsrama.trim();
            return "Abang/Kakak Asuh (" + nama + ")";
        }
        String nama = isBlank(namaKontakAsrama) ? "Bapak/Ibu Pembina Asrama" : namaKontakAsrama.trim();
        return "Pembina Asrama (" + nama + ")";
    }

    public String getIdentitasLengkap() {
        String prodiVal = isBlank(prodi) ? "-" : prodi.trim();
        String kelasVal = isBlank(kelas) ? "-" : kelas.trim();
        String asramaVal = isBlank(namaAsrama) ? "-" : namaAsrama.trim();
        String kamarVal = isBlank(nomorKamar) ? "-" : nomorKamar.trim();
        return String.format("%s (%s) - %s / Kelas %s - Asrama %s Kamar %s",
                fullName, username, prodiVal, kelasVal, asramaVal, kamarVal);
    }

    private static boolean isBlank(String s) {
        return s == null || s.isBlank();
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public Role getRole() { return role; }
    public void setRole(Role role) { this.role = role; }
    public TipeMahasiswa getTipeMahasiswa() { return tipeMahasiswa; }
    public void setTipeMahasiswa(TipeMahasiswa tipeMahasiswa) { this.tipeMahasiswa = tipeMahasiswa; }
    public String getProdi() { return prodi; }
    public void setProdi(String prodi) { this.prodi = prodi; }
    public String getKelas() { return kelas; }
    public void setKelas(String kelas) { this.kelas = kelas; }
    public String getNamaAsrama() { return namaAsrama; }
    public void setNamaAsrama(String namaAsrama) { this.namaAsrama = namaAsrama; }
    public String getNomorKamar() { return nomorKamar; }
    public void setNomorKamar(String nomorKamar) { this.nomorKamar = nomorKamar; }
    public String getNamaKontakAsrama() { return namaKontakAsrama; }
    public void setNamaKontakAsrama(String namaKontakAsrama) { this.namaKontakAsrama = namaKontakAsrama; }
    public String getNamaDosenWali() { return namaDosenWali; }
    public void setNamaDosenWali(String namaDosenWali) { this.namaDosenWali = namaDosenWali; }
    public String getPhotoPath() { return photoPath; }
    public void setPhotoPath(String photoPath) { this.photoPath = photoPath; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
