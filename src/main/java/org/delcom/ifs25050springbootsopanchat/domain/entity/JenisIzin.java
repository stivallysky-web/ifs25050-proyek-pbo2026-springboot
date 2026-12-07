package org.delcom.ifs25050springbootsopanchat.domain.entity;

public enum JenisIzin {
    SAKIT("Izin Sakit & Klinik Del"),
    KELUAR("Izin Keluar (IK)"),
    BERMALAM("Izin Bermalam (IB)"),
    KOLABORATIF("Izin Kolaboratif"),
    RUANGAN("Izin Peminjaman Ruangan");

    private final String label;

    JenisIzin(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
