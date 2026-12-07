package com.vulnfollowup.service;

import com.vulnfollowup.entity.IctProvider.Criticality;
import com.vulnfollowup.repository.jdbc.PendingVulnerabilityDao.PendingVulnerabilityRow;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

// Regla de negocio de SGE (DORA): ¿está un proveedor TIC "en riesgo"?
// Enunciado, apartado 11.5: "marcar un proveedor crítico que tenga vulnerabilidades críticas
// abiertas o cuya fecha de revisión haya vencido".
//
//  R1. Proveedor de criticidad HIGH o CRITICAL con alguna vulnerabilidad CRITICAL sin resolver
//      en los activos que presta.
//  R2. La fecha de revisión periódica del contrato ya ha pasado (cualquier criticidad).
//
// Java puro y sin estado: recibe los datos y devuelve los motivos (lista vacía = no está en riesgo).
public final class ProviderRiskEvaluator {

    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private ProviderRiskEvaluator() {
    }

    public static List<String> reasons(Criticality criticality, LocalDate nextReviewDate,
                                       List<PendingVulnerabilityRow> pending, LocalDate today) {
        List<String> reasons = new ArrayList<>();
        if (criticality == Criticality.HIGH || criticality == Criticality.CRITICAL) {
            pending.stream()
                    .filter(v -> "CRITICAL".equals(v.severity()))
                    .forEach(v -> reasons.add("Vulnerabilidad crítica " + v.code() + " (CVSS " + v.cvssScore()
                            + ") sigue " + v.status() + " en " + v.assets()));
        }
        if (nextReviewDate != null && nextReviewDate.isBefore(today)) {
            reasons.add("Revisión del contrato vencida desde el " + nextReviewDate.format(FECHA));
        }
        return reasons;
    }
}
