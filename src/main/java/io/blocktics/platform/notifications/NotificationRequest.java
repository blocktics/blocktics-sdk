package io.blocktics.platform.notifications;

import java.util.Objects;
import java.util.Set;
import java.util.UUID;

/**
 * Solicitud inmutable para despachar una notificación a un usuario dentro de una instancia.
 *
 * @param instanceId      tenant destino (obligatorio)
 * @param recipientUserId usuario destinatario en {@code module-users} (obligatorio)
 * @param recipientEmail  correo opcional para canal {@link NotificationChannel#EMAIL}
 * @param category        categoría funcional (ej. {@code "academic.enrollment"}, {@code "academic.grade"})
 * @param title           título breve (obligatorio)
 * @param body            mensaje descriptivo (obligatorio)
 * @param actionUrl       URL interna opcional a la que navega el usuario al abrir la notificación
 * @param referenceType   tipo de entidad asociada (ej. {@code "ENROLLMENT"}, {@code "GRADE"})
 * @param referenceId     identificador de la entidad asociada
 * @param priority        prioridad (por defecto {@link NotificationPriority#NORMAL})
 * @param channels        canales solicitados (por defecto {@code Set.of(IN_APP)})
 */
public record NotificationRequest(
        UUID instanceId,
        UUID recipientUserId,
        String recipientEmail,
        String category,
        String title,
        String body,
        String actionUrl,
        String referenceType,
        String referenceId,
        NotificationPriority priority,
        Set<NotificationChannel> channels
) {
    public NotificationRequest {
        Objects.requireNonNull(instanceId, "instanceId es obligatorio");
        Objects.requireNonNull(recipientUserId, "recipientUserId es obligatorio");
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("title es obligatorio");
        }
        if (body == null || body.isBlank()) {
            throw new IllegalArgumentException("body es obligatorio");
        }
        category = (category == null || category.isBlank()) ? "general" : category.trim();
        priority = priority == null ? NotificationPriority.NORMAL : priority;
        channels = (channels == null || channels.isEmpty())
                ? Set.of(NotificationChannel.IN_APP)
                : Set.copyOf(channels);
    }

    /** Atajo para notificación in-app estándar. */
    public static NotificationRequest inApp(
            UUID instanceId,
            UUID recipientUserId,
            String category,
            String title,
            String body,
            String actionUrl
    ) {
        return new NotificationRequest(
                instanceId, recipientUserId, null, category, title, body,
                actionUrl, null, null, NotificationPriority.NORMAL,
                Set.of(NotificationChannel.IN_APP)
        );
    }

    /** Atajo para notificación in-app + correo electrónico. */
    public static NotificationRequest inAppAndEmail(
            UUID instanceId,
            UUID recipientUserId,
            String recipientEmail,
            String category,
            String title,
            String body,
            String actionUrl,
            String referenceType,
            String referenceId
    ) {
        return new NotificationRequest(
                instanceId, recipientUserId, recipientEmail, category, title, body,
                actionUrl, referenceType, referenceId, NotificationPriority.NORMAL,
                Set.of(NotificationChannel.IN_APP, NotificationChannel.EMAIL)
        );
    }
}
