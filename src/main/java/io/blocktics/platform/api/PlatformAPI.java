package io.blocktics.platform.api;

import io.blocktics.platform.event.DomainEvent;

/**
 * API pública del platform. Contrato estable — cambios son breaking.
 *
 * Toda app y módulo debe depender de esta interfaz, nunca de beans internos
 * de otros módulos directamente.
 *
 * REGLA: No usar @Autowired de beans de otro módulo — usar PlatformAPI.
 */
public interface PlatformAPI {

    /**
     * Usuario autenticado en el request actual.
     * @throws IllegalStateException si se llama fuera de un request HTTP
     */
    UserContext currentUser();

    /**
     * Contexto del tenant (instancia) del request actual.
     * Toda consulta a DB debe estar scoped a este tenant.
     * @throws IllegalStateException si se llama fuera de un request HTTP
     */
    TenantContext currentTenant();

    /**
     * Verifica si el usuario actual tiene el permiso indicado.
     * @param permission formato "app:resource:action", ej: "cms:content:write"
     */
    boolean hasPermission(String permission);

    /**
     * Publica un evento de dominio al event bus interno (Spring ApplicationEvents).
     * Los suscriptores (@EventListener) son notificados en el mismo thread por defecto.
     * Usar @Async en el listener para notificación asíncrona.
     */
    void publishEvent(DomainEvent event);

    /**
     * Obtiene un valor de configuración del tenant actual.
     * Las apps prefijan sus claves con su nombre: "cms.max-content-versions"
     * @param key  clave de configuración
     * @param type tipo esperado del valor
     */
    <T> T getConfig(String key, Class<T> type);

    /**
     * Verifica si una app está habilitada (status = ENABLED) para el tenant actual.
     * Usar en guards de controllers, nav filtering y feature flags entre apps.
     *
     * @param appName nombre de la app según AppDescriptor.name(), ej: "cms"
     * @return true si la app está instalada y habilitada para la instancia actual
     */
    boolean isAppEnabled(String appName);
}
