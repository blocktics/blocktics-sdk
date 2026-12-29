package io.blocktics.platform.security;

import java.util.Set;
import java.util.UUID;

/**
 * Única forma de verificar permisos (ADR-0057). Disponible como bean {@code access} para SpEL:
 * {@code @PreAuthorize("@access.can('objects:definitions:manage')")}.
 *
 * <p>Reglas de resolución:</p>
 * <ol>
 *   <li>{@code SUPER_ADMIN} puede todo.</li>
 *   <li>{@code ADMIN} puede todo dentro de su instancia.</li>
 *   <li>Los roles globales del usuario dan sus permisos en todos los sitios de la instancia.</li>
 *   <li>Los roles de sitio dan sus permisos solo en ese sitio, y solo los declarados con alcance
 *       {@link PermissionScope#SITE}.</li>
 * </ol>
 */
public interface AccessService {

    /** El permiso en el sitio activo de la sesión o, si no hay, en la instancia. */
    boolean can(String permission);

    /** El permiso en un sitio concreto; {@code siteId} nulo = solo roles globales. */
    boolean can(String permission, UUID siteId);

    /**
     * Sitios de la instancia actual donde el usuario tiene el permiso. Si lo tiene por un rol global
     * (o es administrador), son todos los sitios de la instancia.
     */
    Set<UUID> sitesWhere(String permission);
}
