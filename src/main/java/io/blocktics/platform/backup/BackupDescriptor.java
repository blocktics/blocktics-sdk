package io.blocktics.platform.backup;

import java.util.Objects;
import java.util.Set;

/**
 * Metadatos declarativos de un contribuidor de respaldos (ADR-0060).
 *
 * @param moduleId      identificador técnico único y estable (ej. {@code "platform-core"}, {@code "app-cms"})
 * @param label         nombre legible mostrado en el panel de administración
 * @param schemaVersion versión semántica del esquema exportado (ej. {@code "1.0.0"})
 * @param order         orden ascendente de ejecución (10..39 core, 40..99 plataforma, 100+ apps/plugins)
 * @param scopes        alcances soportados ({@link BackupScope#INSTANCE}, {@link BackupScope#SITE})
 * @param categories    categorías que este contribuidor puede exportar
 */
public record BackupDescriptor(
        String moduleId,
        String label,
        String schemaVersion,
        int order,
        Set<BackupScope> scopes,
        Set<BackupCategory> categories
) {
    public BackupDescriptor {
        if (moduleId == null || !moduleId.matches("[a-z0-9][a-z0-9._-]{1,63}")) {
            throw new IllegalArgumentException("moduleId inválido para BackupDescriptor: " + moduleId);
        }
        Objects.requireNonNull(label, "label es obligatorio");
        if (schemaVersion == null || schemaVersion.isBlank()) {
            schemaVersion = "1.0.0";
        }
        scopes = scopes == null || scopes.isEmpty() ? Set.of(BackupScope.INSTANCE) : Set.copyOf(scopes);
        categories = categories == null || categories.isEmpty() ? Set.of(BackupCategory.CONFIG) : Set.copyOf(categories);
    }

    public boolean supportsScope(BackupScope scope) {
        return scope != null && scopes.contains(scope);
    }

    public boolean supportsCategory(BackupCategory category) {
        return category != null && categories.contains(category);
    }
}
