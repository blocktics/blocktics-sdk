package io.blocktics.platform.app;

import java.util.List;

/**
 * Contribución de una app a un slot de UI del layout.
 * Un slot es un punto nombrado en el admin panel donde apps pueden inyectar
 * fragmentos HTML via HTMX o Client Extensions basadas en Web Components (React, etc.).
 *
 * Slots predefinidos del core:
 *   "dashboard.widgets"    — cards o widgets en el dashboard principal
 *   "admin.sidebar.bottom" — items adicionales en la parte baja del sidebar
 *   "user.profile.tabs"    — tabs adicionales en la página de perfil
 *
 * @param slotId             ID del slot destino (ej: "dashboard.widgets")
 * @param fragmentEndpoint   URL GET que devuelve un fragmento HTML (para HTMX_FRAGMENT)
 * @param order              Orden de renderizado entre múltiples contribuciones al mismo slot
 * @param requiredPermission Permiso requerido para ver este slot (null = todos los autenticados)
 * @param type               Tipo de slot: HTMX_FRAGMENT o CLIENT_EXTENSION
 * @param customElementTag   Nombre del Custom Element (ej: "bt-react-widget") si es CLIENT_EXTENSION
 * @param scriptUrls         URLs de scripts JS a cargar para el Custom Element
 * @param styleUrls          URLs de hojas de estilo CSS a cargar para el Custom Element
 */
public record SlotContribution(
        String slotId,
        String fragmentEndpoint,
        int order,
        String requiredPermission,
        SlotType type,
        String customElementTag,
        List<String> scriptUrls,
        List<String> styleUrls
) {
    public SlotContribution(String slotId, String fragmentEndpoint, int order, String requiredPermission) {
        this(slotId, fragmentEndpoint, order, requiredPermission, SlotType.HTMX_FRAGMENT, null, List.of(), List.of());
    }

    public static SlotContribution of(String slotId, String fragmentEndpoint, int order) {
        return new SlotContribution(slotId, fragmentEndpoint, order, null);
    }

    public static SlotContribution secured(String slotId, String fragmentEndpoint, int order, String permission) {
        return new SlotContribution(slotId, fragmentEndpoint, order, permission);
    }

    public static SlotContribution clientExtension(String slotId, String customElementTag, List<String> scriptUrls, List<String> styleUrls, int order, String permission) {
        return new SlotContribution(slotId, null, order, permission, SlotType.CLIENT_EXTENSION, customElementTag,
                scriptUrls != null ? scriptUrls : List.of(),
                styleUrls != null ? styleUrls : List.of());
    }

    public static SlotContribution clientExtension(String slotId, String customElementTag, List<String> scriptUrls, int order) {
        return clientExtension(slotId, customElementTag, scriptUrls, List.of(), order, null);
    }

    public boolean isPublic() {
        return requiredPermission == null;
    }

    public boolean isClientExtension() {
        return type == SlotType.CLIENT_EXTENSION;
    }
}
