#!/usr/bin/env bash
# Publica el SDK en un repositorio Maven temporal y compila con él un plugin mínimo, creado desde workspace-template.
# No toca ~/.m2.
set -euo pipefail
cd "$(dirname "${BASH_SOURCE[0]}")/.."
WORK=$(mktemp -d)
trap 'rm -rf "$WORK"' EXIT
M2="$WORK/m2"
# En Git Bash, Gradle necesita la ruta de Windows
if command -v cygpath >/dev/null; then M2=$(cygpath -m "$M2"); fi

VERSION=$(sed -n 's/^val blockticsSdkVersion = "\(.*\)"/\1/p' workspace-template/build.gradle.kts)
sh ./gradlew publishToMavenLocal "-PreleaseVersion=$VERSION" "-Dmaven.repo.local=$M2" --no-daemon -q

cp -r workspace-template "$WORK/workspace"
P="$WORK/workspace/src/plugins/ejemplo"
mkdir -p "$P/src/main/java/ejemplo"
touch "$P/build.gradle.kts"
cat > "$P/src/main/java/ejemplo/Ejemplo.java" <<'J'
package ejemplo;

import io.blocktics.platform.api.PlatformAPI;

public class Ejemplo {
    private final PlatformAPI platform;

    public Ejemplo(PlatformAPI platform) {
        this.platform = platform;
    }

    public boolean puede(String permiso) {
        return platform.hasPermission(permiso);
    }
}
J
cd "$WORK/workspace"
sh ./gradlew copyPlugins "-Dmaven.repo.local=$M2" --no-daemon -q
ls deploy/plugins/enabled/ejemplo-*.jar >/dev/null
echo "OK: la plantilla compila un plugin con blocktics-sdk $VERSION"
