package io.blocktics.platform.api;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/**
 * Contrato de plataforma para descubrir, leer y escribir registros de Objetos Dinámicos
 * desde cualquier módulo o app (ej. app-workflows, app-cms) sin acoplamiento directo.
 */
public interface ObjectDataAPI {

    record ObjectSummary(
        String code,
        String name,
        String pluralName,
        String tableName,
        List<Map<String, Object>> fields
    ) {}

    /**
     * Filtro de igualdad sobre un campo declarado del objeto. Para campos de texto/select la
     * comparación ignora mayúsculas y espacios. Un {@code value} vacío desactiva el filtro.
     */
    record EntryFilter(String field, String value) {}

    /**
     * Consulta de registros con búsqueda libre, filtros, orden y paginación.
     *
     * @param search        texto libre (ILIKE sobre campos de texto); {@code null} = sin búsqueda
     * @param filters       filtros de igualdad (solo campos declarados en el objeto)
     * @param sortField     campo de orden (declarado, {@code created_at} o {@code updated_at}); {@code null} = {@code created_at}
     * @param sortAscending {@code true} = ascendente
     * @param page          página 0-based
     * @param size          tamaño de página (1..100)
     */
    record EntryQuery(String search,
                      List<EntryFilter> filters,
                      String sortField,
                      boolean sortAscending,
                      int page,
                      int size) {
        public EntryQuery {
            filters = filters == null ? List.of() : List.copyOf(filters);
            page = Math.max(0, page);
            size = Math.max(1, Math.min(size, MAX_PAGE_SIZE));
        }
    }

    /** Página de resultados de {@link #queryEntries(UUID, String, EntryQuery)}. */
    record EntryPage(List<Map<String, Object>> items, long total, int page, int size, int totalPages) {}

    int MAX_PAGE_SIZE = 100;

    List<ObjectSummary> listPublishedObjects();

    Optional<ObjectSummary> findPublishedObject(String objectCode);

    List<Map<String, Object>> listEntries(String objectCode);

    default List<Map<String, Object>> searchEntries(String objectCode, String query, int limit) {
        return listEntries(objectCode);
    }

    Optional<Map<String, Object>> getEntry(String objectCode, UUID entryId);

    Optional<Map<String, Object>> findFirstByField(String objectCode, String fieldName, Object value);

    Map<String, Object> createEntry(String objectCode, Map<String, Object> values);

    Optional<Map<String, Object>> updateEntry(String objectCode, UUID entryId, Map<String, Object> values);

    boolean deleteEntry(String objectCode, UUID entryId);

    // ── Variantes con instancia explícita ────────────────────────────────────────────────
    // Usadas por vistas públicas (visitantes anónimos, sin usuario en el contexto de seguridad)
    // e inicializadores. El {@code instanceId} SIEMPRE debe venir del servidor (p. ej. el sitio
    // que se está renderizando), nunca de un parámetro de la petición.

    default Optional<ObjectSummary> findPublishedObject(UUID instanceId, String objectCode) {
        return findPublishedObject(objectCode);
    }

    default Optional<Map<String, Object>> getEntry(UUID instanceId, String objectCode, UUID entryId) {
        return getEntry(objectCode, entryId);
    }

    default List<Map<String, Object>> listEntries(UUID instanceId, String objectCode) {
        return listEntries(objectCode);
    }

    default Optional<Map<String, Object>> findFirstByField(UUID instanceId, String objectCode, String fieldName, Object value) {
        return findFirstByField(objectCode, fieldName, value);
    }

    default Map<String, Object> createEntry(UUID instanceId, String objectCode, Map<String, Object> values) {
        return createEntry(objectCode, values);
    }

    default Optional<Map<String, Object>> updateEntry(UUID instanceId, String objectCode, UUID entryId, Map<String, Object> values) {
        return updateEntry(objectCode, entryId, values);
    }

    // ── Variantes con sitio ──────────────────────────────────────────────────────────────
    // Para objetos «por sitio» (cada registro pertenece al sitio donde se creó). {@code siteId}
    // = sitio que se renderiza o sitio activo del panel; {@code null} = todos los sitios (vista
    // global). En objetos de toda la instancia el sitio se ignora. Como el {@code instanceId},
    // el {@code siteId} SIEMPRE lo resuelve el servidor.

