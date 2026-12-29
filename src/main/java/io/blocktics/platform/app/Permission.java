package io.blocktics.platform.app;

/**
 * Permiso que una app expone al sistema de autorización.
 * Formato: "app:resource:action" — ej: "cms:content:write", "blog:posts:publish"
 */
public record Permission(String name) {

    public static Permission of(String name) {
        return new Permission(name);
    }
}
