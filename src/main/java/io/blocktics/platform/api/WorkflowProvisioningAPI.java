package io.blocktics.platform.api;

import java.util.List;
import java.util.UUID;

/**
 * Contrato de plataforma para aprovisionar Flujos de Trabajo de forma declarativa (p. ej. desde
 * {@code workflows.json} de un Site Initializer) sin que la app que lo consume dependa de
 * {@code app-workflows}.
 *
 * <p>Idempotente: crea el flujo solo si no existe otro con el mismo {@code slug} en la instancia.
 * Nunca modifica un flujo existente (puede haber sido editado en el Workflow Studio).</p>
 */
public interface WorkflowProvisioningAPI {

    /**
     * Paso de un flujo. {@code schemaData} y {@code transitionsJson} son JSON serializado con el
     * mismo formato que guarda el Workflow Studio (p. ej. {@code objectBinding}, {@code setValues},
     * {@code fields}; {@code onSuccess}).
     *
     * @param stepType {@code SCREEN_FORM} (por defecto), {@code SCREEN_DOCUMENT_UPLOAD},
     *                 {@code SCREEN_MESSAGE}, {@code ACTION_LOGIC} o {@code GATE_APPROVAL}
     */
    record StepSpec(String stepKey,
                    String title,
                    String stepType,
                    Integer orderIndex,
                    String schemaData,
                    String transitionsJson) {}

    /**
     * Definición declarativa de un flujo.
     *
     * @param status       {@code PUBLISHED} (por defecto) o {@code DRAFT}
     * @param settingsJson JSON serializado, p. ej. {@code {"accessPolicy":"PUBLIC","objectCode":"pedido"}}
     */
    record WorkflowSpec(String slug,
                        String code,
                        String name,
                        String description,
                        String category,
                        String status,
                        String settingsJson,
                        List<StepSpec> steps) {}

    /**
     * Crea el flujo si falta.
     *
     * @return {@code true} si se creó; {@code false} si ya existía
     */
    boolean ensureWorkflow(UUID instanceId, UUID siteId, WorkflowSpec spec);
}
