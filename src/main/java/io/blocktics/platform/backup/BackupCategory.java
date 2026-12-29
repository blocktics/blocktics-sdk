package io.blocktics.platform.backup;

/**
 * Categoría de información incluida en un respaldo (ADR-0060).
 */
public enum BackupCategory {
    /** Configuraciones realizadas desde panel, definiciones, temas, plantillas, roles y permisos. */
    CONFIG,
    /** Registros operativos y de negocio de los módulos y apps. */
    DATA,
    /** Archivos binarios multimedia almacenados en MediaStorage (opcional). */
    MEDIA
}
