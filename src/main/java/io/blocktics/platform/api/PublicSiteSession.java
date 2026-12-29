package io.blocktics.platform.api;

/**
 * Contrato compartido para que visitantes anónimos usen flujos {@code PUBLIC} incrustados en un sitio.
 *
 * <p>Cuando {@code app-cms} renderiza para un visitante una página pública que incrusta un flujo
 * ({@code workflow-embed} o acciones de {@code object-list}/{@code object-detail}), guarda en la sesión
 * HTTP el {@code instanceId} del sitio. {@code app-workflows} solo acepta, para un visitante sin sesión
 * iniciada, instancias que estén en esa lista: el valor lo pone el servidor, nunca un parámetro de URL.
 * El parámetro {@link #INSTANCE_HINT_PARAM} solo elige entre instancias ya registradas (varias pestañas).</p>
 */
public final class PublicSiteSession {

    /** Atributo de sesión: {@code java.util.ArrayList<String>} con los instanceId (UUID) permitidos, el más reciente al final. */
    public static final String SESSION_PUBLIC_INSTANCE_IDS = "bt_public_instance_ids";

    /** Parámetro opcional en {@code /w/{slug}} y {@code /w/{slug}/embed} para elegir entre instancias registradas. */
    public static final String INSTANCE_HINT_PARAM = "instance";

    /**
     * Parámetro opcional en {@code /w/{slug}} y {@code /w/{slug}/embed} con el sitio desde el que se abre el
     * flujo: los registros de objetos «por sitio» que cree quedan en él. Se valida que el sitio pertenezca a
     * la instancia del flujo; nunca da acceso a otra instancia.
     */
    public static final String SITE_PARAM = "site";

    /** Máximo de instancias recordadas por sesión. */
    public static final int MAX_REMEMBERED_INSTANCES = 10;

    private PublicSiteSession() {}
}
