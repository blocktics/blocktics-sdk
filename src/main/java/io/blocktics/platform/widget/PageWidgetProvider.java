package io.blocktics.platform.widget;

import java.util.List;
import java.util.Map;

/**
 * SPI de plataforma para que cualquier módulo, app o plugin aporte widgets de página CMS
 * y construya su contexto de datos sin acoplarse al núcleo de {@code app-cms}.
 *
 * <p>Regla arquitectónica (ADR-0055): solo usar para piezas de infraestructura, consultas dinámicas
 * o montaje de micro-aplicaciones. Todo contenido editorial debe resolverse con Estructura + Plantilla.</p>
 */
public interface PageWidgetProvider {

    /**
     * Orden de aparición en el catálogo (menor = primero).
     */
    default int order() {
        return 100;
    }

    /**
     * Indica si los widgets provistos son legacy (ocultos en el selector de nuevos widgets,
     * conservados solo para retrocompatibilidad de páginas existentes).
     */
    default boolean isLegacy() {
        return false;
    }

    /**
     * Definiciones de widgets que aporta este proveedor.
     */
    List<PageWidgetDefinition> definitions();

    /**
     * Permite normalizar o derivar banderas auxiliares sobre la configuración fusionada del widget.
     */
    default void enrichConfig(String widgetCode, Map<String, Object> mergedConfig) {
    }

    /**
     * Enriquece el contexto de variables que se pasa al motor de plantillas al renderizar el widget.
     */
    default void enrichContext(String widgetCode,
                               PageWidgetRenderContext renderContext,
                               Map<String, Object> templateContext) {
    }
}
