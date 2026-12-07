package org.delcom.ifs25050springbootsopanchat.domain.entity;

public enum TipeMahasiswa {
    MABA("MABA (Tingkat 1 - Asrama Dalam)"),
    REGULER("Mahasiswa Reguler (Tingkat 2 - 4)");

    private final String label;

    TipeMahasiswa(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
