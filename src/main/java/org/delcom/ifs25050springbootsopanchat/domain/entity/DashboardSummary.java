package org.delcom.ifs25050springbootsopanchat.domain.entity;

public record DashboardSummary(
        long totalPengajuan,
        long totalDrafWA,
        long totalIzinDiajukan,
        long totalDenganBukti
) {}
