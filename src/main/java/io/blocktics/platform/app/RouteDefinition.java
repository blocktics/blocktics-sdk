package io.blocktics.platform.app;

/**
 * Prefijo de URL que una app declara al platform.
 * El platform registra estas rutas y las asocia a la app instalada.
 */
public record RouteDefinition(String prefix, boolean isPublic) {

    /** Ruta que requiere autenticación */
    public static RouteDefinition prefix(String prefix) {
        return new RouteDefinition(prefix, false);
    }

    /** Ruta pública sin autenticación */
    public static RouteDefinition publicPrefix(String prefix) {
        return new RouteDefinition(prefix, true);
    }
}
