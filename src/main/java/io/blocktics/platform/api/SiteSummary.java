package io.blocktics.platform.api;

import java.util.UUID;

/**
 * Resumen liviano de un Sitio (o del Ámbito Global de la instancia) para el Site Switcher del shell admin.
 * Permite a blocktics-core mostrar y cambiar entre Global y sitios concretos sin acoplarse a app-cms.
 */
public record SiteSummary(
        UUID id,
        UUID instanceId,
        String name,
        String code,
        String domain,
        boolean active,
        boolean global
) {
    /** Identificador reservado de sesión para representar el Ámbito Global de la instancia */
    public static final UUID GLOBAL_SCOPE_ID = UUID.fromString("00000000-0000-0000-0000-000000000000");

    /** Constructor retrocompatible para sitios regulares */
    public SiteSummary(UUID id, UUID instanceId, String name, String code, String domain, boolean active) {
        this(id, instanceId, name, code, domain, active, false);
    }

    public static SiteSummary global(UUID instanceId) {
        return new SiteSummary(GLOBAL_SCOPE_ID, instanceId, "Global", "global", null, true, true);
    }

    public boolean isGlobal() {
        return global || GLOBAL_SCOPE_ID.equals(id);
    }

    public String publicUrl() {
        return isGlobal() ? null : "/public/" + code;
    }

    public String privateUrl() {
        return isGlobal() ? null : "/private/" + code;
    }
}
