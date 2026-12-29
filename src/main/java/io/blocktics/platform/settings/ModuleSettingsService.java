package io.blocktics.platform.settings;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/**
 * Servicio de configuración en cascada del ecosistema BlockTics:
 * {@code Default del Módulo → Override de Instancia → Override de Sitio}.
 *
 * Permite personalizar comportamiento por instancia o por sitio sin tocar código
 * ni duplicar módulos (Config > Fork).
 */
public interface ModuleSettingsService {

    /**
     * Resuelve el valor efectivo aplicando precedencia Sitio → Instancia.
     */
    Optional<String> get(String moduleId, String key, UUID instanceId, UUID siteId);

    default String getString(String moduleId, String key, UUID instanceId, UUID siteId, String defaultValue) {
        return get(moduleId, key, instanceId, siteId).orElse(defaultValue);
    }

    default boolean getBoolean(String moduleId, String key, UUID instanceId, UUID siteId, boolean defaultValue) {
        return get(moduleId, key, instanceId, siteId)
            .map(v -> "true".equalsIgnoreCase(v.trim()) || "1".equals(v.trim()))
            .orElse(defaultValue);
    }

    default int getInt(String moduleId, String key, UUID instanceId, UUID siteId, int defaultValue) {
        return get(moduleId, key, instanceId, siteId)
            .map(v -> {
                try {
                    return Integer.parseInt(v.trim());
                } catch (NumberFormatException e) {
                    return defaultValue;
                }
            })
            .orElse(defaultValue);
    }

    /**
     * Retorna todos los ajustes resueltos de un módulo para una instancia y sitio dados.
     */
    Map<String, String> getAllResolved(String moduleId, UUID instanceId, UUID siteId);

    void setInstanceValue(String moduleId, String key, UUID instanceId, String value);

    void setSiteValue(String moduleId, String key, UUID instanceId, UUID siteId, String value);

    void clearSiteOverride(String moduleId, String key, UUID instanceId, UUID siteId);
}
