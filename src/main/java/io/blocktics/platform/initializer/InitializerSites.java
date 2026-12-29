package io.blocktics.platform.initializer;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;

/**
 * Resuelve los sitios declarados en el directorio de un initializer de workspace.
 *
 * Dos formatos:
 * <ul>
 *   <li><b>Un sitio</b> (compatibilidad): {@code site.json} en la raíz del directorio.
 *       {@link #discover} devuelve una lista vacía y los handlers usan la raíz.</li>
 *   <li><b>Multi-sitio</b>: sin {@code site.json} en la raíz y una subcarpeta por sitio, cada una con su
 *       {@code site.json}. El orden lo da la lista {@code sites} del {@code manifest.json} raíz; las
 *       subcarpetas no listadas se agregan después en orden alfabético. Lo compartido (objetos, flujos,
 *       estructuras, plantillas) se declara en el primer sitio, que se aplica antes que los demás.</li>
 * </ul>
 */
public final class InitializerSites {

    public static final String SITE_FILE = "site.json";

    /** Un sitio del initializer: {@code key} es el nombre de su carpeta. */
    public record SiteDir(String key, Path dir) {}

    private InitializerSites() {}

    /** {@code true} si el directorio usa el formato de un solo sitio ({@code site.json} en la raíz). */
    public static boolean isSingleSite(Path root) {
        return root != null && Files.isRegularFile(root.resolve(SITE_FILE));
    }

    /**
     * Devuelve los sitios en orden de aplicación, o una lista vacía si {@code root} es {@code null},
     * no existe o usa el formato de un solo sitio.
     *
     * @param order nombres de carpeta en el orden deseado (lista {@code sites} del manifest); puede ser vacía
     * @throws IllegalStateException si {@code order} nombra una carpeta sin {@code site.json}
     */
    public static List<SiteDir> discover(Path root, List<String> order) {
        if (root == null || !Files.isDirectory(root) || isSingleSite(root)) {
            return List.of();
        }
        Path base = root.toAbsolutePath().normalize();
        Set<String> keys = new LinkedHashSet<>();
        if (order != null) {
            for (String raw : order) {
                if (raw == null || raw.isBlank()) continue;
                String key = raw.trim();
                Path dir = base.resolve(key).normalize();
                if (!dir.startsWith(base) || dir.equals(base) || !Files.isRegularFile(dir.resolve(SITE_FILE))) {
                    throw new IllegalStateException("manifest.json 'sites': la carpeta '" + key
                            + "' no existe dentro del initializer o no tiene " + SITE_FILE);
                }
                keys.add(base.relativize(dir).toString().replace('\\', '/'));
            }
        }
        List<String> rest = new ArrayList<>();
        try (Stream<Path> children = Files.list(base)) {
            children.filter(Files::isDirectory)
                    .filter(d -> Files.isRegularFile(d.resolve(SITE_FILE)))
                    .map(d -> d.getFileName().toString())
                    .filter(k -> !keys.contains(k))
                    .sorted()
                    .forEach(rest::add);
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo listar " + base + ": " + e.getMessage(), e);
        }
        keys.addAll(rest);
        return keys.stream().map(k -> new SiteDir(k, base.resolve(k))).toList();
    }
}
