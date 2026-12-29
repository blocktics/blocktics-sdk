package io.blocktics.platform.security;

/**
 * Dónde puede valer un permiso (ADR-0057).
 *
 * <ul>
 *   <li>{@link #INSTANCE}: se obtiene desde un rol global y vale en toda la instancia.</li>
 *   <li>{@link #SITE}: también se puede obtener desde un rol de sitio, y entonces vale solo en ese sitio.</li>
 * </ul>
 */
public enum PermissionScope {
    INSTANCE,
    SITE
}
