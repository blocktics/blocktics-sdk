package io.blocktics.platform.event;

/**
 * Evento interno del núcleo: terminó la carga de los módulos de {@code plugins/enabled} al arrancar. Sus apps y permisos
 * ya están registrados.
 */
public record PluginsLoadedEvent() {
}
