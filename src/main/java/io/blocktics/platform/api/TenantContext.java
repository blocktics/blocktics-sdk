package io.blocktics.platform.api;

import java.util.UUID;

/**
 * Contexto del tenant (instancia) del request actual.
 * Obtenido vía PlatformAPI.currentTenant().
 *
 * REGLA: Toda consulta a DB debe estar scoped a instanceId.
 */
public record TenantContext(
        UUID instanceId,
        String instanceDomain,
        UUID organizationId   // puede ser null si no hay org activa en el request
) {}
