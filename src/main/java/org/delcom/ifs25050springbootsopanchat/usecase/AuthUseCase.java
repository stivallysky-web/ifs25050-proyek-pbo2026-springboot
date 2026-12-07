package org.delcom.ifs25050springbootsopanchat.usecase;

import org.delcom.ifs25050springbootsopanchat.domain.entity.Role;
import org.delcom.ifs25050springbootsopanchat.domain.entity.TipeMahasiswa;
import org.delcom.ifs25050springbootsopanchat.domain.entity.User;
import org.delcom.ifs25050springbootsopanchat.domain.exception.EntityNotFoundException;
import org.delcom.ifs25050springbootsopanchat.domain.exception.ValidationException;
import org.delcom.ifs25050springbootsopanchat.domain.repository.IUserRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public class AuthUseCase {
    private final IUserRepository userRepository;

    public AuthUseCase(IUserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public User register(String username, String fullName, String rawPassword,
                         TipeMahasiswa tipeMahasiswa, String prodi, String kelas,
                         String namaAsrama, String nomorKamar,
                         String namaKontakAsrama, String namaDosenWali) {
        if (isBlank(username)) {
            throw new ValidationException("Username / NIM wajib diisi.");
        }
        if (isBlank(fullName)) {
            throw new ValidationException("Nama lengkap wajib diisi.");
        }
        if (rawPassword == null || rawPassword.length() < 8) {
            throw new ValidationException("Password minimal 8 karakter.");
        }
        String normalized = username.trim();
        if (userRepository.findByUsername(normalized).isPresent()) {
            throw new ValidationException("Username / NIM sudah terdaftar.");
        }

        User user = new User();
        user.setUsername(normalized);
        user.setFullName(fullName.trim());
        user.setPasswordHash(PasswordHasher.hash(rawPassword));
        user.setRole(Role.USER);
        user.setTipeMahasiswa(tipeMahasiswa != null ? tipeMahasiswa : TipeMahasiswa.REGULER);
        user.setProdi(trimOrEmpty(prodi));
        user.setKelas(trimOrEmpty(kelas));
        user.setNamaAsrama(trimOrEmpty(namaAsrama));
        user.setNomorKamar(trimOrEmpty(nomorKamar));
        user.setNamaKontakAsrama(trimOrEmpty(namaKontakAsrama));
        user.setNamaDosenWali(trimOrEmpty(namaDosenWali));
        user.setCreatedAt(LocalDateTime.now());
        return userRepository.save(user);
    }

    public User login(String username, String rawPassword) {
        if (isBlank(username) || isBlank(rawPassword)) {
            throw new ValidationException("Username dan password wajib diisi.");
        }
        User user = userRepository.findByUsername(username.trim())
                .orElseThrow(() -> new ValidationException("Username atau password salah."));
        if (!PasswordHasher.matches(rawPassword, user.getPasswordHash())) {
            throw new ValidationException("Username atau password salah.");
        }
        return user;
    }

    public User updateProfile(Integer userId, String fullName, String newPassword,
                              TipeMahasiswa tipeMahasiswa, String prodi, String kelas,
                              String namaAsrama, String nomorKamar,
                              String namaKontakAsrama, String namaDosenWali,
                              String photoPath) {
        User user = findByIdOrThrow(userId);
        if (isBlank(fullName)) {
            throw new ValidationException("Nama lengkap wajib diisi.");
        }
        user.setFullName(fullName.trim());
        if (!isBlank(newPassword)) {
            if (newPassword.length() < 8) {
                throw new ValidationException("Password baru minimal 8 karakter.");
            }
            user.setPasswordHash(PasswordHasher.hash(newPassword));
        }
        if (tipeMahasiswa != null) {
            user.setTipeMahasiswa(tipeMahasiswa);
        }
        user.setProdi(trimOrEmpty(prodi));
        user.setKelas(trimOrEmpty(kelas));
        user.setNamaAsrama(trimOrEmpty(namaAsrama));
        user.setNomorKamar(trimOrEmpty(nomorKamar));
        user.setNamaKontakAsrama(trimOrEmpty(namaKontakAsrama));
        user.setNamaDosenWali(trimOrEmpty(namaDosenWali));
        if (!isBlank(photoPath)) {
            user.setPhotoPath(photoPath.trim());
        }
        return userRepository.save(user);
    }

    public User seedRootAdmin(String username, String rawPassword, String fullName) {
        Optional<User> existing = userRepository.findByUsername(username);
        if (existing.isPresent()) {
            return existing.get();
        }
        User admin = new User();
        admin.setUsername(username);
        admin.setFullName(fullName);
        admin.setPasswordHash(PasswordHasher.hash(rawPassword));
        admin.setRole(Role.ADMIN);
        admin.setTipeMahasiswa(TipeMahasiswa.REGULER);
        admin.setProdi("S-1 Informatika");
        admin.setKelas("Admin");
        admin.setNamaAsrama("Kantor Keasramaan IT Del");
        admin.setNomorKamar("-");
        admin.setNamaKontakAsrama("Pembina Asrama");
        admin.setNamaDosenWali("-");
        admin.setCreatedAt(LocalDateTime.now());
        return userRepository.save(admin);
    }

    public User findByIdOrThrow(Integer userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("Pengguna tidak ditemukan."));
    }

    public List<User> listAllUsers() {
        return userRepository.findAll();
    }

    private static boolean isBlank(String s) {
        return s == null || s.isBlank();
    }

    private static String trimOrEmpty(String s) {
        return s == null ? "" : s.trim();
    }
}
