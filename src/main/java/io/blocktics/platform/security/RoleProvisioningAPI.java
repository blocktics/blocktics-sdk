package io.blocktics.platform.security;

import java.util.List;
import java.util.UUID;

/**
 * Roles de negocio que trae un workspace en {@code roles.json} (ADR-0057 §8). Lo implementa el módulo de
 * permisos; el initializer lo llama después de objetos, flujos y tableros.
 *
 * <ul>
 *   <li>Crea el rol si falta y, si existe, solo agrega permisos: nunca quita lo que un administrador sumó.</li>
 *   <li>{@code módulo:recurso:*} vale por todas las acciones de ese recurso que existan.</li>
 *   <li>Un rol de sitio solo recibe permisos con alcance SITE. Nunca se conceden los reservados a SUPER_ADMIN,
 *       ni se pueden definir roles con nombre de un rol del sistema.</li>
 * </ul>
 */
public interface RoleProvisioningAPI {

    /**
     * @param name        nombre técnico ({@code ENCARGADO_TIENDA}); se normaliza a mayúsculas
     * @param label       nombre para mostrar (descripción del rol)
     * @param scope       {@code global} o {@code site}
     * @param level       nivel (por debajo de ADMIN); {@code null} = 30
     * @param permissions nombres o comodines {@code módulo:recurso:*}
     */
    record RoleSpec(String name, String label, String scope, Integer level, List<String> permissions) {}

    /**
     * @param created           el rol no existía
     * @param permissionsAdded  permisos agregados en esta ejecución
     * @param skipped           nombres que no existen o no se pueden dar a este rol
     */
    record Result(boolean created, int permissionsAdded, List<String> skipped) {}

    Result ensureRole(UUID instanceId, RoleSpec spec);
}
