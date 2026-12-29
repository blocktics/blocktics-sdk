package io.blocktics.platform.backup;

import java.util.Objects;
import java.util.UUID;

/**
 * Contexto de restauración o simulación ({@code dryRun}) de un respaldo (Fase 2 de ADR-0060).
 *
 * @param ids identificadores ya restaurados por este y otros módulos en la misma operación
 */
public record RestoreContext(
        UUID instanceId,
        UUID siteId,
        boolean dryRun,
        UUID actorId,
        RestoreIdMap ids
) {
    public RestoreContext {
        Objects.requireNonNull(instanceId, "instanceId es obligatorio en RestoreContext");
        ids = ids == null ? new RestoreIdMap() : ids;
    }

    public RestoreContext(UUID instanceId, UUID siteId, boolean dryRun, UUID actorId) {
        this(instanceId, siteId, dryRun, actorId, new RestoreIdMap());
    }
}
