package io.blocktics.platform.security;

import jakarta.servlet.Filter;
import jakarta.servlet.http.HttpServletRequest;

/**
 * Acepta tokens de API personales ({@code Authorization: Bearer btk_…}) en las rutas que un módulo elija (RULE-AUTH-010).
 * Ninguna ruta los acepta por defecto.
 *
 * <pre>{@code
 * @Bean @Order(-1)
 * SecurityFilterChain exportChain(HttpSecurity http, ApiTokenFilters tokens) throws Exception {
 *     var paths = PathPatternRequestMatcher.withDefaults().matcher("/api/v1/pedidos/exportar/**");
 *     return http
 *         .securityMatcher(request -> ApiTokenFilters.carriesToken(request) && paths.matches(request))
 *         .csrf(csrf -> csrf.disable())
 *         .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
 *         .addFilterBefore(tokens.requiring("pedidos:exportar"), AuthorizationFilter.class)
 *         .authorizeHttpRequests(auth -> auth.anyRequest().authenticated())
 *         .build();
 * }
 * }</pre>
 *
 * <p>La petición queda a nombre del dueño del token, pero sin sus roles ni permisos: su única autoridad es
 * {@code SCOPE_<alcance>}.</p>
 */
public interface ApiTokenFilters {

    String TOKEN_PREFIX = "btk_";

    /** Filtro que responde 401 si el token no vale y 403 si no tiene el alcance. */
    Filter requiring(String scope);

    /** Si la petición trae un token de API, válido o no. */
    static boolean carriesToken(HttpServletRequest request) {
        return tokenOf(request) != null;
    }

    /** El token de API de la petición, o {@code null}. */
    static String tokenOf(HttpServletRequest request) {
        String header = request.getHeader("Authorization");
        if (header == null || !header.regionMatches(true, 0, "Bearer ", 0, 7)) return null;
        String token = header.substring(7).trim();
        return token.startsWith(TOKEN_PREFIX) ? token : null;
    }
}
