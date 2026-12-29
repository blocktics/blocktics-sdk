package io.blocktics.platform.security;

import java.util.List;

/**
 * Aporte de permisos de un módulo o app (ADR-0057).
 *
 * <p>Cualquier módulo publica uno o más beans de este tipo. Al arrancar, el registro de permisos
 * crea los que faltan y actualiza su etiqueta, grupo, descripción y alcance. Nunca borra: un permiso
 * que ya nadie declara queda obsoleto y deja de ofrecerse en el gestor de roles.</p>
 *
 * <pre>{@code
 * @Component
 * class TablerosPermissions implements PermissionContribution {
 *     public List<PermissionDefinition> permissions() {
 *         return List.of(PermissionDefinition.instance(
 *             "dashboards:boards:manage", "Tableros", "Configurar tableros", null));
 *     }
 * }
 * }</pre>
 */
public interface PermissionContribution {

    List<PermissionDefinition> permissions();
}
