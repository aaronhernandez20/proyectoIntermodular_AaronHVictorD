package com.vulnfollowup.importer;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

// PRUEBA DE CONCURRENCIA (PSP - Hito de Seguimiento):
//  1) Demuestra la condición de carrera: SIN sincronización se pierde una actualización.
//  2) Demuestra la solución: con AtomicInteger no se pierde ninguna.
//  3) Comprueba que el ReentrantLock de ImportJobService hace que las importaciones
//     se ejecuten de una en una aunque lleguen 10 a la vez, y que los contadores cuadran.
class ImportConcurrencyTest {

    private ExecutorService pool;

    @BeforeEach
    void setUp() {
        pool = Executors.newFixedThreadPool(4);
    }

    @AfterEach
    void tearDown() {
        pool.shutdownNow();
    }

    // ---------- 1) El problema: "contador++" sin protección ----------

    // Contador SIN sincronizar. La barrera obliga a que los dos hilos lean el valor ANTES de que
    // ninguno escriba (justo lo que puede pasar por azar en producción): así el fallo es
    // reproducible siempre, no "a veces".
    static class ContadorInseguro {
        int valor = 0;

        void incrementar(CyclicBarrier entreLeerYEscribir) throws Exception {
            int leido = valor;                // 1. leer
            entreLeerYEscribir.await();       //    (el otro hilo también ha leído el mismo valor)
            valor = leido + 1;                // 2. escribir -> pisa la escritura del otro hilo
        }
    }

    @Test
    void sinSincronizacionSePierdeUnaActualizacion() throws Exception {
        ContadorInseguro contador = new ContadorInseguro();
        CyclicBarrier barrera = new CyclicBarrier(2);

        var a = pool.submit(() -> { contador.incrementar(barrera); return null; });
        var b = pool.submit(() -> { contador.incrementar(barrera); return null; });
        a.get(5, TimeUnit.SECONDS);
        b.get(5, TimeUnit.SECONDS);

        // Dos incrementos, pero el valor final es 1: CONDICIÓN DE CARRERA (lost update)
        assertThat(contador.valor).isEqualTo(1);
    }

    // ---------- 2) La solución: AtomicInteger (operación atómica) ----------

    @Test
    void conAtomicIntegerNoSePierdeNinguna() throws Exception {
        AtomicInteger contador = new AtomicInteger();
        int hilos = 8, vecesPorHilo = 10_000;
        CountDownLatch salida = new CountDownLatch(1);
        List<java.util.concurrent.Future<?>> tareas = new ArrayList<>();

        ExecutorService muchos = Executors.newFixedThreadPool(hilos);
        try {
            for (int h = 0; h < hilos; h++) {
                tareas.add(muchos.submit(() -> {
                    salida.await();                         // todos arrancan a la vez
                    for (int i = 0; i < vecesPorHilo; i++) contador.incrementAndGet();
                    return null;
                }));
            }
            salida.countDown();
            for (var t : tareas) t.get(10, TimeUnit.SECONDS);
        } finally {
            muchos.shutdownNow();
        }
        assertThat(contador.get()).isEqualTo(hilos * vecesPorHilo);   // 80.000 exactos
    }

    // ---------- 3) El servicio real: 10 importaciones simultáneas ----------

    @Test
    void importacionesSimultaneasSeEjecutanDeUnaEnUnaYLosContadoresCuadran() throws Exception {
        AtomicInteger dentro = new AtomicInteger();      // cuántas importaciones hay a la vez dentro
        AtomicInteger maximo = new AtomicInteger();      // el máximo visto
        VulnerabilityImporter importer = mock(VulnerabilityImporter.class);
        when(importer.importAll(any(), anyString())).thenAnswer(inv -> {
            int ahora = dentro.incrementAndGet();
            maximo.accumulateAndGet(ahora, Math::max);
            Thread.sleep(20);                            // simula el trabajo en la BD
            dentro.decrementAndGet();
            return 23;
        });
        ImportJobService service = new ImportJobService(importer, pool, new ObjectMapper().findAndRegisterModules());

        // 10 peticiones HTTP que llegan a la vez
        CountDownLatch salida = new CountDownLatch(1);
        ExecutorService clientes = Executors.newFixedThreadPool(10);
        List<java.util.concurrent.Future<String>> ids = new ArrayList<>();
        try {
            for (int i = 0; i < 10; i++) {
                int n = i;
                ids.add(clientes.submit(() -> {
                    salida.await();
                    return service.submit("[]".getBytes(StandardCharsets.UTF_8), "f" + n + ".json", "analyst").jobId();
                }));
            }
            salida.countDown();
            List<String> jobIds = new ArrayList<>();
            for (var f : ids) jobIds.add(f.get(5, TimeUnit.SECONDS));
            esperarATodos(service, jobIds);
        } finally {
            clientes.shutdownNow();
        }

        assertThat(maximo.get()).as("nunca hay dos importaciones a la vez (ReentrantLock)").isEqualTo(1);
        assertThat(service.stats().succeededImports()).isEqualTo(10);
        assertThat(service.stats().importedRecords()).isEqualTo(230);   // 10 x 23, sin perder ninguna
        assertThat(service.list()).hasSize(10).allMatch(j -> j.status() == ImportJob.Status.DONE);
    }

    @Test
    void ficheroConErroresQuedaFailedConElInforme() throws Exception {
        VulnerabilityImporter importer = mock(VulnerabilityImporter.class);
        when(importer.importAll(any(), anyString()))
                .thenThrow(new ImportValidationException(List.of("Registro 4 (VFU-0904): el activo 'X' no existe")));
        ImportJobService service = new ImportJobService(importer, pool, new ObjectMapper().findAndRegisterModules());

        String conErrores = service.submit("[]".getBytes(StandardCharsets.UTF_8), "malo.json", "analyst").jobId();
        String noEsJson = service.submit("esto no es json".getBytes(StandardCharsets.UTF_8), "x.json", "analyst").jobId();
        esperarATodos(service, List.of(conErrores, noEsJson));

        assertThat(service.get(conErrores).status()).isEqualTo(ImportJob.Status.FAILED);
        assertThat(service.get(conErrores).errors()).singleElement().asString().contains("VFU-0904");
        assertThat(service.get(noEsJson).errors()).singleElement().asString().contains("no es un JSON válido");
        assertThat(service.stats().failedImports()).isEqualTo(2);
    }

    private static void esperarATodos(ImportJobService service, List<String> jobIds) throws InterruptedException {
        long limite = System.currentTimeMillis() + 10_000;
        while (System.currentTimeMillis() < limite) {
            boolean terminados = jobIds.stream().map(service::get)
                    .allMatch(j -> j.status() == ImportJob.Status.DONE || j.status() == ImportJob.Status.FAILED);
            if (terminados) return;
            Thread.sleep(20);
        }
        throw new AssertionError("Las importaciones no han terminado a tiempo");
    }
}
