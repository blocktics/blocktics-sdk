package io.blocktics.platform.notifications;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Vista liviana de una notificación persistida para consumo entre módulos y UI.
 */
public record NotificationSummary(
        UUID id,
        UUID instanceId,
        UUID recipientUserId,
        String category,
        String title,
        String body,
        String actionUrl,
        NotificationPriority priority,
        boolean read,
        LocalDateTime createdAt,
        LocalDateTime readAt
) {}
