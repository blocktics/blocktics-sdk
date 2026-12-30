#!/usr/bin/env bash
# Crea un plugin en src/plugins/ a partir de plantillas/. No sobrescribe nada.
#   bash scripts/crear-plugin.sh aplicacion|componente|suite <nombre>
set -euo pipefail
cd "$(dirname "${BASH_SOURCE[0]}")/.."
falla() { echo "ERROR: $*" >&2; exit 1; }
FORMA=${1:-}; ID=${2:-}
case "$FORMA" in aplicacion|componente|suite) ;; *) falla "uso: bash scripts/crear-plugin.sh aplicacion|componente|suite <nombre>" ;; esac
# El nombre se usa en paquetes, tablas, rutas y permisos: sin guiones ni mayúsculas vale en todos
[[ "$ID" =~ ^[a-z][a-z0-9]{1,29}$ ]] || falla "el nombre debe tener de 2 a 30 letras minúsculas o números y empezar por letra"
CLASE="$(printf %s "${ID:0:1}" | tr a-z A-Z)${ID:1}"
for d in plantillas/"$FORMA"/*/; do
  D=src/plugins/$(basename "$d" | sed "s/ejemplo/$ID/")
  [ ! -e "$D" ] || falla "ya existe $D"
done
for d in plantillas/"$FORMA"/*/; do
  D=src/plugins/$(basename "$d" | sed "s/ejemplo/$ID/")
  (cd "$d" && find . -type f) | while IFS= read -r f; do
    N=$(printf %s "${f#./}" | sed -e "s/ejemplo/$ID/g" -e "s/Ejemplo/$CLASE/g")
    mkdir -p "$D/$(dirname "$N")"
    sed -e "s/ejemplo/$ID/g" -e "s/Ejemplo/$CLASE/g" "$d$f" > "$D/$N"
  done
  echo "Creado $D"
done
echo "Compila con ./gradlew build copyPlugins"
