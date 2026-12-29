package io.blocktics.platform.event;

import java.util.List;
import java.util.UUID;

/**
 * Evento de dominio publicado cuando una instancia completa su proceso de inicialización
 * (tanto vía wizard {@code /setup} como vía provisión headless).
 */
public class InstanceInitializedEvent extends DomainEvent {

    private final String domain;
    private final String siteName;
    private final String blueprintId;
    private final List<String> executedHandlers;

    public InstanceInitializedEvent(UUID instanceId,
                                    String domain,
                                    String siteName,
                                    String blueprintId,
                                    List<String> executedHandlers) {
        super(instanceId);
        this.domain = domain;
        this.siteName = siteName;
        this.blueprintId = blueprintId;
        this.executedHandlers = executedHandlers != null ? List.copyOf(executedHandlers) : List.of();
    }

    public String domain() { return domain; }
    public String siteName() { return siteName; }
    public String blueprintId() { return blueprintId; }
    public List<String> executedHandlers() { return executedHandlers; }
}
