package com.vulnfollowup.database;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;

// Reproducibilidad (Hito de Seguimiento): hay dos formas de crear la base de datos
//   1) automática: Flyway (V1__schema.sql) + importador JSON al arrancar el backend
//   2) manual:     psql con database/schema.sql + database/data.sql
// Este test garantiza que las dos dan el MISMO resultado y que no se separan con el tiempo.
class SqlScriptsSyncTest {

    private static final Path ROOT = Path.of("..");           // mvn test se ejecuta desde backend/
    private static final String MARKER = "-- ---------- Seguridad: usuarios y roles ----------";

    private static String read(String path) throws IOException {
        return Files.readString(ROOT.resolve(path), StandardCharsets.UTF_8).replace("\r\n", "\n");
    }

    @Test
    void schemaSqlEsIgualQueLaMigracionDeFlyway() throws IOException {
        String flyway = read("backend/src/main/resources/db/migration/V1__schema.sql");
        String schema = read("database/schema.sql");

        // Se compara desde la primera tabla (las cabeceras de comentario son distintas)
        assertThat(schema.substring(schema.indexOf(MARKER)))
                .isEqualTo(flyway.substring(flyway.indexOf(MARKER)));
    }

    @Test
    void dataSqlContieneTodosLosActivosProveedoresYVulnerabilidadesDeLosJson() throws IOException {
        String data = read("database/data.sql");
        ObjectMapper mapper = new ObjectMapper();

        for (JsonNode asset : mapper.readTree(ROOT.resolve("data/assets.json").toFile())) {
            assertThat(data).contains("'" + asset.get("name").asText().replace("'", "''") + "'");
        }
        JsonNode vulns = mapper.readTree(ROOT.resolve("data/vulnerabilities_ok.json").toFile());
        assertThat(vulns.size()).isGreaterThanOrEqualTo(20);
        for (JsonNode v : vulns) {
            assertThat(data).contains("'" + v.get("code").asText() + "'");
        }
        // Proveedores TIC y el enlace con los activos que prestan
        for (JsonNode p : mapper.readTree(ROOT.resolve("data/providers.json").toFile())) {
            String name = "'" + p.get("name").asText().replace("'", "''") + "'";
            assertThat(data).contains(name)
                    .contains("UPDATE asset SET provider_id = (SELECT id FROM ict_provider WHERE name = " + name + ")");
        }
        // Todo en una transacción y parando en el primer error
        assertThat(data).contains("ON_ERROR_STOP on").contains("BEGIN;").contains("COMMIT;");
    }
}
