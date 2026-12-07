package com.vulnfollowup.importer;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.locks.ReentrantLock;

// Importación JSON en SEGUNDO PLANO (PSP - concurrencia).
//
//   POST /api/imports/vulnerabilities  -> se crea el trabajo, se entrega al ExecutorService
//                                         y se responde 202 al momento con el jobId
//   GET  /api/imports/{jobId}          -> el cliente consulta el progreso y el informe de errores
//
// RECURSOS COMPARTIDOS entre hilos y cómo se protege cada uno:
//
//  1) El registro de trabajos (jobs): lo escriben los hilos HTTP (alta) y lo leen todos.
//     -> ConcurrentHashMap: put/get seguros sin bloquear el mapa entero.
//
//  2) Los contadores de estadísticas (importaciones correctas, fallidas, registros).
//     -> AtomicInteger: incrementAndGet() es una operación atómica (CAS). Con un "int" normal,
//        "contador++" son 3 pasos (leer, sumar, escribir) y dos hilos pueden pisarse:
//        se pierde una actualización (condición de carrera). Lo demuestra ImportConcurrencyTest.
//
//  3) La propia importación en la base de datos (sección crítica).
//     -> ReentrantLock: solo UNA importación a la vez. El importador hace "comprobar si los
//        códigos ya existen" y después "insertar"; si dos ficheros con el mismo CVE se importaran
//        a la vez, los dos pasarían la comprobación (check-then-act) y el segundo fallaría al
//        insertar. Con el lock, el segundo espera, ve los códigos ya guardados y su informe dice
//        claramente "ya existe en la base de datos". El UNIQUE de la BD queda como última defensa.
@Service
public class ImportJobService {

    private static final Logger log = LoggerFactory.getLogger(ImportJobService.class);
    private static final int MAX_JOBS_IN_MEMORY = 100;

    private final VulnerabilityImporter importer;
    private final ExecutorService executor;
    private final ObjectMapper objectMapper;

    private final Map<String, ImportJob> jobs = new ConcurrentHashMap<>();       // (1)
    private final AtomicInteger succeededImports = new AtomicInteger();           // (2)
    private final AtomicInteger failedImports = new AtomicInteger();              // (2)
    private final AtomicInteger importedRecords = new AtomicInteger();            // (2)
    private final ReentrantLock importLock = new ReentrantLock(true);             // (3) justo: por orden de llegada

    public ImportJobService(VulnerabilityImporter importer,
                            @Qualifier("importExecutor") ExecutorService executor,
                            ObjectMapper objectMapper) {
        this.importer = importer;
        this.executor = executor;
        this.objectMapper = objectMapper;
    }

    // Se llama desde el hilo HTTP: no hace el trabajo pesado, solo lo encola y vuelve enseguida
    public ImportJob.Snapshot submit(byte[] content, String fileName, String username) {
        ImportJob job = new ImportJob(fileName, username);
        jobs.put(job.getId(), job);
        cleanOldJobs();
        executor.submit(() -> run(job, content));
        log.info("Importación {} encolada: fichero '{}' de '{}'", job.getId(), fileName, username);
        return job.snapshot();
    }

    // Se ejecuta en un hilo del pool "vfu-import-N"
    void run(ImportJob job, byte[] content) {
        job.start();
        try {
            List<VulnerabilityImportRecord> records = objectMapper.readValue(content, new TypeReference<>() {
            });
            int n;
            importLock.lock();               // (3) sección crítica: una importación a la vez
            try {
                n = importer.importAll(records, job.snapshot().requestedBy());
            } finally {
                importLock.unlock();         // siempre en finally: un error no deja el lock cogido
            }
            succeededImports.incrementAndGet();
            importedRecords.addAndGet(n);
            job.done(n);
            log.info("Importación {} terminada en {}: {} vulnerabilidades", job.getId(),
                    Thread.currentThread().getName(), n);
        } catch (ImportValidationException e) {
            failedImports.incrementAndGet();
            job.fail(e.getErrors());
            log.warn("Importación {} rechazada (rollback, nada guardado): {} errores", job.getId(), e.getErrors().size());
        } catch (JsonProcessingException e) {
            failedImports.incrementAndGet();
            job.fail(List.of("El fichero no es un JSON válido: " + e.getOriginalMessage()));
            log.warn("Importación {}: JSON mal formado", job.getId());
        } catch (Exception e) {
            // Cualquier otro fallo (p. ej. la BD rechaza un registro): la transacción ya ha hecho
            // rollback; se registra en el log y se informa al usuario sin detalles internos.
            failedImports.incrementAndGet();
            job.fail(List.of("Error inesperado al importar; no se ha guardado ningún registro"));
            log.error("Importación {} fallida", job.getId(), e);
        }
    }

    public ImportJob.Snapshot get(String jobId) {
        ImportJob job = jobs.get(jobId);
        if (job == null) {
            throw new NoSuchElementException("No existe la importación " + jobId);
        }
        return job.snapshot();
    }

    public List<ImportJob.Snapshot> list() {
        return jobs.values().stream().map(ImportJob::snapshot)
                .sorted(Comparator.comparing(ImportJob.Snapshot::createdAt).reversed())
                .toList();
    }

    public Stats stats() {
        return new Stats(succeededImports.get(), failedImports.get(), importedRecords.get(), jobs.size());
    }

    public record Stats(int succeededImports, int failedImports, int importedRecords, int jobsInMemory) {
    }

    // Para no acumular trabajos en memoria indefinidamente: se quitan los más antiguos terminados
    private void cleanOldJobs() {
        if (jobs.size() <= MAX_JOBS_IN_MEMORY) return;
        jobs.values().stream()
                .map(ImportJob::snapshot)
                .filter(s -> s.status() == ImportJob.Status.DONE || s.status() == ImportJob.Status.FAILED)
                .sorted(Comparator.comparing(ImportJob.Snapshot::createdAt))
                .limit(jobs.size() - MAX_JOBS_IN_MEMORY)
                .forEach(s -> jobs.remove(s.jobId()));
    }
}
