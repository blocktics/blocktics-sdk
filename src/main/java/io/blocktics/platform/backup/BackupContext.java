package io.blocktics.platform.backup;

import java.time.Instant;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

/**
 * Contexto inmutable de ejecución de un respaldo (ADR-0060).
 *
 * <p>Todo contribuidor debe filtrar estrictamente sus consultas por {@link #instanceId()}
 * y, cuando {@link #siteId()} no es nulo, acotar además por dicho sitio.</p>
 */
public record BackupContext(
        UUID instanceId,
        UUID siteId,
        BackupScope scope,
        Set<BackupCategory> categories,
        boolean includeMedia,
        long maxMediaBytes,
        Instant exportedAt,
        UUID actorId
) {
    public BackupContext {
        Objects.requireNonNull(instanceId, "instanceId es obligatorio en BackupContext");
        Objects.requireNonNull(scope, "scope es obligatorio en BackupContext");
        if (scope == BackupScope.SITE && siteId == null) {
            throw new IllegalArgumentException("siteId es obligatorio cuando scope == SITE");
        }
        categories = categories == null ? Set.of(BackupCategory.CONFIG) : Set.copyOf(categories);
        exportedAt = exportedAt == null ? Instant.now() : exportedAt;
    }

    public boolean includes(BackupCategory category) {
        return categories.contains(category);
    }

    public boolean isSiteScoped() {
        return scope == BackupScope.SITE && siteId != null;
    }
}
