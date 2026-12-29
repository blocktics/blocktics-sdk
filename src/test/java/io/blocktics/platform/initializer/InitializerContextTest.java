package io.blocktics.platform.initializer;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class InitializerContextTest {

    @Test
    void defaultsLocaleTimezoneAndCopiesAttributes(@TempDir Path tempDir) {
        UUID instanceId = UUID.randomUUID();
        Map<String, Object> mutable = new HashMap<>();
        mutable.put("theme", "dental-clean");

        InitializerContext ctx = new InitializerContext(
                instanceId, "clinica.local", "Clinica Dental",
                null, "  ", "clinica-dental", true, tempDir, mutable
        );

        mutable.put("theme", "mutated");

        assertThat(ctx.locale()).isEqualTo("es-CO");
        assertThat(ctx.timezone()).isEqualTo("America/Bogota");
        assertThat(ctx.attribute("theme", String.class)).isEqualTo("dental-clean");
        assertThat(ctx.attribute("missing", Integer.class, 42)).isEqualTo(42);
        assertThat(ctx.resolveResource("manifest.json"))
                .contains(tempDir.toAbsolutePath().normalize().resolve("manifest.json"));
    }

    @Test
    void blocksPathTraversalOutsideInitializerDir(@TempDir Path tempDir) {
        InitializerContext ctx = new InitializerContext(
                UUID.randomUUID(), "clinica.local", "Clinica Dental",
                "es-CO", "America/Bogota", null, false, tempDir, Map.of()
        );

        assertThatThrownBy(() -> ctx.resolveResource("../../etc/passwd"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("initializerDir");
    }
}
