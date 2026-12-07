package org.delcom.ifs25050springbootsopanchat.adapter;

import com.sun.net.httpserver.HttpServer;
import org.delcom.ifs25050springbootsopanchat.adapter.ai.OpenAiSopanChatAiService;
import org.delcom.ifs25050springbootsopanchat.adapter.presenter.PengajuanPresenter;
import org.delcom.ifs25050springbootsopanchat.adapter.storage.LocalFileStorage;
import org.delcom.ifs25050springbootsopanchat.domain.entity.GeneratedDraft;
import org.delcom.ifs25050springbootsopanchat.domain.entity.PengajuanIzin;
import org.delcom.ifs25050springbootsopanchat.domain.entity.StatusIzin;
import org.delcom.ifs25050springbootsopanchat.domain.exception.DomainException;
import org.delcom.ifs25050springbootsopanchat.domain.exception.ValidationException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.Mockito;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class AdapterAiAndPresenterTest {

    @SuppressWarnings("unchecked")
    @Test
    void testOpenAiAdapterSuccessAndAllErrorBranches() throws Exception {
        HttpServer server = HttpServer.create(new InetSocketAddress(0), 0);
        int port = server.getAddress().getPort();

        server.createContext("/ok", ex -> {
            String body = "{\"choices\":[{\"message\":{\"content\":\"```json\\n[{\\\"tujuanPenerima\\\":\\\"Pembina Asrama\\\",\\\"subjek\\\":\\\"Izin Keluar\\\",\\\"isiPesan\\\":\\\"Selamat pagi Pak\\\",\\\"catatanEtika\\\":\\\"Sopan\\\"},{\\\"tujuanPenerima\\\":\\\"\\\",\\\"isiPesan\\\":\\\"\\\"},{\\\"tujuanPenerima\\\":\\\"Dosen\\\",\\\"isiPesan\\\":\\\"\\\"}]\\n```\"}}]}";
            byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
            ex.sendResponseHeaders(200, bytes.length);
            try (OutputStream os = ex.getResponseBody()) { os.write(bytes); }
        });
        server.createContext("/err", ex -> {
            byte[] bytes = "server error".getBytes(StandardCharsets.UTF_8);
            ex.sendResponseHeaders(500, bytes.length);
            try (OutputStream os = ex.getResponseBody()) { os.write(bytes); }
        });
        server.createContext("/not-array", ex -> {
            String body = "{\"choices\":[{\"message\":{\"content\":\"{\\\"a\\\":1}\"}}]}";
            byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
            ex.sendResponseHeaders(200, bytes.length);
            try (OutputStream os = ex.getResponseBody()) { os.write(bytes); }
        });
        server.createContext("/empty", ex -> {
            String body = "{\"choices\":[{\"message\":{\"content\":\"[]\"}}]}";
            byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
            ex.sendResponseHeaders(200, bytes.length);
            try (OutputStream os = ex.getResponseBody()) { os.write(bytes); }
        });
        server.start();

        try {
            HttpClient client = HttpClient.newHttpClient();
            OpenAiSopanChatAiService okSvc = new OpenAiSopanChatAiService(
                    "http://localhost:" + port + "/ok", "test-key", "gpt-4o-mini", client);
            List<GeneratedDraft> drafts = okSvc.generateDrafts("Tolong sopan", "Konteks", List.of("Pembina Asrama"));
            assertEquals(1, drafts.size());

            // Fast mock for statusCode < 200
            HttpClient mockClient = Mockito.mock(HttpClient.class);
            HttpResponse<String> mockResp = Mockito.mock(HttpResponse.class);
            Mockito.when(mockResp.statusCode()).thenReturn(199);
            Mockito.when(mockClient.send(Mockito.any(HttpRequest.class), Mockito.any(HttpResponse.BodyHandler.class)))
                    .thenReturn(mockResp);
            assertThrows(DomainException.class, () -> new OpenAiSopanChatAiService(
                    "http://localhost/mock", "test-key", "gpt-4o-mini", mockClient)
                    .generateDrafts("p", "c", List.of("A")));

            assertThrows(DomainException.class, () -> new OpenAiSopanChatAiService(
                    "http://localhost:" + port + "/err", "test-key", "gpt-4o-mini", client)
                    .generateDrafts("p", "c", List.of("A")));
            assertThrows(DomainException.class, () -> new OpenAiSopanChatAiService(
                    "http://localhost:" + port + "/not-array", "test-key", "gpt-4o-mini", client)
                    .generateDrafts("p", "c", List.of("A")));
            assertThrows(DomainException.class, () -> new OpenAiSopanChatAiService(
                    "http://localhost:" + port + "/empty", "test-key", "gpt-4o-mini", client)
                    .generateDrafts("p", "c", List.of("A")));

            // Null/blank config branches
            assertThrows(DomainException.class, () -> new OpenAiSopanChatAiService(null, "k", "m", client)
                    .generateDrafts("p", "c", List.of("A")));
            assertThrows(DomainException.class, () -> new OpenAiSopanChatAiService("", "k", "m", client)
                    .generateDrafts("p", "c", List.of("A")));
            assertThrows(DomainException.class, () -> new OpenAiSopanChatAiService("http://x", null, "m", client)
                    .generateDrafts("p", "c", List.of("A")));
            assertThrows(DomainException.class, () -> new OpenAiSopanChatAiService("http://x", "", "m", client)
                    .generateDrafts("p", "c", List.of("A")));

            // IOException branch (closed port)
            assertThrows(DomainException.class, () -> new OpenAiSopanChatAiService(
                    "http://127.0.0.1:1/unreachable", "k", "m", client)
                    .generateDrafts("p", "c", List.of("A")));

            // InterruptedException branch
            Thread.currentThread().interrupt();
            try {
                assertThrows(DomainException.class, () -> okSvc.generateDrafts("p", "c", List.of("A")));
            } finally {
                Thread.interrupted();
            }

            // stripMarkdownFence branches
            assertEquals("[1]", OpenAiSopanChatAiService.stripMarkdownFence("[1]"));
            assertEquals("", OpenAiSopanChatAiService.stripMarkdownFence("```"));
            assertEquals("[1]", OpenAiSopanChatAiService.stripMarkdownFence("```json\n[1]"));
        } finally {
            server.stop(0);
        }
    }

    @Test
    void testPresenterAndStorageAllBranches(@TempDir Path tempDir) throws Exception {
        PengajuanIzin izin = new PengajuanIzin();
        assertEquals("-", PengajuanPresenter.formatJadwal(izin));
        izin.setTanggalMulai(LocalDateTime.of(2026, 12, 8, 9, 0));
        assertTrue(PengajuanPresenter.formatJadwal(izin).contains("2026"));
        izin.setTanggalSelesai(LocalDateTime.of(2026, 12, 8, 11, 0));
        assertTrue(PengajuanPresenter.formatJadwal(izin).contains("s/d"));

        assertEquals("badge success", PengajuanPresenter.statusTheme(StatusIzin.DISETUJUI));
        assertEquals("badge", PengajuanPresenter.statusTheme(StatusIzin.DIAJUKAN));
        assertEquals("badge error", PengajuanPresenter.statusTheme(StatusIzin.DITOLAK));
        assertEquals("badge contrast", PengajuanPresenter.statusTheme(StatusIzin.DRAFT));
        assertTrue(PengajuanPresenter.buildWhatsAppUrl("Halo").startsWith("https://wa.me/?text="));
        assertEquals("https://wa.me/?text=", PengajuanPresenter.buildWhatsAppUrl(null));

        LocalFileStorage storage = new LocalFileStorage(tempDir);
        String url = storage.store("surat.png", new ByteArrayInputStream("abc".getBytes()), 3);
        assertTrue(url.startsWith("/uploads/"));

        assertThrows(ValidationException.class, () -> storage.store(null, new ByteArrayInputStream(new byte[0]), 1));
        assertThrows(ValidationException.class, () -> storage.store("", new ByteArrayInputStream(new byte[0]), 1));
        assertThrows(ValidationException.class, () -> storage.store("a.png", new ByteArrayInputStream(new byte[0]), 0));
        assertThrows(ValidationException.class, () -> storage.store("a.png", new ByteArrayInputStream(new byte[0]), 9L * 1024 * 1024));
        assertThrows(ValidationException.class, () -> storage.store("a.exe", new ByteArrayInputStream("a".getBytes()), 1));
        assertThrows(ValidationException.class, () -> storage.store("noext", new ByteArrayInputStream("a".getBytes()), 1));

        // IOException branch via broken InputStream
        InputStream broken = new InputStream() {
            @Override public int read() throws IOException { throw new IOException("disk fail"); }
        };
        assertThrows(ValidationException.class, () -> storage.store("a.png", broken, 10));
    }
}