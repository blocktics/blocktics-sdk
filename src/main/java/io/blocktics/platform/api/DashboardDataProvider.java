package io.blocktics.platform.api;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Fuente de datos de los tableros (capa 3): cada módulo que guarda datos (Objetos Dinámicos, Flujos…) publica
 * sus fuentes y sabe agregarlas. Los tableros solo combinan fuentes; no conocen las tablas.
 *
 * <p>Una fuente se identifica como {@code tipo:código}, por ejemplo {@code object:pedido} o
 * {@code workflow:hacer-pedido}.</p>
 */
public interface DashboardDataProvider {

    /** Agrupación por sitio (solo fuentes con registros por sitio). */
    String GROUP_SITE = "_site";
    /** Prefijo de agrupación por fecha: {@code _date:day}, {@code _date:week}, {@code _date:month}. */
    String GROUP_DATE_PREFIX = "_date:";

    /** Tipo de fuente que atiende ({@code object}, {@code workflow}). */
    String sourceType();

    /** Fuentes disponibles en la instancia. */
    List<SourceInfo> listSources(UUID instanceId);

    /** Agrega una fuente: conteo, suma o promedio, opcionalmente agrupado. */
    List<Bucket> aggregate(UUID instanceId, UUID siteId, AggregateQuery query);

    /** Últimos registros (para bloques de lista); vacío si la fuente no lo soporta. */
    default List<Map<String, Object>> records(UUID instanceId, UUID siteId, AggregateQuery query, String sortField, boolean ascending) {
        return List.of();
    }

    /**
     * @param code       código dentro del tipo (sin prefijo)
     * @param name       nombre para mostrar
     * @param siteScoped tiene registros por sitio (permite agrupar por sitio)
     * @param fields     campos usables en filtros, métricas y agrupaciones
     * @param titleField campo que identifica un registro en listas (puede ser {@code null})
     * @param labels     textos para valores de opciones ({@code en_preparacion} → «En preparación»)
     */
    record SourceInfo(String code, String name, boolean siteScoped, List<SourceField> fields,
                      String titleField, Map<String, String> labels) {
        public SourceInfo {
            fields = fields == null ? List.of() : List.copyOf(fields);
            labels = labels == null ? Map.of() : Map.copyOf(labels);
        }

        public SourceField field(String name) {
            if (name == null) return null;
            for (SourceField f : fields) {
                if (f.name().equals(name)) return f;
            }
            return null;
        }
    }

    /** Campo de una fuente; {@code type}: text, number, date, select, boolean… */
    record SourceField(String name, String label, String type, List<String> options) {
        public SourceField {
            options = options == null ? List.of() : List.copyOf(options);
        }
    }

    /** Condición de un filtro: igual a {@code value}, o distinto si {@code value} empieza por «!». */
    record Filter(String field, String value) {}

    /**
     * @param sourceCode  código de la fuente (sin prefijo de tipo)
     * @param metric      {@code count}, {@code sum} o {@code avg}
     * @param metricField campo numérico para suma o promedio
     * @param groupBy     campo, {@link #GROUP_SITE}, {@code _date:day|week|month} o {@code null}
     * @param dateField   campo de fecha para el rango y la agrupación por fecha
     * @param from        desde (incluido; {@code null} = abierto)
     * @param to          hasta (incluido; {@code null} = abierto)
     * @param limit       máximo de grupos o registros
     * @param zone        zona horaria para fechas con hora (p. ej. {@code America/Bogota})
     */
    record AggregateQuery(String sourceCode, String metric, String metricField, String groupBy,
                          List<Filter> filters, String dateField, LocalDate from, LocalDate to,
                          int limit, String zone) {
        public AggregateQuery {
            filters = filters == null ? List.of() : List.copyOf(filters);
            limit = Math.max(1, Math.min(limit <= 0 ? 10 : limit, 400));
        }
    }

    /** Un grupo del resultado: clave tal cual está en los datos y su valor. Sin agrupar: una sola clave {@code null}. */
    record Bucket(String key, BigDecimal value) {}
}
