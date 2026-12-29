package io.blocktics.platform.security;

import java.util.EnumSet;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * Permiso que un módulo o app declara para una de sus acciones (ADR-0057).
 *
 * @param name        nombre técnico {@code módulo:recurso:acción}, en minúsculas — ej. {@code dashboards:boards:manage}
 * @param group       grupo legible que agrupa el permiso en el gestor — ej. "Tableros"
 * @param label       nombre legible de la acción — ej. "Configurar tableros"
 * @param description explicación opcional para el administrador
 * @param scopes      dónde puede valer; {@link PermissionScope#SITE} permite darlo desde un rol de sitio
 */
public record PermissionDefinition(
        String name,
        String group,
        String label,
        String description,
        Set<PermissionScope> scopes
) {

    /** Dos o tres segmentos en minúsculas: letras, números, guion y guion bajo. */
    private static final Pattern NAME = Pattern.compile("^[a-z0-9_-]+(:[a-z0-9_-]+){1,2}$");

    public PermissionDefinition {
        Objects.requireNonNull(name, "name");
        name = name.trim().toLowerCase(Locale.ROOT);
        if (!NAME.matcher(name).matches()) {
            throw new IllegalArgumentException("Nombre de permiso inválido: '" + name
                + "'. Formato esperado: módulo:recurso:acción (minúsculas, sin comodines).");
        }
        if (group == null || group.isBlank()) {
            throw new IllegalArgumentException("El permiso " + name + " necesita un grupo.");
        }
        if (label == null || label.isBlank()) {
            throw new IllegalArgumentException("El permiso " + name + " necesita una etiqueta.");
        }
        group = group.trim();
        label = label.trim();
        description = description != null && !description.isBlank() ? description.trim() : null;
        scopes = scopes == null || scopes.isEmpty()
            ? Set.of(PermissionScope.INSTANCE)
            : Set.copyOf(scopes);
    }

    /** Permiso que solo se obtiene desde un rol global (configuración, usuarios, instancia). */
    public static PermissionDefinition instance(String name, String group, String label, String description) {
        return new PermissionDefinition(name, group, label, description, EnumSet.of(PermissionScope.INSTANCE));
    }

    /** Permiso que también se puede dar por sitio desde un rol de sitio (operar los datos de un sitio). */
    public static PermissionDefinition site(String name, String group, String label, String description) {
        return new PermissionDefinition(name, group, label, description,
            EnumSet.of(PermissionScope.INSTANCE, PermissionScope.SITE));
    }

    /** true si un rol de sitio puede dar este permiso. */
    public boolean grantableBySite() {
        return scopes.contains(PermissionScope.SITE);
    }

    /** Primer segmento del nombre: el módulo que lo declara. */
    public String module() {
        return name.substring(0, name.indexOf(':'));
    }
}
