package io.blocktics.platform.i18n;

import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class ModuleMessagesTest {

    private final ClassLoader cl = getClass().getClassLoader();

    @Test
    void translatedKeysWinAndMissingOnesFallBackToDefaultLanguage() {
        Map<String, String> en = ModuleMessages.load(cl, "sdktest", "en-US", "es");
        assertThat(en).containsEntry("title", "Reports").containsEntry("submit", "Enviar");
        assertThat(ModuleMessages.load(cl, "sdktest", "zh", "es")).containsEntry("title", "Reportes");
        assertThat(ModuleMessages.language("pt_BR", "es")).isEqualTo("pt");
        assertThat(ModuleMessages.language(null, "es")).isEqualTo("es");
    }

    @Test
    void panelOverridesApplyOnTop() {
        MessageOverrideService overrides = new MessageOverrideService() {
            public String resolve(String m, String k, java.util.Locale l, UUID i, UUID s, String d, Object... a) { return d; }
            public Map<String, String> listOverrides(String m, String locale, UUID i, UUID s) {
                return "en".equals(locale) ? Map.of("submit", "Send") : Map.of();
            }
            public void saveOverride(String m, String k, String l, UUID i, UUID s, String v) { }
            public void deleteOverride(String m, String k, String l, UUID i, UUID s) { }
        };
        Map<String, String> msg = ModuleMessages.resolve(cl, "sdktest", "en", "es", overrides, UUID.randomUUID(), null);
        assertThat(msg).containsEntry("title", "Reports").containsEntry("submit", "Send");
        assertThat(ModuleMessages.resolve(cl, "sdktest", "en", "es", overrides, null, null)).containsEntry("submit", "Enviar");
    }
}
