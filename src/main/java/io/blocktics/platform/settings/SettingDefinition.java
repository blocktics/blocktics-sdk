package io.blocktics.platform.settings;

/**
 * Definición declarativa de un ajuste de módulo para configuración en cascada
 * ({@code Default → Instancia → Sitio}) y renderizado automático en el panel admin.
 */
public record SettingDefinition(
    String moduleId,
    String key,
    SettingType type,
    String defaultValue,
    String label,
    String description,
    SettingScope scope
) {
    public enum SettingType {
        STRING,
        BOOLEAN,
        INTEGER,
        DECIMAL,
        JSON
    }

    public enum SettingScope {
        INSTANCE,
        SITE,
        BOTH
    }
}
