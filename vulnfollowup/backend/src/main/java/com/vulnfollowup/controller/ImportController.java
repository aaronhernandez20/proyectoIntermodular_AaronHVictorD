package com.vulnfollowup.controller;

import com.vulnfollowup.importer.ImportJob;
import com.vulnfollowup.importer.ImportJobService;
import com.vulnfollowup.security.CurrentUser;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.URI;
import java.util.List;

// Importación masiva de vulnerabilidades desde un fichero JSON (CU1 a demanda).
// Solo ADMIN y ANALYST: un VIEWER no puede cargar datos (403).
@RestController
@RequestMapping("/api/imports")
@PreAuthorize("hasAnyRole('ADMIN','ANALYST')")
public class ImportController {

    private final ImportJobService jobService;

    public ImportController(ImportJobService jobService) {
        this.jobService = jobService;
    }

    // multipart/form-data con el campo "file". Responde 202 Accepted: el trabajo se ha
    // aceptado pero aún no ha terminado; la cabecera Location dice dónde consultarlo.
    @PostMapping("/vulnerabilities")
    public ResponseEntity<ImportJob.Snapshot> importVulnerabilities(@RequestParam("file") MultipartFile file)
            throws IOException {
        if (file.isEmpty()) {
            throw new IllegalArgumentException("El fichero está vacío");
        }
        ImportJob.Snapshot job = jobService.submit(file.getBytes(), file.getOriginalFilename(), CurrentUser.username());
        return ResponseEntity.accepted().location(URI.create("/api/imports/" + job.jobId())).body(job);
    }

    // Estado del trabajo: PENDING, RUNNING, DONE (con nº importados) o FAILED (con los errores)
    @GetMapping("/{jobId}")
    public ImportJob.Snapshot get(@PathVariable String jobId) {
        return jobService.get(jobId);
    }

    @GetMapping
    public List<ImportJob.Snapshot> list() {
        return jobService.list();
    }

    // Contadores atómicos del servicio (útil en la defensa para explicar el recurso compartido)
    @GetMapping("/stats")
    public ImportJobService.Stats stats() {
        return jobService.stats();
    }
}
