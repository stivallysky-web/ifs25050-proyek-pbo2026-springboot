package org.delcom.ifs25050springbootsopanchat.adapter.ai;

import org.delcom.ifs25050springbootsopanchat.domain.entity.GeneratedDraft;
import org.delcom.ifs25050springbootsopanchat.domain.repository.ISopanChatAiService;

import java.util.ArrayList;
import java.util.List;

public class InMemorySopanChatAiService implements ISopanChatAiService {

    @Override
    public List<GeneratedDraft> generateDrafts(String userPrompt, String contextInfo, List<String> recipients) {
        List<GeneratedDraft> results = new ArrayList<>();
        for (String recipient : recipients) {
            String isi = "Selamat pagi/siang/sore " + recipient + ",\n\n"
                    + "Perkenalkan, saya mahasiswa Institut Teknologi Del. "
                    + "Melalui pesan ini saya memohon izin sesuai rincian berikut:\n"
                    + contextInfo + "\n\n"
                    + "Catatan tambahan: " + userPrompt + "\n\n"
                    + "Atas perhatian dan persetujuannya, saya ucapkan terima kasih.";
            results.add(new GeneratedDraft(
                    recipient,
                    "Permohonan Izin Formal CIS IT Del",
                    isi,
                    "Bahasa baku, salam hormat, identitas lengkap, tanpa singkatan non-formal."
            ));
        }
        return results;
    }
}
