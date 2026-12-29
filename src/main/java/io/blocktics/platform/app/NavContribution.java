package io.blocktics.platform.app;

/**
 * Entrada de navegación que una app contribuye al shell de administración.
 * El layout maestro Thymeleaf usa estas entradas para construir el menú lateral,
 * separando las herramientas del Sitio activo (Product Menu) de las del Panel de Control.
 *
 * @param label      texto visible en el menú
 * @param icon       nombre del ícono (Heroicons: "pencil-square", "cog", "users", etc.)
 * @param routePath  URL destino — ej: "/admin/cms/pages"
 * @param order      orden de aparición en el menú (menor = más arriba)
 * @param permission permiso requerido para ver esta entrada; null = visible para todos
 * @param scope      ámbito donde aparece en el shell: SITE (sitio activo) o CONTROL_PANEL (instancia)
 * @param group      grupo plegable donde se muestra; null = entrada principal (ADR-0056).
 *                   Ej.: {@link #GROUP_MODELS} para herramientas técnicas (estructuras, plantillas).
 */
public record NavContribution(
        String label,
        String icon,
        String routePath,
        int order,
        String permission,
        NavScope scope,
        String group
) {
    /** Grupo de herramientas técnicas del sitio: estructuras, plantillas y componentes. */
    public static final String GROUP_MODELS = "Modelos y plantillas";

    public enum NavScope {
        /** Herramientas que operan sobre el Sitio activo (Páginas, Contenido, Componentes, Workflows) */
        SITE,
        /** Administración a nivel de Instancia / Control Panel (Sitios, Instancias, Usuarios, etc.) */
        CONTROL_PANEL
    }

    /** Constructor retrocompatible (sin grupo) */
    public NavContribution(String label, String icon, String routePath, int order, String permission, NavScope scope) {
        this(label, icon, routePath, order, permission, scope, null);
    }

    /** Constructor retrocompatible (por defecto scope = SITE) */
    public NavContribution(String label, String icon, String routePath, int order, String permission) {
        this(label, icon, routePath, order, permission, NavScope.SITE, null);
    }

    /** Entrada de sitio visible para cualquier usuario autenticado */
    public static NavContribution of(String label, String icon, String routePath, int order) {
        return new NavContribution(label, icon, routePath, order, null, NavScope.SITE);
    }

    /** Entrada de sitio visible solo para usuarios con el permiso indicado */
    public static NavContribution secured(String label, String icon, String routePath, int order, String permission) {
        return new NavContribution(label, icon, routePath, order, permission, NavScope.SITE);
    }

    /** Entrada del Panel de Control (nivel instancia) visible solo con el permiso indicado */
    public static NavContribution controlPanel(String label, String icon, String routePath, int order, String permission) {
        return new NavContribution(label, icon, routePath, order, permission, NavScope.CONTROL_PANEL);
    }

    /** Copia de esta entrada dentro del grupo plegable indicado. */
    public NavContribution inGroup(String groupName) {
        return new NavContribution(label, icon, routePath, order, permission, scope, groupName);
    }

    public boolean isGrouped() {
        return group != null && !group.isBlank();
    }

    /**
     * Si la URI actual corresponde a esta entrada. Compara por segmento para que
     * "/admin/cms/content" no se marque activo en "/admin/cms/content-templates".
     */
    public boolean isActiveFor(String uri) {
        if (uri == null || routePath == null) return false;
        return uri.equals(routePath) || uri.startsWith(routePath + "/");
    }

    public boolean isPublic() {
        return permission == null;
    }

    public boolean isControlPanel() {
        return scope == NavScope.CONTROL_PANEL;
    }

    public boolean isSiteScoped() {
        return scope == null || scope == NavScope.SITE;
    }
}
