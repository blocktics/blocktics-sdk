package plugins.ejemplo.service;

import io.blocktics.platform.app.AppDescriptor;
import io.blocktics.platform.app.Permission;
import io.blocktics.platform.security.PermissionDefinition;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.io.InputStream;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class EjemploAppTest {

    /** Quien activa el módulo decide por lo que dice plugin.json: tiene que coincidir con el código. */
    @Test
    void manifestMatchesTheCode() throws Exception {
        JsonNode manifest;
        try (InputStream in = getClass().getResourceAsStream("/META-INF/blocktics/plugin.json")) {
            manifest = JsonMapper.builder().build().readTree(in);
        }
        List<String> declared = manifest.get("permissions").valueStream().map(JsonNode::asString).toList();
        AppDescriptor descriptor = new EjemploApp().descriptor();
        assertEquals(manifest.get("version").asString(), descriptor.version());
        assertEquals(declared, new EjemploApp().permissions().stream().map(Permission::name).toList());
        assertEquals(declared, new EjemploPermissionCatalog().permissions().stream().map(PermissionDefinition::name).toList());
    }

    @Test
    void titleIsRequiredAndLimited() {
        assertEquals("Hola", JdbcEjemploService.validTitle("  Hola "));
        assertThrows(IllegalArgumentException.class, () -> JdbcEjemploService.validTitle(" "));
        assertThrows(IllegalArgumentException.class, () -> JdbcEjemploService.validTitle("x".repeat(201)));
    }
}
