package org.delcom.ifs25050springbootsopanchat.adapter.presenter;

import org.delcom.ifs25050springbootsopanchat.domain.entity.PengajuanIzin;
import org.delcom.ifs25050springbootsopanchat.domain.entity.StatusIzin;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.format.DateTimeFormatter;

public final class PengajuanPresenter {
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm");

    private PengajuanPresenter() {}

    public static String formatJadwal(PengajuanIzin izin) {
        if (izin.getTanggalMulai() == null) {
            return "-";
        }
        String mulai = izin.getTanggalMulai().format(FMT);
        if (izin.getTanggalSelesai() == null) {
            return mulai;
        }
        return mulai + " s/d " + izin.getTanggalSelesai().format(FMT);
    }

    public static String statusTheme(StatusIzin status) {
        return switch (status) {
            case DISETUJUI -> "badge success";
            case DIAJUKAN -> "badge";
            case DITOLAK -> "badge error";
            case DRAFT -> "badge contrast";
        };
    }

    public static String buildWhatsAppUrl(String isiPesan) {
        String encoded = URLEncoder.encode(isiPesan == null ? "" : isiPesan.trim(), StandardCharsets.UTF_8);
        return "https://wa.me/?text=" + encoded;
    }
}
