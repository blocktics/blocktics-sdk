package io.blocktics.platform.plugin;

import java.util.Locale;

/**
 * Tipos oficiales de módulos desplegables en BlockTics (ADR-0061).
 */
public enum PluginModuleType {
    /** Aplicación completa en un solo JAR: datos, pantallas, permisos y widgets de un dominio pequeño. */
    APP("app"),
    /** Contratos públicos: interfaces *Service, DTOs record, eventos, permisos y SPIs. */
    API("api"),
    /** Persistencia (JdbcClient / Spring Data JDBC + Flyway), lógica de negocio y validadores. */
    SERVICE("service"),
    /** Exposición Headless HTTP/JSON (/api/v1/**) con @Valid y @PreAuthorize. */
    REST("rest"),
    /** Componente / Portlet / Widget arrastrable en el Page Builder (PageWidgetProvider). */
    WIDGET_WEB("widget-web"),
    /** Pantallas de backoffice (/admin/**), NavContribution y SlotContribution KPI. */
    ADMIN_WEB("admin-web"),
    /** Definiciones declarativas y handlers para module-objects / app-workflows. */
    OBJECTS("objects"),
    /** Conector externo enchufable (pasarelas, OpenData, ERPs, IA). */
    CONNECTOR("connector"),
    /** Inicializador declarativo de sitios / blueprints. */
    SITE_INITIALIZER("site-initializer"),
    /** JAR sin {@code moduleType}, anterior a ADR-0061 (compatibilidad hacia atrás). Los nuevos usan {@link #APP}. */
    LEGACY_APP("legacy-app");

    private final String code;

    PluginModuleType(String code) {
        this.code = code;
    }

    public String code() {
        return code;
    }

    /**
     * Resuelve un tipo desde su código JSON (insensible a mayúsculas/guiones bajos).
     * Retorna {@link #LEGACY_APP} si el valor es nulo o vacío.
     */
    public static PluginModuleType fromCode(String raw) {
        if (raw == null || raw.isBlank()) {
            return LEGACY_APP;
        }
        String normalized = raw.trim().toLowerCase(Locale.ROOT).replace('_', '-');
        for (PluginModuleType type : values()) {
            if (type.code.equals(normalized)) {
                return type;
            }
        }
        throw new IllegalArgumentException("Tipo de módulo no soportado en plugin.json: '" + raw + "'");
    }
}
