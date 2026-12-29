package io.blocktics.platform.initializer;

/**
 * SPI extensible para inicializar datos, estructura o configuración de una instancia
 * (estilo Liferay Site Initializer).
 *
 * Cualquier app bundled o extensión en un workspace externo puede registrar beans
 * {@code @Component} que implementen esta interfaz. El módulo {@code module-site-initializer}
 * los descubre automáticamente, los ordena por {@link #order()} y ejecuta aquellos para los
 * cuales {@link #supports(InitializerContext)} retorna {@code true}.
 *
 * Convenciones de orden recomendadas:
 *   - 10..39:  Roles y permisos específicos del negocio
 *   - 40..79:  Estructura base (sitios, páginas, menús, temas)
 *   - 80..149: Datos maestros del dominio (servicios, catálogos, workflows)
 *   - 150+:    Datos de demostración (solo cuando {@code ctx.loadDemoData() == true})
 */
public interface SiteInitializerHandler {

    /**
     * Identificador único y estable del handler, usado para idempotencia y auditoría.
     * Convención: {@code "<app-o-proyecto>:<proposito>"}, ej: {@code "cms:starter-pages"}.
     */
    String id();

    /** Versión semántica del handler para control de re-ejecuciones. */
    default String version() {
        return "1.0.0";
    }

    /** Orden de ejecución ascendente (menor valor se ejecuta primero). */
    default int order() {
        return 100;
    }

    /**
     * {@code true} si el handler aprovisiona un sitio a partir de los archivos de {@code initializerDir}.
     * En un initializer multi-sitio (ver {@link InitializerSites}) se ejecuta una vez por carpeta de sitio,
     * con {@code ctx.initializerDir()} apuntando a esa carpeta y {@code ctx.siteKey()} con su nombre; su
     * ejecución se registra como {@code id() + "@" + siteKey}. Los handlers de instancia ({@code false},
     * por defecto) se ejecutan una sola vez con el directorio raíz.
     */
    default boolean perSite() {
        return false;
    }

    /**
     * Determina si este handler debe ejecutarse para el contexto dado
     * (por blueprint, presencia de archivos en {@code initializerDir} o {@code loadDemoData}).
     */
    default boolean supports(InitializerContext ctx) {
        return true;
    }

    /**
     * Ejecuta la inicialización para la instancia indicada en {@code ctx.instanceId()}.
     * Debe ser idempotente si se vuelve a invocar sobre la misma instancia.
     */
    void initialize(InitializerContext ctx);
}
