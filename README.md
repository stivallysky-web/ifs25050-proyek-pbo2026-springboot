# SopanChat IT Del (`ifs25050-proyek-pbo2026-springboot-sopanchat`)

Aplikasi web **Clean Architecture** untuk manajemen pengajuan perizinan CIS IT Del (Izin Sakit & Klinik Del, Izin Keluar, Izin Bermalam, Izin Kolaboratif, Izin Ruangan) serta generator draf pesan WhatsApp formal berbasis AI.

## Stack Teknologi (Sesuai Ketentuan Proyek Akhir PBO 2026)

| Komponen | Spesifikasi |
|---|---|
| Bahasa | Java 25 |
| Framework | Spring Boot 4.1.2 + Vaadin 25.3.4 |
| Database | PostgreSQL via JDBC (`PreparedStatement`, tanpa ORM); H2 (`MODE=PostgreSQL`) untuk test |
| Keamanan Password | BCrypt salted (`spring-security-crypto`) |
| Integrasi AI | OpenAI-compatible API (`OPENAI_ENDPOINT` / `OPENAI_KEY` / `OPENAI_MODEL`), async `CompletableFuture` + `ProgressBar` + preview sebelum simpan |
| Coverage & Kualitas | JaCoCo 0.8.14 (100% pada `domain`, `usecase`, `adapter`, `config`), SonarQube Quality Gate, Trivy |
| CI/CD & Deploy | Jenkins (8 Stage) + Delcom (`java-springboot`) |

## Arsitektur Clean Architecture

```
org.delcom.ifs25050springbootsopanchat
├── App.java, DotEnv.java, config/AppConfig.java
├── domain/        (murni Java — tanpa import Spring/Vaadin/JDBC/HTTP)
│   ├── entity/    (User, PengajuanIzin, DrafPesanWA, FormatableMessage, Role, TipeMahasiswa, JenisIzin, StatusIzin, GeneratedDraft, DashboardSummary)
│   ├── exception/ (DomainException, EntityNotFoundException, ValidationException)
│   └── repository/ (IRepository<T, ID>, IUserRepository, IPengajuanIzinRepository, IDrafPesanRepository, ISopanChatAiService, IFileStorage)
├── usecase/       (PasswordHasher, AuthUseCase, PengajuanIzinUseCase, DrafPesanUseCase)
├── adapter/       (ai/, presenter/, repository/ JDBC & InMemory, storage/ LocalFileStorage)
└── framework/     (auth/ AuthSession + UploadResourceConfig + SeoAndCacheFilter, view/ Vaadin views)
```

## Cara Menjalankan Lokal

1. Buat database PostgreSQL:
   ```sql
   CREATE DATABASE proyek_pbo2026_sopanchat;
   ```
2. Salin `.env.example` menjadi `.env` dan isi kredensial PostgreSQL serta `OPENAI_*` (bisa memakai OpenAI, Groq, atau Gemini OpenAI-compatible endpoint `https://generativelanguage.googleapis.com/v1beta/openai/chat/completions`).
3. Jalankan aplikasi:
   ```bash
   ./mvnw spring-boot:run
   ```
4. Verifikasi test + JaCoCo 100%:
   ```bash
   ./mvnw clean verify
   ```

## Catatan Deploy Delcom & Jenkins (8 Stage)

- Gunakan branch **`main`** (`git init -b main`).
- Jangan commit `.env`. Isi variabel `DB_*`, `ROOT_*`, `OPENAI_*`, dan `APP_PORT` pada tab `.env` di portal Website Delcom.
- Pastikan `mvnw` dan `mvnw.cmd` tersedia di root proyek (jika belum ada di lingkungan lokal, jalankan `mvn wrapper:wrapper` sekali sebelum push).
- Jenkins membangun artefak dengan `./mvnw -B clean verify -Pproduction` (termasuk fase `package` dan Vaadin `build-frontend`). Profile Spring `production` aktif secara default dan mengaktifkan `vaadin.productionMode`; profile Maven `production` juga mengecualikan `vaadin-dev` dari artefak.
- Profile produksi mengaktifkan kompresi respons mulai 1 KB dan forwarded headers untuk reverse proxy. Hanya `/aura/fonts/**` dan `/VAADIN/build/**` yang diberi cache immutable satu tahun; halaman dan endpoint dinamis tidak diberi aturan cache panjang.
