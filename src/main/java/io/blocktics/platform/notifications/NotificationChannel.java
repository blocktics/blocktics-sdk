package io.blocktics.platform.notifications;

/**
 * Canales de entrega soportados por el sistema de notificaciones de BlockTics.
 */
public enum NotificationChannel {
    /** Notificación persistida y entregada en tiempo real (SSE/HTMX) dentro de la plataforma. */
    IN_APP,
    /** Notificación enviada por correo electrónico (SMTP / proveedor configurado). */
    EMAIL
}
