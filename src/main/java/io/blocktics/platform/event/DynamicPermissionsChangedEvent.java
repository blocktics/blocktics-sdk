package io.blocktics.platform.event;

import java.util.UUID;

/**
 * Se creó, publicó, renombró o borró un recurso que genera permisos (objeto, flujo, tablero) en una
 * instancia. El registro de permisos vuelve a leer las {@code DynamicPermissionSource} de esa instancia
 * al confirmar la transacción (ADR-0057 §4).
 */
public class DynamicPermissionsChangedEvent extends DomainEvent {

    public DynamicPermissionsChangedEvent(UUID tenantId) {
        super(tenantId);
    }
}
