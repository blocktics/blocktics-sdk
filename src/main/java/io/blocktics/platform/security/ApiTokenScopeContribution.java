package io.blocktics.platform.security;

import java.util.List;

/**
 * Bean con el que un módulo declara los alcances de token que aceptan sus rutas. Solo se pueden crear tokens con
 * alcances declarados; si ninguno lo está, el perfil no ofrece tokens.
 *
 * <p>Debe estar en el contexto principal (JAR en {@code /app/extensions} o incluido en el core), igual que la cadena de
 * seguridad que usa {@link ApiTokenFilters}.</p>
 */
public interface ApiTokenScopeContribution {

    List<ApiTokenScope> scopes();
}
