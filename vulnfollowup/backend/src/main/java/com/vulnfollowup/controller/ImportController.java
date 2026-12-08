package com.vulnfollowup.controller;

import com.vulnfollowup.importer.ImportJob;
import com.vulnfollowup.importer.ImportJobService;
import com.vulnfollowup.security.CurrentUser;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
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

    private static final int MAX_BYTES = 2 * 1024 * 1024;   // igual que spring.servlet.multipart.max-file-size

    private final ImportJobService jobService;

    public ImportController(ImportJobService jobService) {
        this.jobService = jobService;
    }

    // multipart/form-data con el campo "file". Responde 202 Accepted: el trabajo se ha
    // aceptado pero aún no ha terminado; la cabecera Location dice dónde consultarlo.
    @PostMapping(value = "/vulnerabilities", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ImportJob.Snapshot> importVulnerabilities(@RequestParam("file") MultipartFile file)
            throws IOException {
        if (file.isEmpty()) {
            throw new IllegalArgumentException("El fichero está vacío");
        }
        return accepted(jobService.submit(file.getBytes(), file.getOriginalFilename(), CurrentUser.username()));
    }

    // Misma importación, pero con el contenido del JSON en el cuerpo (Content-Type: application/json).
    // Lo usan los clientes que no envían ficheros y la colección de Postman, que genera
    // códigos únicos en cada ejecución para que se pueda repetir sin limpiar la BD.
    @PostMapping(value = "/vulnerabilities", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ImportJob.Snapshot> importVulnerabilitiesBody(@RequestBody byte[] content) {
        if (content.length == 0) {
            throw new IllegalArgumentException("El cuerpo de la petición está vacío");
        }
        if (content.length > MAX_BYTES) {
            throw new ResponseStatusException(HttpStatus.PAYLOAD_TOO_LARGE, "El JSON supera el tamaño máximo permitido (2 MB)");
        }
        return accepted(jobService.submit(content, "request-body.json", CurrentUser.username()));
    }

    // 202 Accepted: el trabajo se ha aceptado pero aún no ha terminado; Location dice dónde consultarlo
    private static ResponseEntity<ImportJob.Snapshot> accepted(ImportJob.Snapshot job) {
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
