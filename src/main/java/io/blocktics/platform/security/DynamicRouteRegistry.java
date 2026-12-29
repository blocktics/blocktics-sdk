package io.blocktics.platform.security;

import java.util.Set;

/**
 * Contrato para registro y revocación dinámica de rutas públicas de plugins en caliente (ADR-0061).
 *
 * Implementado en {@code module-auth} con política fail-closed: cualquier ruta no registrada
 * o revocada al descargar un módulo deja de ser accesible públicamente de inmediato.
 */
public interface DynamicRouteRegistry {

    /**
     * Registra una ruta pública acotada para un módulo propietario.
     *
     * @param ownerId identificador técnico del módulo propietario
     * @param pathPattern patrón de ruta (ej. {@code /api/v1/mi-app/public/**})
     * @param httpMethods verbos HTTP permitidos (ej. {@code GET}, {@code POST})
     */
    void registerPublicRoute(String ownerId, String pathPattern, Set<String> httpMethods);

    /**
     * Revoca todas las rutas públicas registradas por un módulo propietario (hot-unload).
     */
    void unregisterByOwner(String ownerId);
}
