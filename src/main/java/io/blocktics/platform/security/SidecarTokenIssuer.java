package io.blocktics.platform.security;

import io.blocktics.platform.api.UserContext;

import java.time.Duration;

/**
 * Emite JWT RS256 de corta duración para que un plugin con sidecar propio (en red Docker privada)
 * propague la identidad del usuario autenticado vía {@code Authorization: Bearer <jwt>}.
 *
 * <p>El token se firma con la clave RSA activa y publica el {@code kid} y {@code iss} servidos en
 * {@code /.well-known/jwks.json}. Usa {@code token_type = "sidecar"} para impedir su reutilización
 * como access token o refresh token contra las APIs propias de BlockTics (ADR-0053).</p>
 */
public interface SidecarTokenIssuer {

    Duration DEFAULT_TTL = Duration.ofMinutes(3);
    Duration MIN_TTL = Duration.ofSeconds(30);
    Duration MAX_TTL = Duration.ofMinutes(5);

    /**
     * Emite un JWT RS256 con el TTL por defecto ({@link #DEFAULT_TTL}).
     *
     * @param user     contexto del usuario autenticado (requiere {@code id} e {@code instanceId})
     * @param audience audiencia del sidecar; si es null o vacía usa la audiencia JWT configurada
     * @return JWT compacto firmado con RS256
     */
    default String issue(UserContext user, String audience) {
        return issue(user, audience, DEFAULT_TTL);
    }

    /**
     * Emite un JWT RS256 de corta duración para el usuario y audiencia indicados.
     *
     * @param user     contexto del usuario autenticado (requiere {@code id} e {@code instanceId})
     * @param audience audiencia del sidecar; si es null o vacía usa la audiencia JWT configurada
     * @param ttl      duración del token entre {@link #MIN_TTL} y {@link #MAX_TTL} (null usa {@link #DEFAULT_TTL})
     * @return JWT compacto firmado con RS256
     */
    String issue(UserContext user, String audience, Duration ttl);
}
