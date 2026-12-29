package io.blocktics.platform.security;

import java.util.regex.Pattern;

/**
 * Alcance que un usuario puede darle a uno de sus tokens de API.
 *
 * @param name  {@code módulo:recurso}, en minúsculas (ej. {@code pedidos:exportar})
 * @param label qué permite, en palabras del usuario; se muestra al crear el token
 */
public record ApiTokenScope(String name, String label) {

    private static final Pattern NAME = Pattern.compile("[a-z0-9_-]+(:[a-z0-9_-]+){1,2}");

    public ApiTokenScope {
        if (name == null || !NAME.matcher(name).matches()) {
            throw new IllegalArgumentException("Alcance de token inválido: '" + name + "'. Formato: módulo:recurso");
        }
        if (label == null || label.isBlank()) {
            throw new IllegalArgumentException("El alcance " + name + " necesita una etiqueta.");
        }
    }
}
