#!/usr/bin/env bash
# Vuelve a un respaldo de scripts/respaldar.sh, o levanta con él un servidor nuevo. En Windows, desde Git Bash.
#
#   bash scripts/restaurar.sh docker/backups/20270101-030000
#
# Reemplaza la base de datos y los archivos. Antes respalda el estado actual y guarda la base anterior con otro nombre.
# En un servidor nuevo recupera también docker/.env, las claves y deploy/. Si ya existen, conserva los que hay.
#   CON_DEPLOY=1  devuelve también deploy/ a como estaba en el respaldo
#   SI=1          no pide confirmación
set -euo pipefail
# shellcheck source=comun.sh
. "$(dirname "${BASH_SOURCE[0]}")/comun.sh"

NUEVA=''; ENCENDER=''
limpiar() {
  local r=$?
  trap - EXIT
  [ -z "$NUEVA" ] || borrar_base "$NUEVA" || true
  if [ -n "$ENCENDER" ]; then "${C[@]}" up -d >/dev/null 2>&1 || true; fi
  exit "$r"
}

main() {
  local o=${1:-} b vieja v x f r imagen actual tenia=''
  [ -n "$o" ] && [ -f "$o/SUMAS.sha256" ] || { sed -n '2,10p' "${BASH_SOURCE[0]}"; exit 1; }
  o=$(cd "$o" && pwd)
  (cd "$o" && sha256sum -c --quiet SUMAS.sha256) || falla "el respaldo está dañado"

  if [ ! -f docker/.env ]; then
    tar xzpf "$o/claves.tgz" docker/.env; echo "docker/.env recuperado del respaldo"
  fi
  if [ -z "$(ls -A docker/secrets 2>/dev/null)" ]; then
    tar xzpf "$o/claves.tgz" docker/secrets; echo "Claves recuperadas del respaldo"
  fi
  proyecto; candado
  trap limpiar EXIT
  echo "Proyecto $P. Respaldo $(basename "$o"): $(cat "$o/contenido.txt")"
  imagen=$(cat "$o/imagen.txt"); actual=$(imagen_app)
  [ "$imagen" = "$actual" ] || echo "AVISO: el respaldo es de $imagen y docker/.env usa $actual"
  if [ "${SI:-}" != 1 ]; then
    echo "Lo que se hizo después de esa fecha se perderá."
    read -r -p "Escribe $P para seguir: " r; [ "$r" = "$P" ] || falla "cancelado"
  fi
  if [ "${CON_DEPLOY:-}" = 1 ] || [ -z "$(find deploy -type f 2>/dev/null | sed -n 1p)" ]; then f=1; else f=''; fi

  paso "Preparar la base de datos"
  "${C[@]}" up -d --wait postgres redis
  b=$(base)
  [ "$(echo "SELECT count(*) FROM information_schema.tables WHERE table_schema = 'public'" | sql "$b")" = 0 ] || tenia=1
  # Se carga aparte: si algo falla, el proyecto sigue como estaba
  NUEVA="${b}_nueva"
  crear_base "$NUEVA"; cargar_base "$NUEVA" < "$o/base.dump"
  [ "$(contenido "$NUEVA")" = "$(cat "$o/contenido.txt")" ] || falla "la base cargada no coincide con el respaldo"

  ENCENDER=1
  "${C[@]}" stop app >/dev/null 2>&1
  if [ -n "$tenia" ]; then
    paso "Respaldar el estado actual"
    SOLO_CREAR=1 SUFIJO=-antes-de-restaurar bash scripts/respaldar.sh
  fi

  paso "Cambiar la base de datos"
  vieja="${b}_antes_$(date +%Y%m%d%H%M%S)"
  sql postgres >/dev/null <<SQL
SELECT count(pg_terminate_backend(pid)) FROM pg_stat_activity WHERE datname IN ('$b', '$NUEVA');
BEGIN;
ALTER DATABASE "$b" RENAME TO "$vieja";
ALTER DATABASE "$NUEVA" RENAME TO "$b";
COMMIT;
SQL
  NUEVA=''
  [ -n "$tenia" ] || borrar_base "$vieja"

  paso "Restaurar los archivos"
  "${C[@]}" stop >/dev/null 2>&1
  "${C[@]}" create >/dev/null 2>&1
  for v in $(volumenes); do
    [ -f "$o/volumen-$v.tgz" ] || { echo "AVISO: el respaldo no trae $v; se deja como está"; continue; }
    x=$(volumen "$v")
    docker run --rm -i --user root --entrypoint sh -v "$x:/d" "$(imagen_postgres)" \
      -c 'find /d -mindepth 1 -delete && tar xzf - -C /d' < "$o/volumen-$v.tgz"
    echo "$v"
  done
  if [ -n "$f" ]; then
    if [ -d deploy ]; then find deploy -mindepth 1 -delete; fi
    tar xzpf "$o/deploy.tgz"; echo "deploy/"
  elif [ -z "$tenia" ]; then
    # Servidor nuevo con un paquete ya copiado: se añaden solo los módulos que faltan, los instalados desde el panel
    tar xzpf "$o/deploy.tgz" --skip-old-files; echo "deploy/ (solo lo que faltaba)"
  fi
  "${C[@]}" --profile setup run --rm secrets >/dev/null

  paso "Encender"
  "${C[@]}" up -d --wait redis
  # Sesiones y caché del estado anterior
  "${C[@]}" exec -T redis redis-cli FLUSHALL < /dev/null >/dev/null
  "${C[@]}" up -d
  ENCENDER=''
  app_sana || falla "la aplicación no arrancó. Mira por qué: ${C[*]} logs --tail 100 app"
  echo "Restaurado: $(contenido "$b")"
  if [ -n "$tenia" ]; then echo "La base anterior quedó como $vieja; bórrala cuando todo esté comprobado."; fi
}
main "$@"
