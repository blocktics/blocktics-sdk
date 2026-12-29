package io.blocktics.platform.security;

import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * Acceso efectivo de un usuario de la instancia actual (ADR-0057 §8): qué puede hacer y en qué sitios,
 * sumando sus roles globales y sus roles de sitio. Lo implementa el módulo de permisos; la ficha de usuario
 * lo muestra sin conocer sus repositorios.
 */
public interface EffectiveAccessQuery {

    /**
     * @param permission nombre técnico ({@code objects:pedido:read})
     * @param label      etiqueta legible
     * @param group      grupo del gestor de roles
     * @param global     lo tiene en toda la instancia (por un rol global)
     * @param siteIds    sitios donde lo tiene por un rol de sitio (vacío si es global)
     * @param roles      roles que lo dan
     */
    record Grant(String permission, String label, String group, boolean global, Set<UUID> siteIds, List<String> roles) {}

    /**
     * @param fullAccessRole {@code ADMIN} o {@code SUPER_ADMIN} si el usuario tiene acceso total; si no, {@code null}
     * @param grants         permisos ordenados por grupo y etiqueta
     */
    record Summary(String fullAccessRole, List<Grant> grants) {
        public boolean fullAccess() {
            return fullAccessRole != null;
        }
    }

    /** Acceso de un usuario de la instancia actual; vacío si no existe en ella. */
    Summary forUser(UUID userId);

    /**
     * Cómo se presenta un usuario en el área privada de un sitio.
     *
     * @param displayName nombre y apellido, o el usuario si no los tiene
     * @param roleLabels  nombres legibles de sus roles globales y de sus roles en ese sitio («Gerencia»)
     */
    record Profile(String displayName, List<String> roleLabels) {
        public Profile {
            roleLabels = roleLabels == null ? List.of() : List.copyOf(roleLabels);
        }
    }

    /** Perfil para mostrar en un sitio ({@code siteId} puede ser {@code null}); vacío si el usuario no existe. */
    default Profile profile(UUID userId, UUID siteId) {
        return new Profile(null, List.of());
    }
}
