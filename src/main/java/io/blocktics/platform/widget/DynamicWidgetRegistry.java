package io.blocktics.platform.widget;

/**
 * Contrato para registro y desregistro dinámico de {@link PageWidgetProvider} en caliente (ADR-0061).
 *
 * Implementado por {@code PageWidgetCatalog} en {@code app-cms} e invocado por
 * {@code module-lifecycle} al cargar o descargar módulos {@code widget-web}.
 */
public interface DynamicWidgetRegistry {

    /**
     * Registra un proveedor de widgets asociado a un módulo propietario.
     */
    void registerProvider(String ownerId, PageWidgetProvider provider);

    /**
     * Elimina todos los widgets registrados por un módulo propietario (hot-unload).
     */
    void unregisterByOwner(String ownerId);
}
