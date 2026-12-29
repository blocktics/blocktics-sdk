package io.blocktics.platform.security;

import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PermissionDefinitionTest {

    @Test
    void normalizesNameAndDefaultsToInstanceScope() {
        var def = new PermissionDefinition(" CMS:Pages:Write ", " Sitios ", " Editar ", "  ", null);
        assertThat(def.name()).isEqualTo("cms:pages:write");
        assertThat(def.group()).isEqualTo("Sitios");
        assertThat(def.label()).isEqualTo("Editar");
        assertThat(def.description()).isNull();
        assertThat(def.scopes()).containsExactly(PermissionScope.INSTANCE);
        assertThat(def.grantableBySite()).isFalse();
        assertThat(def.module()).isEqualTo("cms");
    }

    @Test
    void siteFactoryAllowsSiteRoles() {
        var def = PermissionDefinition.site("objects:pedido:update", "Pedidos", "Editar pedidos", null);
        assertThat(def.scopes()).isEqualTo(Set.of(PermissionScope.INSTANCE, PermissionScope.SITE));
        assertThat(def.grantableBySite()).isTrue();
    }

    @Test
    void acceptsTwoSegmentLegacyNames() {
        assertThat(PermissionDefinition.instance("user:read", "Usuarios", "Ver usuarios", null).name())
            .isEqualTo("user:read");
    }

    @Test
    void rejectsWildcardsAndMalformedNames() {
        assertThatThrownBy(() -> PermissionDefinition.instance("objects:pedido:*", "G", "L", null))
            .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> PermissionDefinition.instance("cms", "G", "L", null))
            .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> PermissionDefinition.instance("a:b:c:d", "G", "L", null))
            .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> PermissionDefinition.instance("cms pages:read", "G", "L", null))
            .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void requiresGroupAndLabel() {
        assertThatThrownBy(() -> PermissionDefinition.instance("cms:pages:read", " ", "L", null))
            .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> PermissionDefinition.instance("cms:pages:read", "G", null, null))
            .isInstanceOf(IllegalArgumentException.class);
    }
}
