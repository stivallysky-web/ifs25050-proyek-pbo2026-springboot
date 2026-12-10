package org.delcom.ifs25050springbootsopanchat.adapter.ai;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.delcom.ifs25050springbootsopanchat.domain.entity.GeneratedDraft;
import org.delcom.ifs25050springbootsopanchat.domain.exception.DomainException;
import org.delcom.ifs25050springbootsopanchat.domain.repository.ISopanChatAiService;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class OpenAiSopanChatAiService implements ISopanChatAiService {
    private static final String KEY_CONTENT = "content";
    private static final String SYSTEM_PROMPT =
            "Anda asisten penyusun draf pesan WhatsApp perizinan formal mahasiswa Institut Teknologi Del (CIS IT Del). "
            + "Kembalikan HANYA JSON array tanpa teks tambahan atau markdown fence: "
            + "[{\"tujuanPenerima\":string,\"subjek\":string,\"isiPesan\":string,\"catatanEtika\":string}]";

    private final String endpoint;
    private final String apiKey;
    private final String model;
    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;

    public OpenAiSopanChatAiService(String endpoint, String apiKey, String model, HttpClient httpClient) {
        this.endpoint = endpoint;
        this.apiKey = apiKey;
        this.model = model;
        this.httpClient = httpClient;
        this.objectMapper = new ObjectMapper();
    }

    @Override
    public List<GeneratedDraft> generateDrafts(String userPrompt, String contextInfo, List<String> recipients) {
        if (endpoint == null || endpoint.isBlank() || apiKey == null || apiKey.isBlank()) {
            throw new DomainException("Konfigurasi OPENAI_ENDPOINT atau OPENAI_KEY belum diisi.");
        }
        try {
            String requestBody = buildRequestBody(userPrompt, contextInfo, recipients);
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(endpoint))
                    .timeout(Duration.ofSeconds(30))
                    .header("Content-Type", "application/json")
                    .header("Authorization", "Bearer " + apiKey)
                    .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                throw new DomainException("Layanan AI mengembalikan status HTTP " + response.statusCode());
            }
            return parseResponse(response.body());
        } catch (DomainException e) {
            throw e;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new DomainException("Permintaan ke layanan AI terhenti.", e);
        } catch (IOException e) {
            throw new DomainException("Gagal menghubungi layanan AI: " + e.getMessage(), e);
        }
    }

    private String buildRequestBody(String userPrompt, String contextInfo, List<String> recipients) throws IOException {
        String userContent = "Daftar penerima wajib: " + String.join(", ", recipients)
                + "\nKonteks pengajuan:\n" + contextInfo
                + "\nInstruksi tambahan: " + userPrompt;

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("model", model);
        payload.put("temperature", 0.2);
        payload.put("messages", List.of(
                Map.of("role", "system", KEY_CONTENT, SYSTEM_PROMPT),
                Map.of("role", "user", KEY_CONTENT, userContent)
        ));
        return objectMapper.writeValueAsString(payload);
    }

    private List<GeneratedDraft> parseResponse(String responseBody) throws IOException {
        JsonNode root = objectMapper.readTree(responseBody);
        String content = root.path("choices").path(0).path("message").path(KEY_CONTENT).asText("");
        String cleaned = stripMarkdownFence(content);
        JsonNode array = objectMapper.readTree(cleaned);
        if (!array.isArray()) {
            throw new DomainException("Respons AI bukan JSON array yang valid.");
        }

        List<GeneratedDraft> drafts = new ArrayList<>();
        for (JsonNode item : array) {
            String tujuan = item.path("tujuanPenerima").asText("").trim();
            String subjek = item.path("subjek").asText("Permohonan Izin IT Del").trim();
            String isi = item.path("isiPesan").asText("").trim();
            String catatan = item.path("catatanEtika").asText("Bahasa baku dan sopan.").trim();
            if (!tujuan.isEmpty() && !isi.isEmpty()) {
                drafts.add(new GeneratedDraft(tujuan, subjek, isi, catatan));
            }
        }
        if (drafts.isEmpty()) {
            throw new DomainException("Respons AI tidak menghasilkan draf pesan yang valid.");
        }
        return drafts;
    }

    public static String stripMarkdownFence(String raw) {
        String trimmed = raw.trim();
        if (trimmed.startsWith("```")) {
            int firstNewline = trimmed.indexOf('\n');
            if (firstNewline >= 0) {
                trimmed = trimmed.substring(firstNewline + 1);
            }
            if (trimmed.endsWith("```")) {
                trimmed = trimmed.substring(0, trimmed.length() - 3);
            }
        }
        return trimmed.trim();
    }
}