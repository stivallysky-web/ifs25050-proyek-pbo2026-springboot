package org.delcom.ifs25050springbootsopanchat.domain.entity;

import java.time.LocalDateTime;

public class DrafPesanWA implements FormatableMessage {
    private Integer id;
    private Integer pengajuanIzinId;
    private Integer userId;
    private String tujuanPenerima;
    private String isiPesan;
    private String sumberGenerator;
    private LocalDateTime createdAt;

    public DrafPesanWA() {
        this.createdAt = LocalDateTime.now();
    }

    public DrafPesanWA(Integer pengajuanIzinId, Integer userId, String tujuanPenerima, String isiPesan, String sumberGenerator) {
        this.pengajuanIzinId = pengajuanIzinId;
        this.userId = userId;
        this.tujuanPenerima = tujuanPenerima;
        this.isiPesan = isiPesan;
        this.sumberGenerator = sumberGenerator;
        this.createdAt = LocalDateTime.now();
    }

    @Override
    public String formatSiapSalin() {
        return isiPesan == null ? "" : isiPesan.trim();
    }

    @Override
    public String getRingkasanTujuan() {
        return "WhatsApp ke: " + tujuanPenerima;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public Integer getPengajuanIzinId() { return pengajuanIzinId; }
    public void setPengajuanIzinId(Integer pengajuanIzinId) { this.pengajuanIzinId = pengajuanIzinId; }
    public Integer getUserId() { return userId; }
    public void setUserId(Integer userId) { this.userId = userId; }
    public String getTujuanPenerima() { return tujuanPenerima; }
    public void setTujuanPenerima(String tujuanPenerima) { this.tujuanPenerima = tujuanPenerima; }
    public String getIsiPesan() { return isiPesan; }
    public void setIsiPesan(String isiPesan) { this.isiPesan = isiPesan; }
    public String getSumberGenerator() { return sumberGenerator; }
    public void setSumberGenerator(String sumberGenerator) { this.sumberGenerator = sumberGenerator; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
