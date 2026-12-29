package io.blocktics.platform.api;

import java.util.List;
import java.util.UUID;

/**
 * Proveedor de sitios de una instancia para el Site Switcher del shell de administración.
 * Implementado por la app o módulo que gestiona sitios (actualmente app-cms).
 */
public interface SiteContextProvider {

    /**
     * Retorna los sitios pertenecientes a la instancia indicada, ordenados por nombre.
     */
    List<SiteSummary> findSitesForInstance(UUID instanceId);
}
