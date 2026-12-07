package com.vulnfollowup.service;

import com.vulnfollowup.entity.IctProvider.Criticality;
import com.vulnfollowup.repository.jdbc.PendingVulnerabilityDao.PendingVulnerabilityRow;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

// Regla "proveedor en riesgo" (SGE / DORA, enunciado 11.5)
class ProviderRiskEvaluatorTest {

    private static final LocalDate HOY = LocalDate.of(2026, 12, 7);
    private static final LocalDate REVISION_FUTURA = LocalDate.of(2027, 3, 15);

    private static PendingVulnerabilityRow vuln(String code, String severity, String score) {
        return new PendingVulnerabilityRow(code, "Prueba", new BigDecimal(score), severity, "OPEN",
                null, false, "analyst", "API de pagos");
    }

    @Test
    void proveedorCriticoConVulnerabilidadCriticaPendienteEstaEnRiesgo() {
        List<String> reasons = ProviderRiskEvaluator.reasons(Criticality.CRITICAL, REVISION_FUTURA,
                List.of(vuln("CVE-2022-22965", "CRITICAL", "9.8"), vuln("VFU-0002", "MEDIUM", "5.3")), HOY);

        assertThat(reasons).hasSize(1);
        assertThat(reasons.get(0)).contains("CVE-2022-22965").contains("9.8").contains("API de pagos");
    }

    @Test
    void proveedorPocoCriticoNoSeMarcaPorUnaVulnerabilidadCritica() {
        assertThat(ProviderRiskEvaluator.reasons(Criticality.LOW, REVISION_FUTURA,
                List.of(vuln("VFU-0001", "CRITICAL", "9.1")), HOY)).isEmpty();
    }

    @Test
    void revisionVencidaMarcaEnRiesgoACualquierProveedor() {
        assertThat(ProviderRiskEvaluator.reasons(Criticality.MEDIUM, LocalDate.of(2026, 11, 15), List.of(), HOY))
                .containsExactly("Revisión del contrato vencida desde el 15/11/2026");
    }

    @Test
    void sinCriticasYConRevisionAlDiaNoHayRiesgo() {
        assertThat(ProviderRiskEvaluator.reasons(Criticality.HIGH, HOY,           // vence hoy: aún no está vencida
                List.of(vuln("CVE-2023-44487", "HIGH", "7.5")), HOY)).isEmpty();
        assertThat(ProviderRiskEvaluator.reasons(Criticality.HIGH, null, List.of(), HOY)).isEmpty();
    }

    @Test
    void sePuedenAcumularLosDosMotivos() {
        assertThat(ProviderRiskEvaluator.reasons(Criticality.HIGH, LocalDate.of(2026, 10, 31),
                List.of(vuln("CVE-2019-0708", "CRITICAL", "9.8")), HOY)).hasSize(2);
    }
}
