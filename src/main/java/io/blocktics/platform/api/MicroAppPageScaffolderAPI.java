package io.blocktics.platform.api;

import java.util.Optional;
import java.util.UUID;

/**
 * Contrato de plataforma para generar automáticamente una página CMS de Micro-Aplicación
 * preconfigurada con {@code object-list} conectado a sus flujos de creación y gestión (ADR-0055).
 */
public interface MicroAppPageScaffolderAPI {

    record PageScaffoldResult(
            UUID pageId,
            String pageSlug,
            String publicPath,
            boolean created
    ) {}

    Optional<PageScaffoldResult> scaffoldPageForObject(
            ObjectDataAPI.ObjectSummary object,
            UUID siteId,
            String createWorkflowSlug,
            String manageWorkflowSlug
    );
}
