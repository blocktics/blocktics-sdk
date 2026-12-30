package plugins.ejemplo.service;

import plugins.ejemplo.api.EjemploPermissions;
import io.blocktics.platform.app.AppContext;
import io.blocktics.platform.app.AppDescriptor;
import io.blocktics.platform.app.NavContribution;
import io.blocktics.platform.app.Permission;
import io.blocktics.platform.app.PlatformApp;
import io.blocktics.platform.app.RouteDefinition;
import org.springframework.stereotype.Component;

import java.util.List;

/** Lo que el panel sabe de la aplicación: nombre, rutas, permisos y menú. */
@Component
public class EjemploApp implements PlatformApp {

    @Override
    public AppDescriptor descriptor() {
        return AppDescriptor.of("ejemplo", "1.0.0", "Ejemplo", "Lista de elementos con pantalla de administración",
            new String[0], new String[0]);
    }

    @Override
    public List<RouteDefinition> routes() {
        return List.of(RouteDefinition.prefix("/admin/ejemplo"));
    }

    @Override
    public List<Permission> permissions() {
        return List.of(Permission.of(EjemploPermissions.READ), Permission.of(EjemploPermissions.MANAGE));
    }

    @Override
    public List<NavContribution> navigation() {
        return List.of(NavContribution.secured("Ejemplo", "clipboard-document-list", "/admin/ejemplo", 60, EjemploPermissions.READ));
    }

    /** Las tablas se crean al cargar el módulo (EjemploSchema), así también se aplican al actualizarlo. */
    @Override
    public void onInstall(AppContext ctx) {
    }
}
