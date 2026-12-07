package com.vulnfollowup.importer;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

// Un trabajo de importación en segundo plano. Lo escriben DOS hilos distintos:
//   - el hilo HTTP que lo crea (PENDING) y lo consulta con GET /api/imports/{id}
//   - el hilo del pool "vfu-import-N" que lo ejecuta (RUNNING -> DONE / FAILED)
// Por eso todos los cambios de estado son métodos synchronized y la lectura (snapshot)
// también: así quien consulta nunca ve un estado a medias (p. ej. DONE con imported = 0).
public class ImportJob {

    public enum Status { PENDING, RUNNING, DONE, FAILED }

    private final String id = UUID.randomUUID().toString();
    private final String fileName;
    private final String username;
    private final Instant createdAt = Instant.now();

    private Status status = Status.PENDING;
    private int imported;
    private List<String> errors = List.of();
    private Instant startedAt;
    private Instant finishedAt;
    private String thread;

    public ImportJob(String fileName, String username) {
        this.fileName = fileName;
        this.username = username;
    }

    public synchronized void start() {
        this.status = Status.RUNNING;
        this.startedAt = Instant.now();
        this.thread = Thread.currentThread().getName();
    }

    public synchronized void done(int imported) {
        this.imported = imported;
        this.status = Status.DONE;
        this.finishedAt = Instant.now();
    }

    public synchronized void fail(List<String> errors) {
        this.errors = List.copyOf(errors);
        this.status = Status.FAILED;
        this.finishedAt = Instant.now();
    }

    // Copia inmutable para devolver en la API
    public synchronized Snapshot snapshot() {
        return new Snapshot(id, fileName, username, status, imported, errors, createdAt, startedAt, finishedAt, thread);
    }

    public String getId() {
        return id;
    }

    public record Snapshot(String jobId, String fileName, String requestedBy, Status status, int imported,
                           List<String> errors, Instant createdAt, Instant startedAt, Instant finishedAt,
                           String thread) {
    }
}
