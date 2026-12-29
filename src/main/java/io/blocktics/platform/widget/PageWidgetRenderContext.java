package io.blocktics.platform.widget;

import java.util.Map;
import java.util.UUID;

/**
 * Contexto inmutable del renderizado de un widget de página, compartido por {@code app-cms}
 * con cualquier {@link PageWidgetProvider} sin exponer entidades JPA internas del CMS.
 */
public record PageWidgetRenderContext(
        UUID instanceId,
        UUID siteId,
        String siteCode,
        String siteName,
        String siteDescription,
        UUID pageId,
        String pageSlug,
        String pageTitle,
        String pageDescription,
        String pageBasePath,
        boolean authenticated,
        Map<String, Object> config,
        Map<String, String> queryParams
) {
    public String configString(String key, String defaultValue) {
        if (config == null) return defaultValue;
        Object val = config.get(key);
        if (val == null) return defaultValue;
        String s = val.toString().trim();
        return s.isEmpty() ? defaultValue : s;
    }

    public String queryParam(String key) {
        if (queryParams == null || key == null) return "";
        String val = queryParams.get(key);
        return val != null ? val.trim() : "";
    }
}
