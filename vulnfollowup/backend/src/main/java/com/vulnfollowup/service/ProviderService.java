package com.vulnfollowup.service;

import com.vulnfollowup.dto.ProviderDTOs.ProviderReport;
import com.vulnfollowup.dto.ProviderDTOs.ProviderRequest;
import com.vulnfollowup.dto.ProviderDTOs.ProviderResponse;
import com.vulnfollowup.dto.VulnerabilityDTOs.AssetRef;
import com.vulnfollowup.entity.Asset;
import com.vulnfollowup.entity.IctProvider;
import com.vulnfollowup.repository.AssetRepository;
import com.vulnfollowup.repository.IctProviderRepository;
import com.vulnfollowup.repository.jdbc.PendingVulnerabilityDao;
import com.vulnfollowup.repository.jdbc.PendingVulnerabilityDao.PendingVulnerabilityRow;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Set;

// Registro de proveedores TIC (SGE / DORA). Combina las dos tecnologías de acceso a datos:
//  - JPA (IctProviderRepository, AssetRepository) para el alta/edición y la relación con activos
//  - JDBC (PendingVulnerabilityDao) para el informe de vulnerabilidades pendientes
@Service
@Transactional(readOnly = true)
public class ProviderService {

    private static final Logger log = LoggerFactory.getLogger(ProviderService.class);
    private static final String ENTITY = "PROVIDER";

    private final IctProviderRepository providerRepository;
    private final AssetRepository assetRepository;
    private final PendingVulnerabilityDao pendingDao;
    private final AuditService auditService;

    public ProviderService(IctProviderRepository providerRepository, AssetRepository assetRepository,
                           PendingVulnerabilityDao pendingDao, AuditService auditService) {
        this.providerRepository = providerRepository;
        this.assetRepository = assetRepository;
        this.pendingDao = pendingDao;
        this.auditService = auditService;
    }

    public List<ProviderResponse> list() {
        return providerRepository.findAllByOrderByNameAsc().stream().map(this::toResponse).toList();
    }

    public ProviderResponse findById(Long id) {
        return toResponse(get(id));
    }

    // Informe por proveedor: pendientes de sus activos (más graves primero) + regla "en riesgo"
    public ProviderReport report(Long id) {
        IctProvider p = get(id);
        List<PendingVulnerabilityRow> pending = pendingDao.findPending(p.getId());
        List<String> reasons = ProviderRiskEvaluator.reasons(p.getCriticality(), p.getNextReviewDate(), pending, LocalDate.now());
        return new ProviderReport(p.getName(), p.getCriticality(), p.getNextReviewDate(), !reasons.isEmpty(),
                reasons, pending.size(), pending, Instant.now());
    }

    @Transactional
    public ProviderResponse create(ProviderRequest req, String username) {
        if (providerRepository.existsByNameIgnoreCase(req.name().trim())) {
            throw new IllegalStateException("Ya existe un proveedor con nombre '" + req.name() + "'");
        }
        IctProvider p = new IctProvider(req.name().trim(), req.serviceProvided().trim(), req.criticality());
        apply(p, req);
        IctProvider saved = providerRepository.save(p);
        linkAssets(saved, req.assetIds());
        auditService.record(ENTITY, saved.getId(), "CREATE", username, saved.getName() + " " + saved.getCriticality());
        log.info("Usuario '{}' da de alta el proveedor TIC '{}' ({})", username, saved.getName(), saved.getCriticality());
        return toResponse(saved);
    }

    @Transactional
    public ProviderResponse update(Long id, ProviderRequest req, String username) {
        IctProvider p = get(id);
        if (req.version() == null) {
            throw new IllegalArgumentException("Para editar hay que enviar la 'version' leída en el GET");
        }
        if (!p.getVersion().equals(req.version())) {
            throw new ObjectOptimisticLockingFailureException(IctProvider.class, id);
        }
        if (providerRepository.existsByNameIgnoreCaseAndIdNot(req.name().trim(), id)) {
            throw new IllegalStateException("Ya existe otro proveedor con nombre '" + req.name() + "'");
        }
        apply(p, req);
        IctProvider saved = providerRepository.saveAndFlush(p);
        linkAssets(saved, req.assetIds());
        auditService.record(ENTITY, id, "UPDATE", username, saved.getName());
        log.info("Usuario '{}' edita el proveedor TIC '{}'", username, saved.getName());
        return toResponse(saved);
    }

    // ---------------- Ayudas ----------------

    private void apply(IctProvider p, ProviderRequest r) {
        p.update(r.name().trim(), r.serviceProvided().trim(), r.criticality(), r.contractRef(), r.contractEnd(),
                r.nextReviewDate(), r.contactName(), r.contactEmail(), r.active() == null || r.active());
    }

    // Vincula los activos indicados al proveedor (y desvincula los que ya no están en la lista).
    // null = no tocar los activos; lista vacía = dejarlo sin activos.
    private void linkAssets(IctProvider provider, List<Long> assetIds) {
        if (assetIds == null) return;
        Set<Long> wanted = new LinkedHashSet<>(assetIds);
        List<Asset> found = assetRepository.findAllById(wanted);
        if (found.size() != wanted.size()) {
            Set<Long> missing = new HashSet<>(wanted);
            found.forEach(a -> missing.remove(a.getId()));
            throw new IllegalArgumentException("No existen los activos con id " + missing);
        }
        for (Asset a : assetRepository.findByProviderIdOrderByNameAsc(provider.getId())) {
            if (!wanted.contains(a.getId())) a.setProvider(null);
        }
        found.forEach(a -> a.setProvider(provider));
        assetRepository.flush();
    }

    private IctProvider get(Long id) {
        return providerRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("No existe el proveedor TIC con id " + id));
    }

    private ProviderResponse toResponse(IctProvider p) {
        List<String> reasons = ProviderRiskEvaluator.reasons(p.getCriticality(), p.getNextReviewDate(),
                pendingDao.findPending(p.getId()), LocalDate.now());
        List<AssetRef> assets = assetRepository.findByProviderIdOrderByNameAsc(p.getId()).stream()
                .map(a -> new AssetRef(a.getId(), a.getName())).toList();
        return new ProviderResponse(p.getId(), p.getName(), p.getServiceProvided(), p.getCriticality(),
                p.getContractRef(), p.getContractEnd(), p.getNextReviewDate(), p.getContactName(),
                p.getContactEmail(), p.isActive(), !reasons.isEmpty(), reasons, assets, p.getVersion());
    }
}
