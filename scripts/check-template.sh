#!/usr/bin/env bash
# Publica el SDK en un repositorio Maven temporal y compila con él un plugin de cada forma, creado desde
# workspace-template.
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
cd "$WORK/workspace"
bash scripts/crear-plugin.sh aplicacion notas
bash scripts/crear-plugin.sh componente aviso
bash scripts/crear-plugin.sh suite tareas
if grep -rqi ejemplo src/plugins; then echo "Quedaron nombres de la plantilla:"; grep -rli ejemplo src/plugins; exit 1; fi
sh ./gradlew test copyPlugins "-Dmaven.repo.local=$M2" --no-daemon -q
for m in notas aviso tareas-api tareas-service tareas-admin-web; do
  unzip -p "deploy/plugins/enabled/$m-1.0.0.jar" META-INF/blocktics/plugin.json | grep '"version": "1.0.0"' >/dev/null || { echo "Falta $m o su versión"; exit 1; }
done
echo "OK: las plantillas compilan con blocktics-sdk $VERSION"