    default EntryPage queryEntries(UUID instanceId, UUID siteId, String objectCode, EntryQuery query) {
        return queryEntries(instanceId, objectCode, query);
    }

    /**
     * Como {@link #queryEntries(UUID, UUID, String, EntryQuery)}, y además los registros de OTROS sitios
     * en los que algún elemento de la lista {@code siteItemField} ({@code lista.campo}, p. ej.
     * {@code items.marca}) guarda {@code siteCode}: un pedido hecho en el sitio de una marca que trae
     * productos de otra (ADR-0057 §15). Sin {@code siteId} o sin {@code siteItemField} es la consulta normal.
     * Quien la usa decide si el usuario puede ver esos registros; la implementación por defecto los ignora.
     */
    default EntryPage queryEntries(UUID instanceId, UUID siteId, String objectCode, EntryQuery query,
                                   String siteItemField, String siteCode) {
        return queryEntries(instanceId, siteId, objectCode, query);
    }

    default Optional<Map<String, Object>> getEntry(UUID instanceId, UUID siteId, String objectCode, UUID entryId) {
        return getEntry(instanceId, objectCode, entryId);
    }

    default Optional<Map<String, Object>> findFirstByField(UUID instanceId, UUID siteId, String objectCode, String fieldName, Object value) {
        return findFirstByField(instanceId, objectCode, fieldName, value);
    }

    /** Crea el registro en el sitio indicado (si el objeto es «por sitio»). */
    default Map<String, Object> createEntry(UUID instanceId, UUID siteId, String objectCode, Map<String, Object> values) {
        return createEntry(instanceId, objectCode, values);
    }

    /**
     * Consulta paginada con filtros y orden. La implementación por defecto filtra, ordena y pagina
     * en memoria sobre {@link #listEntries(String)}; {@code module-objects} la resuelve en SQL.
     */
    default EntryPage queryEntries(UUID instanceId, String objectCode, EntryQuery query) {
        EntryQuery q = query != null ? query : new EntryQuery(null, List.of(), null, false, 0, 12);
        List<Map<String, Object>> source = (q.search() != null && !q.search().isBlank())
                ? searchEntries(objectCode, q.search(), MAX_PAGE_SIZE * 10)
                : listEntries(objectCode);
        List<Map<String, Object>> matches = new ArrayList<>();
        if (source != null) {
            for (Map<String, Object> row : source) {
                boolean ok = true;
                for (EntryFilter f : q.filters()) {
                    if (f == null || f.field() == null || f.value() == null || f.value().isBlank()) continue;
                    Object v = row.get(f.field());
                    if (v == null || !f.value().trim().equalsIgnoreCase(v.toString().trim())) {
                        ok = false;
                        break;
                    }
                }
                if (ok) matches.add(row);
            }
        }
        if (q.sortField() != null && !q.sortField().isBlank()) {
            String sf = q.sortField();
            Comparator<Map<String, Object>> cmp = (a, b) -> compareLoose(a.get(sf), b.get(sf));
            matches.sort(q.sortAscending() ? cmp : cmp.reversed());
        }
        int from = Math.min(q.page() * q.size(), matches.size());
        int to = Math.min(from + q.size(), matches.size());
        int totalPages = (int) Math.max(1, Math.ceil((double) matches.size() / q.size()));
        return new EntryPage(new ArrayList<>(matches.subList(from, to)), matches.size(), q.page(), q.size(), totalPages);
    }

    /** Comparación tolerante para el orden en memoria: nulos al final, números como números. */
    private static int compareLoose(Object a, Object b) {
        if (a == null && b == null) return 0;
        if (a == null) return 1;
        if (b == null) return -1;
        try {
            return new BigDecimal(a.toString().trim()).compareTo(new BigDecimal(b.toString().trim()));
        } catch (NumberFormatException e) {
            return a.toString().toLowerCase(Locale.ROOT).compareTo(b.toString().toLowerCase(Locale.ROOT));
        }
    }
}
