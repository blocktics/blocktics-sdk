package io.blocktics.platform.security;

import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;

/** Nombres de permisos compartidos entre módulos (ADR-0057). */
public final class PermissionNames {

    private PermissionNames() {}

    /** Configurar objetos dinámicos: definiciones, campos, vista de gestión. */
    public static final String OBJECTS_DEFINITIONS_MANAGE = "objects:definitions:manage";
    /** Crear y editar tableros. */
    public static final String DASHBOARDS_MANAGE = "dashboards:boards:manage";
    /** Diseñar y publicar flujos. */
    public static final String WORKFLOWS_MANAGE = "workflows:manage";

    /**
     * Permisos que solo tiene SUPER_ADMIN: el comodín de ADMIN no los incluye y un ADMIN no los puede dar.
     */
    public static final Set<String> SUPER_ADMIN_ONLY = Set.of("system:admin", "instance:delete");

    private static final Pattern SEGMENT = Pattern.compile("^[a-z0-9_-]+$");

    /** Acción sobre los registros de un objeto: {@code read}, {@code create}, {@code update} o {@code delete}. */
    public static String object(String objectCode, String action) {
        return "objects:" + segment(objectCode) + ":" + action;
    }

    /** Ejecutar un flujo. */
    public static String workflowRun(String slug) {
        return "workflows:" + segment(slug) + ":run";
    }

    /** Ver un tablero. */
    public static String dashboardView(String code) {
        return "dashboards:" + segment(code) + ":view";
    }

    /** true si el código sirve como segmento de un nombre de permiso. */
    public static boolean isValidSegment(String value) {
        return value != null && SEGMENT.matcher(value.trim().toLowerCase(Locale.ROOT)).matches();
    }

    private static String segment(String value) {
        if (!isValidSegment(value)) {
            throw new IllegalArgumentException("Código no válido para un permiso: '" + value + "'");
        }
        return value.trim().toLowerCase(Locale.ROOT);
    }
}
