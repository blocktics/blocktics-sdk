package io.blocktics.platform.storage;

import java.util.Optional;

/**
 * Almacenamiento unificado de archivos binarios (documentos, imágenes y videos) de la plataforma BlockTics.
 *
 * <p>Toda app integrada ({@code app-cms}, etc.) y todo plugin externo (como {@code bt-commerce}) puede
 * inyectar este bean en lugar de escribir directamente al sistema de archivos o implementar su propio
 * cliente S3.</p>
 *
 * <p>El backend se elige por configuración ({@code blocktics.media.storage}):
 * <ul>
 *   <li>{@code s3} — preferido en producción y Docker: <strong>SeaweedFS</strong> (Apache 2.0) o cualquier
 *       servicio compatible con S3 (Garage, MinIO, Cloudflare R2, AWS S3).</li>
 *   <li>{@code disk} — respaldo en carpeta local ({@code blocktics.media.dir}).</li>
 *   <li>{@code auto} — usa {@code s3} si {@code blocktics.media.s3.endpoint} está configurado; si no, {@code disk}.</li>
 * </ul>
 * </p>
 *
 * <p>Las claves son rutas relativas con segmentos seguros separados por {@code /}, sin {@code ..} ni barras al borde.</p>
 */
public interface MediaStorage {

    /** Identificador del backend activo: {@code s3}, {@code disk} o {@code none}. */
    String kind();

    /** Indica si el almacenamiento está habilitado para lectura y escritura. */
    default boolean enabled() {
        return !"none".equals(kind());
    }

    /** Guarda (o reemplaza) un objeto bajo la clave indicada. */
    void put(String key, byte[] data, String contentType);

    /** Lee un objeto completo, o {@link Optional#empty()} si no existe. */
    Optional<StoredObject> get(String key);

    /**
     * Lee un rango inclusivo de bytes {@code [start, end]} del objeto (para streaming de video HTTP 206).
     *
     * <p>Si {@code end} es negativo o supera el tamaño total, se ajusta al último byte disponible.</p>
     */
    Optional<StoredRange> getRange(String key, long start, long end);

    /** Verifica si existe un objeto sin descargar su contenido completo. */
    boolean exists(String key);

    /** Borra el objeto si existe (operación idempotente). */
    void delete(String key);

    /** Objeto completo leído del almacenamiento. */
    record StoredObject(byte[] data, String contentType, String etag, long contentLength) {
        public StoredObject(byte[] data, String contentType, String etag) {
            this(data, contentType, etag, data != null ? data.length : 0L);
        }
    }

    /** Fragmento de bytes leído para respuestas HTTP 206 Partial Content (streaming de video). */
    record StoredRange(byte[] data, String contentType, String etag, long start, long end, long totalLength) {}

    /** Almacenamiento deshabilitado. */
    MediaStorage NONE = new MediaStorage() {
        @Override public String kind() { return "none"; }
        @Override public void put(String key, byte[] data, String contentType) {
            throw new IllegalStateException("El almacenamiento de medios no está configurado en este servidor.");
        }
        @Override public Optional<StoredObject> get(String key) { return Optional.empty(); }
        @Override public Optional<StoredRange> getRange(String key, long start, long end) { return Optional.empty(); }
        @Override public boolean exists(String key) { return false; }
        @Override public void delete(String key) { }
    };

    /**
     * Valida una clave de objeto: segmentos de letras minúsculas, dígitos, puntos, guiones bajos y guiones,
     * sin {@code ..} ni barras iniciales/finales.
     */
    static String checkKey(String key) {
        if (key == null || !key.matches("[a-z0-9][a-z0-9._-]*(/[a-z0-9][a-z0-9._-]*)*") || key.contains("..")) {
            throw new IllegalArgumentException("Clave de archivo no válida.");
        }
        return key;
    }
}
