package plugins.ejemplo;

import io.blocktics.platform.security.PermissionContribution;
import io.blocktics.platform.security.PermissionDefinition;
import org.springframework.stereotype.Component;

import java.util.List;

/** Permisos tal como se ven al editar un rol. Deben ser los mismos de plugin.json. */
@Component
public class EjemploPermissions implements PermissionContribution {

    public static final String READ = "ejemplo:items:read";
    public static final String MANAGE = "ejemplo:items:manage";

    @Override
    public List<PermissionDefinition> permissions() {
        return List.of(
            PermissionDefinition.instance(READ, "Ejemplo", "Ver los elementos", null),
            PermissionDefinition.instance(MANAGE, "Ejemplo", "Agregar y borrar elementos", null));
    }
}
