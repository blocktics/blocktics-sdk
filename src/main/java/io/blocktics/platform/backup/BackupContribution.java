package io.blocktics.platform.backup;

import java.io.IOException;
import java.util.List;

/**
 * Contrato SPI de respaldo para módulos de plataforma, apps internas y plugins externos (ADR-0060).
 *
 * <p>Cualquier módulo o app publica un bean {@code @Component} que implemente esta interfaz.
 * {@code module-backup} los descubre automáticamente, los ordena por {@link BackupDescriptor#order()}
 * y los invoca respetando el alcance ({@code instanceId}/{@code siteId}) y las categorías elegidas.</p>
 *
 * <p><strong>Reglas de seguridad obligatorias:</strong></p>
 * <ul>
 *   <li>Filtrar toda consulta estrictamente por {@code ctx.instanceId()} (y {@code ctx.siteId()} si aplica).</li>
 *   <li>Nunca exportar hashes de contraseñas, secretos TOTP/MFA, tokens/sesiones ni llaves privadas.</li>
 *   <li>Redactar cualquier ajuste sensible como {@code "__REDACTED__"} y notificar vía {@code writer.addWarning(...)}.</li>
 * </ul>
 */
public interface BackupContribution {

    /** Metadatos declarativos del contribuidor. */
    BackupDescriptor descriptor();

    /**
     * Exporta configuraciones realizadas desde panel y definiciones estructurales del módulo.
     */
    default void exportConfig(BackupContext ctx, BackupWriter writer) throws IOException {}

    /**
     * Exporta registros operativos del módulo en formato NDJSON en streaming.
     */
    default void exportData(BackupContext ctx, BackupWriter writer) throws IOException {}

    /**
     * Retorna referencias a objetos binarios en {@code MediaStorage} asociados a este módulo y alcance.
     */
    default List<BackupMediaRef> exportMediaRefs(BackupContext ctx) {
        return List.of();
    }

    /**
     * Fase 2: Valida ({@code dryRun}) o restaura configuraciones del módulo desde un paquete verificado.
     * Se ejecuta en todos los módulos antes que cualquier {@link #restoreData}, así que los registros ya pueden
     * referirse a la configuración de otros módulos. {@link RestoreTables} cubre el caso habitual.
     */
    default RestoreReport restoreConfig(RestoreContext ctx, BackupReader reader) throws IOException {
        return RestoreReport.unsupported(descriptor().moduleId());
    }

    /**
     * Fase 2: Valida ({@code dryRun}) o restaura registros del módulo desde un paquete verificado.
     */
    default RestoreReport restoreData(RestoreContext ctx, BackupReader reader) throws IOException {
        return RestoreReport.unsupported(descriptor().moduleId());
    }
}
