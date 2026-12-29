package io.blocktics.platform.backup;

import java.util.List;

/**
 * Resultado reportado por un {@link BackupContribution} durante una simulación o restauración (Fase 2 de ADR-0060).
 */
public record RestoreReport(
        String moduleId,
        boolean supported,
        long created,
        long updated,
        long skipped,
        List<String> warnings,
        List<String> errors
) {
    public RestoreReport {
        warnings = warnings == null ? List.of() : List.copyOf(warnings);
        errors = errors == null ? List.of() : List.copyOf(errors);
    }

    public static RestoreReport unsupported(String moduleId) {
        return new RestoreReport(moduleId, false, 0, 0, 0, List.of(), List.of());
    }
}
