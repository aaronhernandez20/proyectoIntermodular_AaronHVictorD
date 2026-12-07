package com.vulnfollowup.controller;

import com.vulnfollowup.dto.ProviderDTOs.ProviderReport;
import com.vulnfollowup.dto.ProviderDTOs.ProviderRequest;
import com.vulnfollowup.dto.ProviderDTOs.ProviderResponse;
import com.vulnfollowup.repository.jdbc.PendingVulnerabilityDao;
import com.vulnfollowup.repository.jdbc.PendingVulnerabilityDao.PendingVulnerabilityRow;
import com.vulnfollowup.security.CurrentUser;
import com.vulnfollowup.service.ProviderService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

// Proveedores TIC (SGE / DORA). Permisos (enunciado 11.5): ADMIN gestiona; ANALYST y VIEWER consultan.
// Un ANALYST que intente crear o editar recibe 403, aunque la regla general de SecurityConfig
// le deje escribir en el resto de /api/**: @PreAuthorize es más concreto y gana.
@RestController
public class ProviderController {

    private final ProviderService providerService;
    private final PendingVulnerabilityDao pendingDao;

    public ProviderController(ProviderService providerService, PendingVulnerabilityDao pendingDao) {
        this.providerService = providerService;
        this.pendingDao = pendingDao;
    }

    @GetMapping("/api/providers")
    public List<ProviderResponse> list() {
        return providerService.list();
    }

    @GetMapping("/api/providers/{id}")
    public ProviderResponse get(@PathVariable Long id) {
        return providerService.findById(id);
    }

    @PostMapping("/api/providers")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    public ProviderResponse create(@Valid @RequestBody ProviderRequest request) {
        return providerService.create(request, CurrentUser.username());
    }

    @PutMapping("/api/providers/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ProviderResponse update(@PathVariable Long id, @Valid @RequestBody ProviderRequest request) {
        return providerService.update(id, request, CurrentUser.username());
    }

    // Informe de vulnerabilidades pendientes del proveedor (consulta JDBC) + "en riesgo"
    @GetMapping("/api/providers/{id}/report")
    public ProviderReport report(@PathVariable Long id) {
        return providerService.report(id);
    }

    // Informe general de pendientes de toda la empresa (misma consulta JDBC, sin filtro)
    @GetMapping("/api/reports/pending")
    public List<PendingVulnerabilityRow> pendingReport() {
        return pendingDao.findPending(null);
    }
}
