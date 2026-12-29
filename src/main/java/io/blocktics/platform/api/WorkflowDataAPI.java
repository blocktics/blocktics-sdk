package io.blocktics.platform.api;

import java.util.List;
import java.util.Optional;

/**
 * Contrato de plataforma para descubrir flujos de trabajo publicados desde cualquier módulo o app
 * (ej. Page Builder de {@code app-cms} o vistas de Objetos Dinámicos) sin acoplamiento directo con {@code app-workflows}.
 */
public interface WorkflowDataAPI {

    record WorkflowSummary(
            String slug,
            String name,
            String description,
            String category,
            String accessPolicy
    ) {}

    List<WorkflowSummary> listPublishedWorkflows();

    Optional<WorkflowSummary> findPublishedWorkflow(String slug);
}
