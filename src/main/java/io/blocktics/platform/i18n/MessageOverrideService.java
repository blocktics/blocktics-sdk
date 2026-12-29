package io.blocktics.platform.i18n;

import java.util.Locale;
import java.util.Map;
import java.util.UUID;

/**
 * Servicio de Copy Overrides e i18n en cascada para el ecosistema BlockTics:
 * {@code Override Sitio (locale exacto → idioma) → Override Instancia (locale exacto → idioma) → Default}.
 *
 * Evita textos hardcodeados por cliente en módulos reutilizables y habilita
 * portales multi-idioma (ES/EN/PT/FR/ZH, etc.) sobre un mismo módulo.
 */
public interface MessageOverrideService {

    /**
     * Resuelve un texto con interpolación {@code {0}, {1}, ...} opcional.
     */
    String resolve(String moduleId, String key, Locale locale, UUID instanceId, UUID siteId,
                   String defaultText, Object... args);

    Map<String, String> listOverrides(String moduleId, String locale, UUID instanceId, UUID siteId);

    void saveOverride(String moduleId, String key, String locale, UUID instanceId, UUID siteId, String value);

    void deleteOverride(String moduleId, String key, String locale, UUID instanceId, UUID siteId);
}
