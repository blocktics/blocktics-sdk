package io.blocktics.platform.backup;

import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Consumer;

/**
 * Lector seguro de archivos de un paquete {@code .btbak} ya verificado (Fase 2 de ADR-0060).
 */
public interface BackupReader {

    boolean exists(String relativePath);

    <T> Optional<T> readJson(String relativePath, Class<T> type) throws IOException;

    <T> long readNdjson(String relativePath, Class<T> type, Consumer<T> consumer) throws IOException;

    /** Archivo multimedia incluido en el paquete, por su clave de almacenamiento original. */
    default Optional<byte[]> readMedia(String storageKey) {
        return Optional.empty();
    }

    /** Filas (objetos JSON) de un archivo que contiene una lista; vacío si no está en el paquete. */
    default List<Map<String, Object>> readRows(String relativePath) throws IOException {
        List<Map<String, Object>> rows = new ArrayList<>();
        for (Object item : readJson(relativePath, List.class).orElse(List.of())) {
            if (item instanceof Map<?, ?> map) rows.add(asRow(map));
        }
        return rows;
    }

    /** Recorre las filas de un archivo NDJSON; no hace nada si no está en el paquete. */
    default void forEachRow(String relativePath, Consumer<Map<String, Object>> consumer) throws IOException {
        if (exists(relativePath)) {
            readNdjson(relativePath, Map.class, map -> consumer.accept(asRow(map)));
        }
    }

    private static Map<String, Object> asRow(Map<?, ?> map) {
        Map<String, Object> row = new LinkedHashMap<>();
        map.forEach((key, value) -> row.put(String.valueOf(key), value));
        return row;
    }
}
