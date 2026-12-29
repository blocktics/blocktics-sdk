package io.blocktics.platform.event;

import java.time.Instant;
import java.util.UUID;

/**
 * Clase base para todos los eventos de dominio de la plataforma.
 *
 * Los eventos se publican vía PlatformAPI.publishEvent() y se reciben
 * con @EventListener en cualquier módulo o app.
 *
 * Naming: <Módulo><Acción>Event — ej: UserCreatedEvent, ContentPublishedEvent
 */
public abstract class DomainEvent {

    private final UUID id = UUID.randomUUID();
    private final Instant occurredAt = Instant.now();
    private final UUID tenantId;

    protected DomainEvent(UUID tenantId) {
        this.tenantId = tenantId;
    }

    public UUID id() { return id; }
    public Instant occurredAt() { return occurredAt; }
    public UUID tenantId() { return tenantId; }
}
