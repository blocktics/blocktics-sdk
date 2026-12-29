package io.blocktics.platform.backup;

import org.springframework.jdbc.core.JdbcTemplate;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Importa filas de un respaldo en tablas de la instancia destino.
 *
 * <p>Actualiza la fila que ya existe (por id o por su clave natural) y crea la que falta; no borra nada. El contenido
 * del archivo no es de confianza: la instancia siempre es la del contexto, solo se escriben columnas que existen y una
 * referencia a una fila de otra instancia se descarta. En simulación calcula el resultado sin escribir.</p>
 *
 * <p>Requiere {@code spring-jdbc}, que aporta el core. No es reutilizable entre restauraciones.</p>
 */
public final class RestoreTables {

    private record Column(String type, boolean required) {}

    private record Reference(String key, String table, boolean optional, UUID fallback) {}

    private final JdbcTemplate jdbc;
    private final RestoreContext ctx;
    private final Map<String, Map<String, Column>> columns = new HashMap<>();
    private final Map<String, Integer> warnings = new LinkedHashMap<>();
    private long created;
    private long updated;
    private long skipped;

    public RestoreTables(JdbcTemplate jdbc, RestoreContext ctx) {
        this.jdbc = jdbc;
        this.ctx = ctx;
    }

    /** Los roles globales afectan a todas las instancias: solo los cambia o concede un SUPER_ADMIN. */
    public boolean actorIsSuperAdmin() {
        return actorHasGlobalRole("SUPER_ADMIN");
    }

    /** El permiso de restaurar es delegable; roles y cuentas exigen además ser administrador, o se podría escalar. */
    public boolean actorIsAdmin() {
        return actorHasGlobalRole("ADMIN") || actorIsSuperAdmin();
    }

    private boolean actorHasGlobalRole(String name) {
        return ctx.actorId() != null && Boolean.TRUE.equals(jdbc.queryForObject(
                "SELECT EXISTS (SELECT 1 FROM user_roles ur JOIN roles r ON r.id = ur.role_id "
                        + "WHERE ur.user_id = ? AND r.instance_id IS NULL AND r.name IN (?, ?))",
                Boolean.class, ctx.actorId(), name, "ROLE_" + name));
    }

    public Import into(String table) {
        return new Import(table);
    }

    /** Las advertencias iguales se agrupan con su número de repeticiones. */
    public void warn(String message) {
        warnings.merge(message, 1, Integer::sum);
    }

    public void skip(String reason) {
        skipped++;
        warn(reason);
    }

    public void countCreated() {
        created++;
    }

    public void countSkipped() {
        skipped++;
    }

    public RestoreReport report(String moduleId) {
        List<String> messages = warnings.entrySet().stream()
                .map(e -> e.getValue() == 1 ? e.getKey() : e.getKey() + " (" + e.getValue() + ")")
                .toList();
        return new RestoreReport(moduleId, true, created, updated, skipped, messages, List.of());
    }

    /** Id equivalente en esta instancia (o común a todas), o {@code null} si no existe o es de otra. */
    public UUID resolve(String table, UUID archived) {
        return resolve(table, table, archived);
    }

    /** Igual que {@link #resolve(String, UUID)} para tablas importadas con otro nombre ({@link Import#as}). */
    public UUID resolve(String key, String table, UUID archived) {
        return resolve(new Reference(key, table, false, null), archived);
    }

    private UUID resolve(Reference ref, UUID archived) {
        if (archived == null) return null;
        UUID restored = ctx.ids().find(ref.key(), archived);
        if (restored != null) return restored;
        if (columnsOf(ref.table()).isEmpty()) return null;
        Boolean owned = jdbc.queryForObject("SELECT EXISTS (SELECT 1 FROM " + ref.table() + " WHERE id = ? "
                + "AND (instance_id = ? OR instance_id IS NULL))", Boolean.class, archived, ctx.instanceId());
        return Boolean.TRUE.equals(owned) ? archived : null;
    }

    private Map<String, Column> columnsOf(String table) {
        if (!table.matches("[a-z][a-z0-9_]{1,62}")) {
            throw new IllegalArgumentException("Nombre de tabla no válido: " + table);
        }
        Map<String, Column> known = columns.get(table);
        if (known == null) {
            Map<String, Column> found = new LinkedHashMap<>();
            jdbc.query("SELECT a.attname, format_type(a.atttypid, NULL), a.attnotnull FROM pg_attribute a "
                            + "WHERE a.attrelid = to_regclass(?) AND a.attnum > 0 AND NOT a.attisdropped",
                    rs -> {
                        found.put(rs.getString(1), new Column(rs.getString(2), rs.getBoolean(3)));
                    }, "public." + table);
            known = found;
            if (!found.isEmpty()) columns.put(table, found);   // una tabla dinámica puede crearse después
        }
        return known;
    }

