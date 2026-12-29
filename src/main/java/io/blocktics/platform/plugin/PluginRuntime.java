package io.blocktics.platform.plugin;

import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

/**
 * Contrato de runtime de plugins con soporte de hot-deploy (ADR-0061).
 *
 * Encapsula el motor subyacente (PF4J en la implementación actual) para desacoplar
 * {@code blocktics-core}, {@code module-lifecycle} y los plugins de una librería específica.
 */
public interface PluginRuntime {

    /**
     * Carga e inicia un módulo JAR en caliente.
     *
     * @param jarPath ruta absoluta del JAR del módulo
     * @param reloadIfExists si es {@code true}, descarga primero una versión previa del mismo ID
     * @return descriptor del módulo cargado en runtime
     */
    LoadedPluginModule loadModule(Path jarPath, boolean reloadIfExists);

    /**
     * Detiene, desregistra de todos los registries dinámicos y descarga un módulo por su ID.
     */
    void unloadModule(String moduleId);

    /**
     * Indica si un módulo está cargado y activo en memoria.
     */
    boolean isModuleLoaded(String moduleId);

    /**
     * Retorna el descriptor de un módulo cargado si existe.
     */
    Optional<LoadedPluginModule> findModule(String moduleId);

    /**
     * Lista inmutable de todos los módulos actualmente cargados en el runtime.
     */
    List<LoadedPluginModule> listLoadedModules();

    /**
     * Instantánea inmutable de un módulo cargado en runtime.
     */
    record LoadedPluginModule(
        String id,
        String version,
        PluginModuleType moduleType,
        Path jarPath,
        List<String> requires
    ) {
        public LoadedPluginModule {
            requires = requires == null ? List.of() : List.copyOf(requires);
        }
    }
}
