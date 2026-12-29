package io.blocktics.platform.backup;

/**
 * Alcance de un respaldo (ADR-0060).
 */
public enum BackupScope {
    /** Respaldo de toda la instancia (incluye todos sus sitios y configuraciones globales). */
    INSTANCE,
    /** Respaldo acotado a un sitio específico dentro de la instancia. */
    SITE
}
