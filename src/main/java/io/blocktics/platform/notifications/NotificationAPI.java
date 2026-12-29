package io.blocktics.platform.notifications;

import java.util.List;
import java.util.UUID;

/**
 * Contrato de plataforma para envío de notificaciones (in-app y correo electrónico)
 * sin acoplar las apps consumidoras al plugin {@code module-notifications}.
 *
 * <p>Las apps deben inyectar esta interfaz como dependencia opcional ({@code ObjectProvider<NotificationAPI>}
 * o {@code @Autowired(required = false)}) para operar con gracia cuando el plugin no esté instalado.</p>
 */
public interface NotificationAPI {

    /**
     * Persiste y despacha una notificación por los canales solicitados (respetando preferencias del usuario).
     *
     * @return identificador de la notificación creada
     */
    UUID send(NotificationRequest request);

    /**
     * Despacha un lote de notificaciones.
     *
     * @return identificadores creados en el mismo orden
     */
    default List<UUID> sendBulk(List<NotificationRequest> requests) {
        if (requests == null || requests.isEmpty()) {
            return List.of();
        }
        return requests.stream().map(this::send).toList();
    }

    /**
     * Cuenta notificaciones in-app no leídas del usuario en la instancia indicada.
     */
    long countUnread(UUID instanceId, UUID userId);
}
