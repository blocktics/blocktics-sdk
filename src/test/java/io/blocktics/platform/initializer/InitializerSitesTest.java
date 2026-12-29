package io.blocktics.platform.initializer;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class InitializerSitesTest {

    @Test
    void singleSiteLayoutHasNoSiteDirs(@TempDir Path root) throws Exception {
        Files.writeString(root.resolve("site.json"), "{}");
        Files.createDirectories(root.resolve("otro"));
        Files.writeString(root.resolve("otro/site.json"), "{}");

        assertThat(InitializerSites.isSingleSite(root)).isTrue();
        assertThat(InitializerSites.discover(root, List.of())).isEmpty();
    }

    @Test
    void multiSiteFollowsManifestOrderThenAlphabetical(@TempDir Path root) throws Exception {
        for (String key : List.of("kiosco", "jardin", "portal", "libreria")) {
            Files.createDirectories(root.resolve(key));
            Files.writeString(root.resolve(key).resolve("site.json"), "{}");
        }
        Files.createDirectories(root.resolve("data"));

        List<InitializerSites.SiteDir> sites = InitializerSites.discover(root, List.of("portal", "libreria"));

        assertThat(sites).extracting(InitializerSites.SiteDir::key)
                .containsExactly("portal", "libreria", "jardin", "kiosco");
        assertThat(sites.get(0).dir()).isEqualTo(root.toAbsolutePath().normalize().resolve("portal"));
    }

    @Test
    void manifestSiteWithoutSiteJsonFails(@TempDir Path root) throws Exception {
        Files.createDirectories(root.resolve("portal"));

        assertThatThrownBy(() -> InitializerSites.discover(root, List.of("portal")))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("portal");
        assertThatThrownBy(() -> InitializerSites.discover(root, List.of("../fuera")))
                .isInstanceOf(IllegalStateException.class);
    }

    @Test
    void forSiteKeepsContextAndSwitchesDir(@TempDir Path root) {
        InitializerContext ctx = new InitializerContext(UUID.randomUUID(), "d.local", "D", null, null,
                "bp", false, root, Map.of("a", 1));

        InitializerContext site = ctx.forSite("kiosco", root.resolve("kiosco"));

        assertThat(ctx.siteKey()).isNull();
        assertThat(site.siteKey()).isEqualTo("kiosco");
        assertThat(site.initializerDir()).isEqualTo(root.resolve("kiosco"));
        assertThat(site.attributes()).isEqualTo(ctx.attributes());
        assertThat(site.instanceId()).isEqualTo(ctx.instanceId());
    }
}
