package io.blocktics.platform.app;

/**
 * Metadatos de una app instalable.
 *
 * @param name           identificador técnico único — ej: "cms", "blog", "catalog"
 * @param version        semver — ej: "1.0.0"
 * @param displayName    nombre legible para el admin panel
 * @param description    descripción breve para el catálogo de apps
 * @param bundled        true = se instala automáticamente en cada tenant nuevo
 * @param provides       categorías funcionales que provee la app (ej: "content-management",
 *                       "form-builder"). Permite detectar conflictos cuando dos apps
 *                       proveen la misma categoría.
 * @param conflictsWith  IDs de apps incompatibles (por nombre técnico del descriptor).
 *                       El lifecycle manager rechazará la instalación si alguna app
 *                       de esta lista ya está activa en el tenant.
 */
public record AppDescriptor(
        String name,
        String version,
        String displayName,
        String description,
        boolean bundled,
        String[] provides,
        String[] conflictsWith
) {
    private static final String[] EMPTY = new String[0];

    /** App estándar — instalable manualmente por el tenant */
    public static AppDescriptor of(String name, String version, String displayName) {
        return new AppDescriptor(name, version, displayName, "", false, EMPTY, EMPTY);
    }

    /** App bundled — se instala automáticamente en cada tenant nuevo */
    public static AppDescriptor bundled(String name, String version, String displayName) {
        return new AppDescriptor(name, version, displayName, "", true, EMPTY, EMPTY);
    }

    /** App bundled con descripción */
    public static AppDescriptor bundled(String name, String version, String displayName, String description) {
        return new AppDescriptor(name, version, displayName, description, true, EMPTY, EMPTY);
    }

    /** App bundled con descripción y categorías funcionales que provee */
    public static AppDescriptor bundled(String name, String version, String displayName,
                                        String description, String[] provides) {
        return new AppDescriptor(name, version, displayName, description, true, provides, EMPTY);
    }

    /** App estándar con categorías funcionales y lista de apps incompatibles */
    public static AppDescriptor of(String name, String version, String displayName,
                                   String description, String[] provides, String[] conflictsWith) {
        return new AppDescriptor(name, version, displayName, description, false, provides, conflictsWith);
    }
}
