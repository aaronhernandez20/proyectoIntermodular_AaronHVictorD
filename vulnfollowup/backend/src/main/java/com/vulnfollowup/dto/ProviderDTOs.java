package com.vulnfollowup.dto;

import com.vulnfollowup.dto.VulnerabilityDTOs.AssetRef;
import com.vulnfollowup.entity.IctProvider.Criticality;
import com.vulnfollowup.repository.jdbc.PendingVulnerabilityDao.PendingVulnerabilityRow;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

// DTOs de proveedores TIC (SGE / DORA)
public final class ProviderDTOs {

    private ProviderDTOs() {
    }

    // POST /api/providers y PUT /api/providers/{id} (solo ADMIN). En PUT, version es obligatoria.
    public record ProviderRequest(
            @NotBlank @Size(max = 120) String name,
            @NotBlank @Size(max = 200) String serviceProvided,
            @NotNull Criticality criticality,
            @Size(max = 60) String contractRef,
            LocalDate contractEnd,
            LocalDate nextReviewDate,
            @Size(max = 100) String contactName,
            @Email @Size(max = 120) String contactEmail,
            Boolean active,
            List<Long> assetIds,           // activos que presta (sustituye a los anteriores)
            Long version) {
    }

    public record ProviderResponse(
            Long id, String name, String serviceProvided, Criticality criticality,
            String contractRef, LocalDate contractEnd, LocalDate nextReviewDate,
            String contactName, String contactEmail, boolean active,
            boolean atRisk, List<String> riskReasons, List<AssetRef> assets, Long version) {
    }

    // GET /api/providers/{id}/report: informe para el cliente financiero
    public record ProviderReport(
            String provider, Criticality criticality, LocalDate nextReviewDate,
            boolean atRisk, List<String> riskReasons, int pendingCount,
            List<PendingVulnerabilityRow> pending, Instant generatedAt) {
    }
}
