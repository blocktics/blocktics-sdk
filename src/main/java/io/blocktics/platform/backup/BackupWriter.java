package io.blocktics.platform.backup;

import java.io.IOException;

/**
 * Escritor de archivos en streaming dentro del directorio asignado a un contribuidor
 * en un paquete {@code .btbak} (ADR-0060).
 *
 * <p>Las rutas relativas deben ser nombres simples o subrutas relativas sin {@code ..} ni barras iniciales,
 * por ejemplo {@code "config.json"} o {@code "pages.ndjson"}.</p>
 */
public interface BackupWriter {

    /**
     * Serializa un objeto o estructura de configuración como JSON UTF-8 formateado.
     */
    void writeJson(String relativePath, Object value) throws IOException;

    /**
     * Abre un escritor NDJSON (un registro JSON por línea) para exportar colecciones grandes en streaming.
     */
    NdjsonRecordWriter openNdjson(String relativePath) throws IOException;

    /**
     * Registra una advertencia no bloqueante (por ejemplo, campos sensibles redactados) en el manifiesto.
     */
    void addWarning(String message);

    /**
     * Escritor en streaming de registros individuales en formato NDJSON.
     */
    interface NdjsonRecordWriter extends AutoCloseable {
        void writeRecord(Object record) throws IOException;
        long count();

        @Override
        void close() throws IOException;
    }
}
