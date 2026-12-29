package io.blocktics.platform.widget;

import java.util.List;
import java.util.Map;

/**
 * Definición declarativa de un widget de página CMS (nativo o aportado por un módulo/app/plugin).
 * Incluye su plantilla de visualización por defecto, campos configurables tipados y variables disponibles.
 */
public record PageWidgetDefinition(
        String code,
        String name,
        String category,
        String description,
        String icon,
        List<String> recommendedZones,
        Map<String, Object> defaultConfig,
        List<ConfigField> configSchema,
        List<String> availableVariables,
        String defaultTemplate
) {
    public record ConfigField(
            String key,
            String label,
            String type,       // "text", "textarea", "boolean", "select", "number", "object-select", "workflow-select", "menu-select", "page-select", "structure-select"
            String placeholder,
            List<String> options
    ) {
        public static ConfigField text(String key, String label, String placeholder) {
            return new ConfigField(key, label, "text", placeholder, List.of());
        }

        public static ConfigField textarea(String key, String label, String placeholder) {
            return new ConfigField(key, label, "textarea", placeholder, List.of());
        }

        public static ConfigField bool(String key, String label) {
            return new ConfigField(key, label, "boolean", "", List.of());
        }

        public static ConfigField number(String key, String label, String placeholder) {
            return new ConfigField(key, label, "number", placeholder, List.of());
        }

        public static ConfigField select(String key, String label, List<String> options) {
            return new ConfigField(key, label, "select", "", options);
        }

        public static ConfigField objectSelect(String key, String label, String placeholder) {
            return new ConfigField(key, label, "object-select", placeholder, List.of());
        }

        public static ConfigField workflowSelect(String key, String label, String placeholder) {
            return new ConfigField(key, label, "workflow-select", placeholder, List.of());
        }

        public static ConfigField menuSelect(String key, String label, String placeholder) {
            return new ConfigField(key, label, "menu-select", placeholder, List.of());
        }

        public static ConfigField pageSelect(String key, String label, String placeholder) {
            return new ConfigField(key, label, "page-select", placeholder, List.of());
        }

        public static ConfigField structureSelect(String key, String label, String placeholder) {
            return new ConfigField(key, label, "structure-select", placeholder, List.of());
        }
    }
}
