package io.blocktics.platform.app;

import javax.sql.DataSource;
import java.util.UUID;

/**
 * Contexto de instalación disponible en PlatformApp.onInstall() y onUninstall().
 * Provee acceso al tenant (instanceId), datasource y configuración inicial.
 */
public interface AppContext {

    /** Identificador del tenant (Instance) donde se está instalando o desinstalando la app */
    UUID instanceId();

    /** DataSource del tenant donde se está instalando la app */
    DataSource dataSource();

    /** Lee un valor de configuración del contexto de instalación */
    <T> T config(String key, Class<T> type);

    /** Lee un valor de configuración con valor por defecto */
    <T> T config(String key, Class<T> type, T defaultValue);
}
