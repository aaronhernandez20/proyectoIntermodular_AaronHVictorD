package com.vulnfollowup.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.atomic.AtomicInteger;

// Pool de hilos para las tareas pesadas en segundo plano (PSP): la importación JSON.
//
// ¿Por qué un ExecutorService y no "new Thread()" en cada petición?
//  - Reutiliza un número FIJO de hilos: aunque lleguen 100 importaciones a la vez, solo
//    trabajan N; el resto espera en la cola del executor (no se agota la memoria del servidor).
//  - Los hilos tienen nombre ("vfu-import-1"...), así se ven en los logs quién hace qué.
//  - Spring llama a shutdown() al parar la aplicación (destroyMethod): no quedan hilos colgados.
@Configuration
public class AsyncConfig {

    @Bean(name = "importExecutor", destroyMethod = "shutdown")
    public ExecutorService importExecutor(@Value("${vulnfollowup.imports.threads:2}") int threads) {
        AtomicInteger n = new AtomicInteger();
        ThreadFactory factory = runnable -> {
            Thread t = new Thread(runnable, "vfu-import-" + n.incrementAndGet());
            t.setDaemon(true);
            return t;
        };
        return Executors.newFixedThreadPool(threads, factory);
    }
}
