package plugins.ejemplo.api;

import java.util.List;
import java.util.UUID;

/** Lo que los demás módulos pueden pedir. Lo implementa ejemplo-service. */
public interface EjemploService {

    List<EjemploItem> latest(UUID instanceId, int limit);

    /** @throws IllegalArgumentException si el título no es válido; el mensaje se puede mostrar */
    void add(UUID instanceId, String title);

    void delete(UUID instanceId, UUID id);
}
