package io.blocktics.platform.app;

import java.util.Collections;
import java.util.List;

/**
 * Contrato que toda app instalable debe implementar.
 *
 * El AppRegistry descubre implementaciones de esta interfaz vía Spring beans (@Component).
 * Una app es una funcionalidad de negocio instalable por tenant — diferente de un módulo
 * de plataforma que siempre está activo.
 *
 * REGLA: Anotar la implementación con @Component para que Spring la registre.
 * REGLA: No crear @SpringBootApplication fuera de platform/blocktics-core.
 */
public interface PlatformApp {

    /**
     * Metadatos de la app: nombre técnico, versión, descripción legible.
     * El nombre técnico es el identificador único — ej: "cms", "blog", "catalog".
     */
    AppDescriptor descriptor();

    /**
     * Prefijos de URL que esta app declara.
     * El platform registra estas rutas y las asocia a la app.
     */
    List<RouteDefinition> routes();

    /**
     * Permisos que esta app expone al sistema de autorización.
     * Ej: Permission.of("cms:content:read"), Permission.of("cms:content:write")
     */
    List<Permission> permissions();

    /**
     * Ejecutado una sola vez cuando la app se instala por primera vez en un tenant.
     * Usar para: migraciones de schema propias (Flyway), seeds de datos iniciales.
     */
    void onInstall(AppContext ctx);

    /**
     * Ejecutado cada vez que la app se habilita (arranque del sistema o habilitación manual).
     * Usar para: registrar beans dinámicos. La mayoría de las apps deja este método vacío.
     */
    default void onEnable() {}

    /**
     * Ejecutado cuando la app se deshabilita.
     * Usar para: limpiar recursos, desregistrar beans dinámicos.
     */
    default void onDisable() {}

    /**
     * Entradas de navegación que esta app contribuye al shell de administración.
     * El layout maestro Thymeleaf usa estas entradas para construir el menú lateral.
     * Retornar lista vacía si la app no tiene UI de administración.
     */
    default List<NavContribution> navigation() {
        return Collections.emptyList();
    }

    /**
     * Contribuciones de esta app a los slots de UI del layout del core.
     * Por defecto retorna lista vacía — implementar solo si la app aporta widgets.
     *
     * Slots predefinidos: "dashboard.widgets", "admin.sidebar.bottom", "user.profile.tabs".
     */
    default List<SlotContribution> widgets() {
        return List.of();
    }

    /**
     * Hook llamado al desinstalar la app para una instancia.
     * Implementar soft-delete: marcar datos como inactivos/archivados, NO borrar.
     * El contrato de soft-delete garantiza que los datos pueden recuperarse
     * si la app se reinstala.
     *
     * @param ctx contexto con acceso al datasource y config de la instalación
     */
    default void onUninstall(AppContext ctx) {
        // Por defecto no hace nada — los datos quedan intactos
    }
}
