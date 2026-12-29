package io.blocktics.platform.i18n;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Properties;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Textos de un módulo o plugin por idioma (PLUGIN_STANDARD §6, capa 1): lee
 * {@code messages/<moduleId>_<lang>.properties} del classpath del plugin, con el idioma por defecto como base, y
 * aplica encima los overrides del panel ({@link MessageOverrideService}).
 *
 * <pre>{@code
 * Map<String, String> msg = ModuleMessages.resolve(getClass().getClassLoader(), "feedback", "es-CO", "es",
 *         overrides, instanceId, siteId);
 * }</pre>
 */
public final class ModuleMessages {

    private static final Map<String, Map<String, String>> CACHE = new ConcurrentHashMap<>();

    private ModuleMessages() {
    }

    /** Idioma base de un locale ({@code es-CO → es}, {@code pt_BR → pt}); {@code fallback} si viene vacío. */
    public static String language(String locale, String fallback) {
        if (locale == null || locale.isBlank()) return fallback;
        String lang = Locale.forLanguageTag(locale.trim().replace('_', '-')).getLanguage();
        return lang.isBlank() ? fallback : lang;
    }

    /**
     * Textos del módulo en el idioma de {@code locale}: primero el archivo del idioma por defecto
     * ({@code defaultLang}) y encima el del idioma pedido, así las claves sin traducir no quedan vacías.
     */
    public static Map<String, String> load(ClassLoader classLoader, String moduleId, String locale, String defaultLang) {
        String lang = language(locale, defaultLang);
        Map<String, String> merged = new LinkedHashMap<>(bundle(classLoader, moduleId, defaultLang));
        if (!lang.equals(defaultLang)) merged.putAll(bundle(classLoader, moduleId, lang));
        return merged;
    }

    /**
     * {@link #load} más los overrides del panel (idioma base y luego locale exacto). Sin {@code overrides} o sin
     * instancia devuelve solo los textos del archivo.
     */
    public static Map<String, String> resolve(ClassLoader classLoader, String moduleId, String locale, String defaultLang,
                                              MessageOverrideService overrides, UUID instanceId, UUID siteId) {
        Map<String, String> msg = load(classLoader, moduleId, locale, defaultLang);
        if (overrides == null || instanceId == null) return msg;
        String lang = language(locale, defaultLang);
        try {
            msg.putAll(overrides.listOverrides(moduleId, lang, instanceId, siteId));
            if (locale != null && !locale.isBlank() && !locale.trim().equalsIgnoreCase(lang)) {
                msg.putAll(overrides.listOverrides(moduleId, locale.trim(), instanceId, siteId));
            }
        } catch (RuntimeException ignored) {
            // Sin overrides disponibles: se usan los textos del archivo.
        }
        return msg;
    }

    private static Map<String, String> bundle(ClassLoader classLoader, String moduleId, String lang) {
        String path = "messages/" + moduleId + "_" + lang + ".properties";
        ClassLoader cl = classLoader != null ? classLoader : ModuleMessages.class.getClassLoader();
        return CACHE.computeIfAbsent(System.identityHashCode(cl) + ":" + path, k -> {
            Properties props = new Properties();
            try (InputStream in = cl.getResourceAsStream(path)) {
                if (in != null) props.load(new InputStreamReader(in, StandardCharsets.UTF_8));
            } catch (IOException ignored) {
                // Archivo ilegible: se trata como ausente.
            }
            Map<String, String> map = new LinkedHashMap<>();
            for (String name : props.stringPropertyNames()) map.put(name, props.getProperty(name));
            return Collections.unmodifiableMap(map);
        });
    }
}
