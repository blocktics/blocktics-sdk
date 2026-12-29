package io.blocktics.platform.api;

import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Contrato de plataforma para aprovisionar Objetos Dinámicos de forma declarativa (p. ej. desde
 * {@code objects.json} y {@code object-entries.json} de un Site Initializer), sin que la app que lo
 * consume dependa de {@code module-objects}.
 *
 * <p>Todas las operaciones son idempotentes ("solo crea lo que falta") y reciben la instancia de
 * forma explícita, porque se ejecutan sin usuario autenticado (arranque headless, setup).</p>
 */
public interface ObjectProvisioningAPI {

    /**
     * Definición declarativa de un objeto.
     *
     * @param fields lista de campos con el mismo formato que el editor de objetos:
     *               {@code name}, {@code label}, {@code type}, {@code required}, {@code options},
     *               {@code placeholder}, {@code helpText} y, para {@code repeatable}, {@code fields}
     *               (subcampos)
     * @param siteScoped {@code true}: cada registro pertenece a un sitio (objeto «por sitio»)
     * @param adminView  vista de gestión en el panel (se aplica solo si el objeto aún no tiene una)
     */
    record ObjectSpec(String code,
                      String name,
                      String pluralName,
                      String description,
                      List<Map<String, Object>> fields,
                      boolean siteScoped,
                      Map<String, Object> adminView) {

        /** Objeto de toda la instancia (sin registros por sitio). */
        public ObjectSpec(String code, String name, String pluralName, String description, List<Map<String, Object>> fields) {
            this(code, name, pluralName, description, fields, false, null);
        }

        public ObjectSpec(String code, String name, String pluralName, String description, List<Map<String, Object>> fields,
                          boolean siteScoped) {
            this(code, name, pluralName, description, fields, siteScoped, null);
        }
    }

    /**
     * Relación declarativa desde {@code sourceCode} hacia {@code targetCode}.
     *
     * @param type {@code ONE_TO_MANY} (por defecto) o {@code MANY_TO_MANY}
     */
    record RelationshipSpec(String sourceCode,
                            String targetCode,
                            String name,
                            String label,
                            String type) {}

    /**
     * Resultado de {@link #ensureObject}.
     *
     * @param created     el objeto no existía y se creó
     * @param published   el objeto quedó publicado en esta llamada (tabla creada o sincronizada)
     * @param fieldsAdded campos declarados que faltaban y se agregaron a un objeto existente
     */
    record ObjectProvisionResult(String code, boolean created, boolean published, List<String> fieldsAdded) {}

    /**
     * Crea el objeto si falta y lo publica (crea su tabla). Si ya existe, no modifica sus campos;
     * solo agrega los campos declarados que aún no tiene y lo publica si seguía en borrador.
     */
    ObjectProvisionResult ensureObject(UUID instanceId, UUID siteId, ObjectSpec spec);

    /**
     * Crea la relación si no existe otra con el mismo nombre en el objeto origen.
     *
     * @return {@code true} si se creó
     */
    boolean ensureRelationship(UUID instanceId, RelationshipSpec spec);

    /**
     * Inserta registros iniciales en un objeto publicado.
     *
     * <ul>
     *   <li>Con {@code keyField}: inserta solo los registros cuyo valor en ese campo no existe aún.</li>
     *   <li>Sin {@code keyField}: inserta todos solo si el objeto no tiene registros.</li>
     * </ul>
     * Nunca actualiza registros existentes.
     *
     * @return cantidad de registros insertados
     */
    int seedEntries(UUID instanceId, UUID siteId, String objectCode, String keyField, List<Map<String, Object>> entries);

    /**
     * Tablero declarado en un initializer.
     *
     * @param scope  {@code site}: se filtra por el sitio activo del panel; {@code global}: siempre todos los sitios
     * @param blocks bloques del tablero (ver la vista de tableros del panel)
     */
    record DashboardSpec(String code, String name, String description, String scope, boolean menu,
                         List<Map<String, Object>> blocks) {}

    /**
     * Crea el tablero si no existe un tablero con ese código en la instancia (no toca los que ya existen,
     * para no pisar lo que se ajustó en el panel). Devuelve {@code true} si lo creó.
     */
    default boolean ensureDashboard(UUID instanceId, DashboardSpec spec) {
        return false;
    }
}
