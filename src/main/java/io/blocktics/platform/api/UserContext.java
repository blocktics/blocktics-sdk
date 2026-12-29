package io.blocktics.platform.api;

import java.util.Set;
import java.util.UUID;

/**
 * Contexto del usuario autenticado en el request actual.
 * Obtenido vía PlatformAPI.currentUser().
 */
public record UserContext(
        UUID id,
        String username,
        String email,
        Set<String> roles,
        UUID instanceId,
        UUID organizationId   // puede ser null si el usuario no tiene org activa
) {
    public boolean hasRole(String role) {
        return roles != null && roles.contains(role);
    }
}
