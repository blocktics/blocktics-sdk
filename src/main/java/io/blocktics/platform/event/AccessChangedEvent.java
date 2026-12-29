package io.blocktics.platform.event;

import java.util.UUID;

/**
 * Cambió lo que algún usuario puede hacer: los permisos de un rol, un rol borrado o las asignaciones
 * de un usuario (ADR-0057). Las sesiones afectadas se recalculan en su siguiente petición.
 *
 * @see #userId()
 */
public class AccessChangedEvent extends DomainEvent {

    private final UUID userId;

    /**
     * @param tenantId instancia afectada; {@code null} si es un rol global (afecta a todas)
     * @param userId   usuario afectado; {@code null} si el cambio afecta a todos los que tienen el rol
     */
    public AccessChangedEvent(UUID tenantId, UUID userId) {
        super(tenantId);
        this.userId = userId;
    }

    /** Usuario afectado, o {@code null} si afecta a varios. */
    public UUID userId() { return userId; }
}