    public static UUID uuid(Object value) {
        if (value == null) return null;
        try {
            return UUID.fromString(value.toString().trim());
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    public static String text(Object value) {
        return value == null ? null : value.toString();
    }

    /** Importación de una tabla: se configura y luego recibe las filas de una en una. */
    public final class Import {

        private final String table;
        private String key;
        private String owner = "instance_id";
        private List<String> naturalKey = List.of();
        private boolean createOnly;
        private final Map<String, Reference> references = new LinkedHashMap<>();
        private final Map<String, Reference> laterReferences = new LinkedHashMap<>();
        private final Set<String> insertOnly = new HashSet<>(Set.of("created_at", "created_by"));
        private final List<Object[]> pendingLinks = new ArrayList<>();

        private Import(String table) {
            this.table = table;
            this.key = table;
        }

        /** Nombre con el que otras tablas la referencian, si no es el de la tabla. */
        public Import as(String key) {
            this.key = key;
            return this;
        }

        /** Columnas que identifican la fila cuando su id no coincide. */
        public Import naturalKey(String... cols) {
            this.naturalKey = List.of(cols);
            return this;
        }

        /** Para tablas sin {@code instance_id}: la referencia que determina a quién pertenece la fila. */
        public Import ownedBy(String column, String target) {
            this.owner = column;
            return reference(column, target);
        }

        /** Si apunta a algo que no existe en esta instancia, la fila se omite. */
        public Import reference(String column, String target) {
            references.put(column, new Reference(target, target, false, null));
            return this;
        }

        /** Si apunta a algo que no existe en esta instancia, se vacía y la fila se importa igual. */
        public Import optionalReference(String column, String target) {
            references.put(column, new Reference(target, target, true, null));
            return this;
        }

        /** Como {@link #reference}, con un valor alternativo en vez de omitir la fila. */
        public Import referenceOr(String column, String target, UUID fallback) {
            references.put(column, new Reference(target, target, false, fallback));
            return this;
        }

        /** Referencia a filas que se importan después o en esta misma tabla; se enlaza en {@link #finish()}. */
        public Import laterReference(String column, String key, String target) {
            laterReferences.put(column, new Reference(key, target, true, null));
            return this;
        }

        /** Columnas que no se cambian en una fila existente. */
        public Import insertOnly(String... cols) {
            insertOnly.addAll(Arrays.asList(cols));
            return this;
        }

        /** Las filas que ya existen no se tocan. */
        public Import createOnly() {
            this.createOnly = true;
            return this;
        }

        /** @return el id en esta instancia, o {@code null} si la fila se omitió */
        public UUID row(Map<?, ?> source) {
            UUID archivedId = uuid(source.get("id"));
            Map<String, Column> cols = columnsOf(table);
            if (cols.isEmpty()) {
                // Tabla dinámica que la restauración creará: en simulación todavía no existe
                UUID id = archivedId != null ? archivedId : UUID.randomUUID();
                created++;
                ctx.ids().put(key, archivedId, id);
                ctx.ids().markCreated(id);
                return id;
            }

            Map<String, String> values = new LinkedHashMap<>();
            Map<String, UUID> links = new LinkedHashMap<>();
            for (Map.Entry<String, Column> col : cols.entrySet()) {
                String name = col.getKey();
                if (name.equals("id") || name.equals("version") || name.equals("updated_at") || !source.containsKey(name)) {
                    continue;
                }
                Object raw = source.get(name);
                String value = text(raw);
                Reference ref = references.get(name);
                if (ref != null && raw != null) {
                    UUID target = resolve(ref, uuid(raw));
                    if (target == null) target = ref.fallback();
                    if (target == null) {
                        if (!ref.optional() || col.getValue().required()) {
                            skip("Filas de " + table + " omitidas: lo que indica " + name + " no existe en esta instancia");
                            return null;
                        }
                        warn("Referencias " + table + "." + name + " vaciadas: no existen en esta instancia");
                    }
                    value = text(target);
                } else if (laterReferences.containsKey(name)) {
                    UUID linked = uuid(raw);
                    if (linked != null) links.put(name, linked);
                    continue;
                } else if (raw instanceof String) {
                    value = ctx.ids().rewrite(value);
                }
                if (value == null && col.getValue().required()) {
                    continue;   // vale el valor por defecto de la columna
                }
                values.put(name, value);
            }
            if (cols.containsKey("instance_id")) {
                values.put("instance_id", ctx.instanceId().toString());
            }

            boolean idTaken = false;
            UUID id = null;
            UUID archivedElsewhere = null;
            if (archivedId != null) {
                String currentOwner = ownerOf(archivedId);
                idTaken = currentOwner != null;
                if (idTaken && currentOwner.equals(values.get(owner))) {
                    id = archivedId;
                } else if (idTaken) {
                    // Es de otra instancia: un id derivado, para que repetir la restauración no duplique la fila
                    archivedElsewhere = UUID.nameUUIDFromBytes(
                            (ctx.instanceId() + ":" + table + ":" + archivedId).getBytes(StandardCharsets.UTF_8));
                    if (values.get(owner) != null && values.get(owner).equals(ownerOf(archivedElsewhere))) {
                        id = archivedElsewhere;
                    }
                }
            }
            UUID sameKey = findByNaturalKey(cols, values);
            if (id != null && sameKey != null && !sameKey.equals(id)) {
                skip("Filas de " + table + " omitidas: otra fila usa ahora su misma clave (" + String.join(", ", naturalKey) + ")");
                ctx.ids().put(key, archivedId, id);
                return null;
            }
            if (id == null) id = sameKey;

            if (id != null) {
                ctx.ids().put(key, archivedId, id);
                if (createOnly) {
                    skipped++;
                    return id;
                }
                updated++;
                update(cols, values, id);
            } else {
                id = idTaken ? archivedElsewhere : archivedId != null ? archivedId : UUID.randomUUID();
                ctx.ids().put(key, archivedId, id);
                created++;
                ctx.ids().markCreated(id);
                insert(cols, values, id);
            }
            for (Map.Entry<String, UUID> link : links.entrySet()) {
                pendingLinks.add(new Object[]{link.getKey(), id, link.getValue()});
            }
            return id;
        }

        private String ownerOf(UUID id) {
            List<String> owners = jdbc.queryForList(
                    "SELECT COALESCE(" + owner + "::text, '') FROM " + table + " WHERE id = ?", String.class, id);
            return owners.isEmpty() ? null : owners.getFirst();
        }

        /** Enlaza las referencias declaradas con {@link #laterReference}. */
        public void finish() {
            for (Object[] link : pendingLinks) {
                UUID target = resolve(laterReferences.get((String) link[0]), (UUID) link[2]);
                if (target == null) {
                    warn("Referencias " + table + "." + link[0] + " vaciadas: no existen en esta instancia");
                } else if (!ctx.dryRun()) {
                    jdbc.update("UPDATE " + table + " SET " + quote((String) link[0]) + " = ? WHERE id = ?", target, link[1]);
                }
            }
            pendingLinks.clear();
        }

        private UUID findByNaturalKey(Map<String, Column> cols, Map<String, String> values) {
            if (naturalKey.isEmpty()) return null;
            StringBuilder where = new StringBuilder();
            List<Object> args = new ArrayList<>();
            Set<String> match = new LinkedHashSet<>(naturalKey);
            match.add(owner);
            for (String col : match) {
                where.append(where.isEmpty() ? "" : " AND ").append(quote(col));
                String value = values.get(col);
                if (value == null) {
                    where.append(" IS NULL");
                } else {
                    where.append(" = ").append(cast(cols.get(col)));
                    args.add(value);
                }
            }
            List<UUID> found = jdbc.queryForList(
                    "SELECT id FROM " + table + " WHERE " + where + " LIMIT 1", UUID.class, args.toArray());
            return found.isEmpty() ? null : found.getFirst();
        }

        private void update(Map<String, Column> cols, Map<String, String> values, UUID id) {
            if (ctx.dryRun()) return;
            List<String> sets = new ArrayList<>();
            List<Object> args = new ArrayList<>();
            values.forEach((name, value) -> {
                if (insertOnly.contains(name) || name.equals("instance_id")) return;
                sets.add(quote(name) + " = " + cast(cols.get(name)));
                args.add(value);
            });
            if (sets.isEmpty()) return;
            if (cols.containsKey("updated_at")) sets.add("updated_at = CURRENT_TIMESTAMP");
            if (cols.containsKey("version")) sets.add("version = version + 1");
            args.add(id);
            jdbc.update("UPDATE " + table + " SET " + String.join(", ", sets) + " WHERE id = ?", args.toArray());
        }

        private void insert(Map<String, Column> cols, Map<String, String> values, UUID id) {
            if (ctx.dryRun()) return;
            List<String> names = new ArrayList<>(List.of("id"));
            List<String> marks = new ArrayList<>(List.of("?"));
            List<Object> args = new ArrayList<>(List.of(id));
            values.forEach((name, value) -> {
                names.add(quote(name));
                marks.add(cast(cols.get(name)));
                args.add(value);
            });
            jdbc.update("INSERT INTO " + table + " (" + String.join(", ", names) + ") VALUES ("
                    + String.join(", ", marks) + ")", args.toArray());
        }

        private String cast(Column column) {
            // Las fechas se exportan en UTC: sin zona en la columna, hay que volver a la hora local de la base
            return column.type().equals("timestamp without time zone")
                    ? "CAST(CAST(? AS timestamp with time zone) AS timestamp)" : "CAST(? AS " + column.type() + ")";
        }

        /** Los nombres salen del catálogo de PostgreSQL, nunca del archivo. */
        private String quote(String column) {
            return "\"" + column.replace("\"", "\"\"") + "\"";
        }
    }
}
