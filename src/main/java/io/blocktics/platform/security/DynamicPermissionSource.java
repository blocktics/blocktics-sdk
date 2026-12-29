package io.blocktics.platform.security;

import java.util.List;
import java.util.UUID;

/**
 * Fuente de permisos que nacen de recursos creados en una instancia (ADR-0057 §4): un objeto dinámico
 * publicado, un flujo o un tablero.
 *
 * <p>El registro de permisos la consulta al arrancar (para cada instancia) y cada vez que un módulo publica
 * {@link io.blocktics.platform.event.DynamicPermissionsChangedEvent}. Lo que deja de aparecer queda obsoleto;
 * nunca se borra, para no romper los roles que lo tienen.</p>
 */
public interface DynamicPermissionSource {

    /** Permisos vigentes de los recursos de una instancia. */
    List<PermissionDefinition> permissionsFor(UUID instanceId);
}
