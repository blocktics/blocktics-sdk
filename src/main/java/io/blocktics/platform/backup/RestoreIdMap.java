package io.blocktics.platform.backup;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Correspondencia entre los identificadores del respaldo y los de la instancia destino, compartida por todos los
 * módulos durante una restauración. Casi siempre coinciden; cambian al restaurar en otra instancia.
 */
public final class RestoreIdMap {

    private static final Pattern UUID_TEXT =
            Pattern.compile("[0-9a-fA-F]{8}(?:-[0-9a-fA-F]{4}){3}-[0-9a-fA-F]{12}");

    private final Map<String, Map<UUID, UUID>> byTable = new HashMap<>();
    private final Map<UUID, UUID> changed = new HashMap<>();
    private final Set<UUID> created = new HashSet<>();

    public void put(String table, UUID archived, UUID restored) {
        if (archived == null || restored == null) return;
        byTable.computeIfAbsent(table, k -> new HashMap<>()).put(archived, restored);
        if (!archived.equals(restored)) {
            changed.put(archived, restored);
        }
    }

    /** Identificador en la instancia destino, o {@code null} si esa fila no se ha restaurado. */
    public UUID find(String table, UUID archived) {
        return byTable.getOrDefault(table, Map.of()).get(archived);
    }

    public void markCreated(UUID restored) {
        created.add(restored);
    }

    /** {@code true} si la fila no existía y la creó esta restauración. */
    public boolean wasCreated(UUID restored) {
        return created.contains(restored);
    }

    /** Sustituye dentro de un texto (JSON, HTML, URL…) los identificadores que cambiaron. */
    public String rewrite(String text) {
        if (text == null || changed.isEmpty() || text.length() < 36) return text;
        Matcher matcher = UUID_TEXT.matcher(text);
        StringBuilder out = new StringBuilder();
        while (matcher.find()) {
            UUID restored = changed.get(UUID.fromString(matcher.group()));
            matcher.appendReplacement(out, restored != null ? restored.toString() : matcher.group());
        }
        return matcher.appendTail(out).toString();
    }
}
