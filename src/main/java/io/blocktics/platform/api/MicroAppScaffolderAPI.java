package io.blocktics.platform.api;

import java.util.UUID;

/**
 * Contrato de plataforma para generar automáticamente los flujos base ({@code CREATE} y {@code UPDATE})
 * de una Micro-Aplicación a partir de un Objeto Dinámico publicado (ADR-0055).
 */
public interface MicroAppScaffolderAPI {

    record WorkflowScaffoldResult(
            String createWorkflowSlug,
            String manageWorkflowSlug,
            boolean createdCreateWorkflow,
            boolean createdManageWorkflow
    ) {}

    WorkflowScaffoldResult scaffoldWorkflowsForObject(ObjectDataAPI.ObjectSummary object, UUID siteId);
}
