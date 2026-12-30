package plugins.ejemplo.service;

import plugins.ejemplo.api.EjemploPermissions;
import io.blocktics.platform.security.PermissionContribution;
import io.blocktics.platform.security.PermissionDefinition;
import org.springframework.stereotype.Component;

import java.util.List;

/** Permisos tal como se ven al editar un rol. Deben ser los mismos de plugin.json. */
@Component
public class EjemploPermissionCatalog implements PermissionContribution {

    @Override
    public List<PermissionDefinition> permissions() {
        return List.of(
            PermissionDefinition.instance(EjemploPermissions.READ, "Ejemplo", "Ver los elementos", null),
            PermissionDefinition.instance(EjemploPermissions.MANAGE, "Ejemplo", "Agregar y borrar elementos", null));
    }
}
