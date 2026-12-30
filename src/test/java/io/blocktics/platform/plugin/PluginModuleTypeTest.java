package io.blocktics.platform.plugin;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PluginModuleTypeTest {

    @Test
    void resolvesOfficialModuleTypesCaseInsensitively() {
        assertEquals(PluginModuleType.APP, PluginModuleType.fromCode("app"));
        assertEquals(PluginModuleType.API, PluginModuleType.fromCode("api"));
        assertEquals(PluginModuleType.SERVICE, PluginModuleType.fromCode("SERVICE"));
        assertEquals(PluginModuleType.REST, PluginModuleType.fromCode("rest"));
        assertEquals(PluginModuleType.WIDGET_WEB, PluginModuleType.fromCode("widget-web"));
        assertEquals(PluginModuleType.WIDGET_WEB, PluginModuleType.fromCode("widget_web"));
        assertEquals(PluginModuleType.ADMIN_WEB, PluginModuleType.fromCode("admin-web"));
        assertEquals(PluginModuleType.OBJECTS, PluginModuleType.fromCode("objects"));
        assertEquals(PluginModuleType.CONNECTOR, PluginModuleType.fromCode("connector"));
        assertEquals(PluginModuleType.SITE_INITIALIZER, PluginModuleType.fromCode("site-initializer"));
        assertEquals(PluginModuleType.LEGACY_APP, PluginModuleType.fromCode(null));
        assertEquals(PluginModuleType.LEGACY_APP, PluginModuleType.fromCode("   "));
    }

    @Test
    void rejectsUnknownModuleType() {
        assertThrows(IllegalArgumentException.class, () -> PluginModuleType.fromCode("unknown-type"));
    }

    @Test
    void legacyManifestConstructorDefaultsToLegacyApp() {
        PluginManifest manifest = new PluginManifest(
            "demo", "Demo", "1.0.0", ">=1.0.0", "utility", "BlockTics",
            "desc", "bt_demo_", List.of(), List.of(), List.of()
        );
        assertEquals(PluginModuleType.LEGACY_APP, manifest.resolvedModuleType());
        assertNull(manifest.configClass());
    }
}
