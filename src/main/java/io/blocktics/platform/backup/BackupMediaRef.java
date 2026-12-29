package io.blocktics.platform.backup;

import java.util.Objects;

/**
 * Referencia a un archivo binario almacenado en {@code MediaStorage} asociado a un respaldo (ADR-0060).
 */
public record BackupMediaRef(
        String storageKey,
        String filename,
        String contentType,
        long sizeBytes
) {
    public BackupMediaRef {
        Objects.requireNonNull(storageKey, "storageKey es obligatorio");
        if (sizeBytes < 0) {
            sizeBytes = 0;
        }
    }
}
