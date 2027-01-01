package io.blocktics.platform.api;

import java.util.Optional;

/**
 * Marca de la pantalla de inicio de sesión: el sitio presta su nombre, su logo y su tema. Sin sitio, el login es el de
 * BlockTics. Lo implementa la app que gestiona sitios (app-cms).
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
     * @param privateApp  el área privada del sitio tiene diseño propio ({@code theme.privateLayout = app})
     * @param theme       resto del tema
     */
    record Branding(String name, String logoUrl, String primary, String primaryDark, String primarySoft,
                    String headingFont, String publicUrl, boolean privateApp, Theme theme) {

        /** Para proveedores anteriores a {@link Theme}: solo daban marca si el área privada tenía diseño propio. */
        public Branding(String name, String logoUrl, String primary, String primaryDark, String primarySoft,
                        String headingFont, String publicUrl) {
            this(name, logoUrl, primary, primaryDark, primarySoft, headingFont, publicUrl, true,
                new Theme("", true, "Inter", primarySoft, "#111827", "none", "1rem", "light", false,
                    "#0b1120", "#111827", "#e5e7eb", ""));
        }
    }

    /**
     * @param siteCode     código del sitio: con él se guarda el modo de color que eligió el visitante
     * @param nameWithLogo mostrar también el nombre cuando hay logo
     * @param bodyFont     tipografía del texto
     * @param surface      color de fondo de la página
     * @param text         color del texto
     * @param background   imagen de fondo CSS (un degradado) o {@code none}
     * @param radius       radio de las esquinas, como valor CSS
     * @param colorScheme  modo de color inicial: {@code light}, {@code dark} o {@code system}
     * @param darkMode     el sitio tiene modo oscuro
     * @param darkSurface  color de fondo en modo oscuro
     * @param darkCard     color de las tarjetas en modo oscuro
     * @param darkText     color del texto en modo oscuro
     * @param darkLogoUrl  logo en blanco para el modo oscuro (puede ser vacío)
     */
    record Theme(String siteCode, boolean nameWithLogo, String bodyFont, String surface, String text, String background,
                 String radius, String colorScheme, boolean darkMode, String darkSurface, String darkCard,
                 String darkText, String darkLogoUrl) {}

    /** Marca para el host con el que se pidió el login; si no hay sitio para ese host, la del sitio principal. */
    Optional<Branding> forHost(String host);
}
