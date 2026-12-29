package io.blocktics.platform.app;

/**
 * Define el tipo de renderizado de una contribución a un slot de UI.
 */
public enum SlotType {
    /** Fragmento HTML renderizado en servidor y cargado lazy vía HTMX */
    HTMX_FRAGMENT,

    /** Client Extension empaquetada como Web Component / Custom Element (React, Vue, etc.) */
    CLIENT_EXTENSION
}
