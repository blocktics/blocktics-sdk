package io.blocktics.platform.plugin;

import java.util.List;

/**
 * Manifiesto declarativo de un plugin o módulo de BlockTics ({@code META-INF/blocktics/plugin.json}).
 *
 * Permite validar compatibilidad con {@code blocktics-core}, el tipo de módulo (ADR-0061),
 * dependencias semver entre módulos, la clase {@code @Configuration} a cargar en el sub-contexto
 * Spring hijo y requisitos de infraestructura antes de activar el JAR en caliente.
 */
public record PluginManifest(
    String id,
    String name,
    String version,
    String coreVersionRange,
    String category,
    String vendor,
    String description,
    String tablePrefix,
    List<String> requires,
    List<String> permissions,
    List<String> infraRequirements,
    String moduleType,
    String configClass
) {
    /** Ruta estándar dentro del JAR del plugin. */
    public static final String MANIFEST_RESOURCE_PATH = "META-INF/blocktics/plugin.json";

    public PluginManifest {
        requires = requires == null ? List.of() : List.copyOf(requires);
        permissions = permissions == null ? List.of() : List.copyOf(permissions);
        infraRequirements = infraRequirements == null ? List.of() : List.copyOf(infraRequirements);
    }

    /**
     * Constructor de compatibilidad hacia atrás para manifiestos anteriores a ADR-0061.
     */
    public PluginManifest(
        String id,
        String name,
        String version,
        String coreVersionRange,
        String category,
        String vendor,
        String description,
        String tablePrefix,
        List<String> requires,
        List<String> permissions,
        List<String> infraRequirements
    ) {
        this(id, name, version, coreVersionRange, category, vendor, description,
             tablePrefix, requires, permissions, infraRequirements, null, null);
    }

    /**
     * Tipo de módulo resuelto según ADR-0061 (por defecto {@link PluginModuleType#LEGACY_APP}).
     */
    public PluginModuleType resolvedModuleType() {
        return PluginModuleType.fromCode(moduleType);
    }
}
