package io.blocktics.platform.security;

/**
 * Contrato para registrar y desregistrar contribuciones de permisos en caliente (ADR-0061).
 *
 * Implementado por {@code PermissionRegistry} en {@code module-permissions}.
 */
public interface DynamicPermissionRegistrar {

    /**
     * Registra y sincroniza los permisos aportados por un módulo cargado en caliente.
     */
    void registerContribution(String ownerId, PermissionContribution contribution);

    /**
     * Desasocia las contribuciones en memoria de un módulo descargado (sin borrar permisos en BD).
     */
    void unregisterByOwner(String ownerId);
}
