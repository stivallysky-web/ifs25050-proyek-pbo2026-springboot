package org.delcom.ifs25050springbootsopanchat.config;

import org.delcom.ifs25050springbootsopanchat.adapter.ai.InMemorySopanChatAiService;
import org.delcom.ifs25050springbootsopanchat.adapter.ai.OpenAiSopanChatAiService;
import org.delcom.ifs25050springbootsopanchat.adapter.repository.JdbcDrafPesanRepository;
import org.delcom.ifs25050springbootsopanchat.adapter.repository.JdbcPengajuanIzinRepository;
import org.delcom.ifs25050springbootsopanchat.adapter.repository.JdbcUserRepository;
import org.delcom.ifs25050springbootsopanchat.adapter.repository.SchemaInitializer;
import org.delcom.ifs25050springbootsopanchat.adapter.storage.LocalFileStorage;
import org.delcom.ifs25050springbootsopanchat.domain.entity.JenisIzin;
import org.delcom.ifs25050springbootsopanchat.domain.entity.StatusIzin;
import org.delcom.ifs25050springbootsopanchat.domain.entity.TipeMahasiswa;
import org.delcom.ifs25050springbootsopanchat.domain.entity.User;
import org.delcom.ifs25050springbootsopanchat.domain.repository.IDrafPesanRepository;
import org.delcom.ifs25050springbootsopanchat.domain.repository.IFileStorage;
import org.delcom.ifs25050springbootsopanchat.domain.repository.IPengajuanIzinRepository;
import org.delcom.ifs25050springbootsopanchat.domain.repository.ISopanChatAiService;
import org.delcom.ifs25050springbootsopanchat.domain.repository.IUserRepository;
import org.delcom.ifs25050springbootsopanchat.usecase.AuthUseCase;
import org.delcom.ifs25050springbootsopanchat.usecase.DrafPesanUseCase;
import org.delcom.ifs25050springbootsopanchat.usecase.PengajuanIzinUseCase;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.sql.DataSource;
import java.net.http.HttpClient;
import java.nio.file.Path;
import java.time.Duration;
import java.time.LocalDateTime;

@Configuration
public class AppConfig {

    @Bean
    public SchemaInitializer schemaInitializer(DataSource dataSource) {
        SchemaInitializer initializer = new SchemaInitializer(dataSource);
        initializer.initialize();
        return initializer;
    }

    @Bean
    public IUserRepository userRepository(DataSource dataSource, SchemaInitializer schemaInitializer) {
        return new JdbcUserRepository(dataSource);
    }

    @Bean
    public IPengajuanIzinRepository pengajuanIzinRepository(DataSource dataSource, SchemaInitializer schemaInitializer) {
        return new JdbcPengajuanIzinRepository(dataSource);
    }

    @Bean
    public IDrafPesanRepository drafPesanRepository(DataSource dataSource, SchemaInitializer schemaInitializer) {
        return new JdbcDrafPesanRepository(dataSource);
    }

    @Bean
    public IFileStorage fileStorage(@Value("${sopanchat.storage.upload-dir:uploads}") String uploadDir) {
        return new LocalFileStorage(Path.of(uploadDir));
    }

    @Bean
    public ISopanChatAiService sopanChatAiService(
            @Value("${sopanchat.ai.endpoint:}") String endpoint,
            @Value("${sopanchat.ai.api-key:}") String apiKey,
            @Value("${sopanchat.ai.model:gpt-4o-mini}") String model) {
        if (endpoint == null || endpoint.isBlank() || apiKey == null || apiKey.isBlank()) {
            return new InMemorySopanChatAiService();
        }
        HttpClient client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(15)).build();
        return new OpenAiSopanChatAiService(endpoint, apiKey, model, client);
    }

    @Bean
    public AuthUseCase authUseCase(IUserRepository userRepository) {
        return new AuthUseCase(userRepository);
    }

    @Bean
    public PengajuanIzinUseCase pengajuanIzinUseCase(IPengajuanIzinRepository pengajuanRepository,
                                                     IDrafPesanRepository drafRepository) {
        return new PengajuanIzinUseCase(pengajuanRepository, drafRepository);
    }

    @Bean
    public DrafPesanUseCase drafPesanUseCase(IDrafPesanRepository drafRepository,
                                             ISopanChatAiService aiService) {
        return new DrafPesanUseCase(drafRepository, aiService);
    }

    @Bean
    public ApplicationRunner seedDataRunner(
            AuthUseCase authUseCase,
            PengajuanIzinUseCase pengajuanUseCase,
            @Value("${sopanchat.root.username:admin}") String rootUsername,
            @Value("${sopanchat.root.password:AdminSopanChat2026!}") String rootPassword,
            @Value("${sopanchat.root.full-name:Administrator SopanChat IT Del}") String rootFullName) {
        return args -> {
            User admin = authUseCase.seedRootAdmin(rootUsername, rootPassword, rootFullName);
            if (pengajuanUseCase.listByUser(admin.getId(), "", null, true).isEmpty()) {
                LocalDateTime now = LocalDateTime.now();
                pengajuanUseCase.create(admin.getId(), JenisIzin.KELUAR,
                        "Membeli perlengkapan praktikum PBO di Balige",
                        "Toko alat tulis & komputer Balige", "Pemrograman Berorientasi Objek",
                        now.plusHours(2), now.plusHours(5), false, StatusIzin.DIAJUKAN, null);
                pengajuanUseCase.create(admin.getId(), JenisIzin.BERMALAM,
                        "Menghadiri acara keluarga di Medan",
                        "Rumah orang tua, Medan", "",
                        now.plusDays(1), now.plusDays(3), false, StatusIzin.DRAFT, null);
                pengajuanUseCase.create(admin.getId(), JenisIzin.SAKIT,
                        "Demam tinggi sejak pagi, menuju Klinik IT Del",
                        "Kamar Asrama Pniel", "Basis Data",
                        now, now.plusHours(8), true, StatusIzin.DISETUJUI, null);
            }
        };
    }
}
