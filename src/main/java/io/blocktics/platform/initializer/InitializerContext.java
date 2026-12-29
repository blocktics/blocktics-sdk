package io.blocktics.platform.initializer;

import java.nio.file.Path;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/**
 * Contexto inmutable pasado a cada {@link SiteInitializerHandler} durante la
 * inicialización de una instancia (tanto en wizard {@code /setup} como en modo headless).
 *
 * REGLA: Todo dato persistido por un handler debe quedar scoped a {@code instanceId}.
 */
public record InitializerContext(
        UUID instanceId,
        String domain,
        String siteName,
        String locale,
        String timezone,
        String blueprintId,
        boolean loadDemoData,
        Path initializerDir,
        Map<String, Object> attributes,
        String siteKey
) {

    public InitializerContext {
        Objects.requireNonNull(instanceId, "instanceId must not be null");
        Objects.requireNonNull(domain, "domain must not be null");
        Objects.requireNonNull(siteName, "siteName must not be null");
        locale = (locale == null || locale.isBlank()) ? "es-CO" : locale;
        timezone = (timezone == null || timezone.isBlank()) ? "America/Bogota" : timezone;
        attributes = (attributes == null) ? Map.of() : Map.copyOf(attributes);
        siteKey = (siteKey == null || siteKey.isBlank()) ? null : siteKey.trim();
    }

    /** Contexto de un initializer de un solo sitio (sin {@code siteKey}). */
    public InitializerContext(UUID instanceId, String domain, String siteName, String locale, String timezone,
                              String blueprintId, boolean loadDemoData, Path initializerDir,
                              Map<String, Object> attributes) {
        this(instanceId, domain, siteName, locale, timezone, blueprintId, loadDemoData, initializerDir, attributes, null);
    }

    /**
     * Copia del contexto para un sitio de un initializer multi-sitio: {@code initializerDir} pasa a ser la
     * carpeta del sitio y {@code siteKey} su nombre (ver {@link InitializerSites}).
     */
    public InitializerContext forSite(String key, Path siteDir) {
        return new InitializerContext(instanceId, domain, siteName, locale, timezone, blueprintId, loadDemoData,
                siteDir, attributes, key);
    }

    /**
     * Resuelve una ruta relativa dentro del directorio externo del initializer
     * (por ejemplo {@code /app/initializer/pages.json}), si está configurado.
     */
    public Optional<Path> resolveResource(String relativePath) {
        if (initializerDir == null || relativePath == null || relativePath.isBlank()) {
            return Optional.empty();
        }
        Path normalizedBase = initializerDir.toAbsolutePath().normalize();
        Path resolved = normalizedBase.resolve(relativePath).normalize();
        if (!resolved.startsWith(normalizedBase)) {
            throw new IllegalArgumentException("Ruta fuera de initializerDir: " + relativePath);
        }
        return Optional.of(resolved);
    }

    /** Lee un atributo tipado del contexto o retorna {@code null} si no existe. */
    public <T> T attribute(String key, Class<T> type) {
        Object value = attributes.get(key);
        if (value == null) {
            return null;
        }
        return type.cast(value);
    }

    /** Lee un atributo tipado con valor por defecto. */
    public <T> T attribute(String key, Class<T> type, T defaultValue) {
        T value = attribute(key, type);
        return value != null ? value : defaultValue;
    }
}
