package io.blocktics.platform.api;

import java.util.Optional;

/**
 * Marca de la pantalla de inicio de sesión. Un sitio cuya área privada tiene diseño propio
 * ({@code theme.privateLayout = app}) presta su nombre, logo y colores al login; sin él, el login es el de BlockTics.
 * Lo implementa la app que gestiona sitios (app-cms).
 */
public interface LoginBrandingProvider {

    /**
     * @param name        nombre del sitio
     * @param logoUrl     logo (puede ser vacío)
     * @param primary     color principal (#RRGGBB)
     * @param primaryDark color principal oscuro
     * @param primarySoft color principal suave (fondos)
     * @param headingFont tipografía de títulos
     * @param publicUrl   enlace para volver al sitio público
     */
    record Branding(String name, String logoUrl, String primary, String primaryDark, String primarySoft,
                    String headingFont, String publicUrl) {}

    /** Marca para el host con el que se pidió el login; si no hay sitio para ese host, la del sitio principal. */
    Optional<Branding> forHost(String host);
}
