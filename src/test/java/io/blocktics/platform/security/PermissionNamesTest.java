package io.blocktics.platform.security;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PermissionNamesTest {

    @Test
    void buildsValidNames() {
        assertThat(PermissionNames.object("pedido", "read")).isEqualTo("objects:pedido:read");
        assertThat(PermissionNames.workflowRun("gestionar-pedido")).isEqualTo("workflows:gestionar-pedido:run");
        assertThat(PermissionNames.dashboardView("mi_marca")).isEqualTo("dashboards:mi_marca:view");
        // los nombres que arma el SDK pasan la validación de PermissionDefinition
        PermissionDefinition.site(PermissionNames.object("ajustes_tienda", "update"), "G", "L", null);
    }

    @Test
    void rejectsCodesThatCannotBeAPermissionSegment() {
        assertThat(PermissionNames.isValidSegment("mi marca")).isFalse();
        assertThat(PermissionNames.isValidSegment("a:b")).isFalse();
        assertThatThrownBy(() -> PermissionNames.object("a:b", "read")).isInstanceOf(IllegalArgumentException.class);
    }
}
