#!/usr/bin/env bash
# Crea y actualiza la base de datos PostgreSQL del proyecto.
#
#   1. Verifica que PostgreSQL esté corriendo (o lo levanta con Docker si se usa --docker).
#   2. Crea el rol y la base "biblioteca" si todavía no existen.
#   3. Carga los scripts de la carpeta sql/ con Flyway:
#        - V<n>__descripcion.sql  se ejecutan una sola vez, en orden. La primera vez se aplican
#          todos; después, solo los nuevos (V4__..., V5__...).
#        - R__descripcion.sql     se vuelven a ejecutar cada vez que cambia su contenido
#          (útil para vistas, funciones o datos que se quieren poder editar).
#   4. Muestra los scripts aplicados.
#
# Uso:
#   ./script/db.sh                 PostgreSQL instalado localmente (Postgres.app, Homebrew, etc.)
#   ./script/db.sh --docker        PostgreSQL en Docker (docker-compose.yml)
#   ./script/db.sh --reset         Borra la base y la crea de nuevo desde cero (pide confirmación)
#   ./script/db.sh --reset -y      Igual, sin pedir confirmación
#   ./script/db.sh --sin-migrar    Solo crea rol y base, sin aplicar migraciones
# set -e: corta el script ante el primer error; -u: error si se usa una variable no definida;
# -o pipefail: un "a | b" falla si falla cualquiera de los comandos, no solo el último.
set -euo pipefail
source "$(dirname "$0")/config.sh"   # carga rutas, datos de conexión y funciones comunes

# Opciones (se cambian según los argumentos recibidos):
USAR_DOCKER=false            # --docker: usar el PostgreSQL del contenedor
RESET=false                  # --reset: borrar y recrear la base
CONFIRMADO=false             # -y: no preguntar antes de borrar
MIGRAR=true                  # --sin-migrar lo pone en false
CONTENEDOR="biblioteca-db"   # nombre del contenedor definido en docker-compose.yml

# Recorre los argumentos de la línea de comandos y activa cada opción.
for arg in "$@"; do
  case "$arg" in
    --docker)     USAR_DOCKER=true ;;
    --reset)      RESET=true ;;
    -y|--yes)     CONFIRMADO=true ;;
    --sin-migrar) MIGRAR=false ;;
    -h|--help)    sed -n '2,/^set /p' "$0" | grep '^#' | sed 's/^# \{0,1\}//'; exit 0 ;;
    *) error "Opción desconocida: $arg (usá --help)"; exit 1 ;;
  esac
done

# psql como administrador, conectado a la base "postgres".
psql_admin() {
  if $USAR_DOCKER; then
    # En la imagen oficial, el usuario de POSTGRES_USER es superusuario.
    docker exec -i "$CONTENEDOR" psql -q -X -v ON_ERROR_STOP=1 -U "$DB_USER" -d postgres "$@"
  else
    psql -q -X -v ON_ERROR_STOP=1 -h "$DB_HOST" -p "$DB_PORT" -U "$PG_SUPERUSER" -d postgres "$@"
  fi
}

# psql con el usuario de la aplicación, conectado a la base del proyecto.
psql_app() {
  if $USAR_DOCKER; then
    docker exec -i "$CONTENEDOR" psql -X -v ON_ERROR_STOP=1 -U "$DB_USER" -d "$DB_NAME" "$@"
  else
    PGPASSWORD="$DB_PASSWORD" psql -X -v ON_ERROR_STOP=1 -h "$DB_HOST" -p "$DB_PORT" -U "$DB_USER" -d "$DB_NAME" "$@"
  fi
}

# --- 1. Servidor PostgreSQL ---
if $USAR_DOCKER; then
  requiere docker
  info "Levantando PostgreSQL con Docker..."
  (cd "$RAIZ" && docker compose up -d postgres)
  printf '   Esperando a que el contenedor esté listo'
  for _ in $(seq 1 30); do
    if docker exec "$CONTENEDOR" pg_isready -U "$DB_USER" -d "$DB_NAME" -q 2>/dev/null; then break; fi
    printf '.'; sleep 2
  done
  echo
  docker exec "$CONTENEDOR" pg_isready -U "$DB_USER" -d "$DB_NAME" -q \
    || { error "El contenedor $CONTENEDOR no respondió a tiempo."; exit 1; }
else
  requiere psql pg_isready
  if ! db_disponible; then
    error "PostgreSQL no responde en $DB_HOST:$DB_PORT."
    echo "   Abrí Postgres.app (o 'brew services start postgresql') o usá: ./script/db.sh --docker"
    exit 1
  fi
fi
ok "PostgreSQL disponible en $DB_HOST:$DB_PORT"

# --- 2. Borrar la base (solo con --reset) ---
if $RESET; then
  if ! $CONFIRMADO; then
    aviso "Se va a BORRAR la base '$DB_NAME' con todos sus datos."
    read -r -p "   ¿Continuar? [s/N] " resp
    [[ "$resp" =~ ^[sS]$ ]] || { echo "   Cancelado."; exit 0; }
  fi
  if puerto_en_uso "$BACKEND_PORT"; then
    aviso "El backend parece estar corriendo en el puerto $BACKEND_PORT; sus conexiones se van a cortar."
  fi
  info "Borrando la base '$DB_NAME'..."
  # format(... %I ...) arma el SQL con el nombre entre comillas seguras; \gexec ejecuta el resultado.
  # WITH (FORCE) desconecta a quien esté usando la base antes de borrarla.
  psql_admin -v db="$DB_NAME" <<'SQL'
SELECT format('DROP DATABASE IF EXISTS %I WITH (FORCE)', :'db') \gexec
SQL
  ok "Base borrada"
fi

# --- 3. Crear rol y base si no existen ---
info "Creando rol '$DB_USER' y base '$DB_NAME' (si no existen)..."
# -v pasa variables a psql (:'usr', :'pwd', :'db'). Cada SELECT genera el CREATE solo si no existe (WHERE NOT EXISTS)
# y \gexec lo ejecuta. Así el script se puede correr muchas veces sin error (es "idempotente").
psql_admin -v usr="$DB_USER" -v pwd="$DB_PASSWORD" -v db="$DB_NAME" <<'SQL'
SELECT format('CREATE ROLE %I LOGIN PASSWORD %L', :'usr', :'pwd')
 WHERE NOT EXISTS (SELECT 1 FROM pg_roles WHERE rolname = :'usr') \gexec
SELECT format('CREATE DATABASE %I OWNER %I', :'db', :'usr')
 WHERE NOT EXISTS (SELECT 1 FROM pg_database WHERE datname = :'db') \gexec
SQL
ok "Rol y base listos"

# --- 4. Migraciones Flyway ---
if $MIGRAR; then
  requiere java
  info "Aplicando migraciones de Flyway..."
  # Classpath del backend (Flyway + driver de PostgreSQL), calculado por Maven y guardado en caché.
  CLASSPATH_FILE="$BACKEND_DIR/target/classpath-migracion.txt"
  # Se recalcula si el archivo no existe/está vacío (-s) o si pom.xml es más nuevo (-nt) que el archivo.
  if [ ! -s "$CLASSPATH_FILE" ] || [ "$BACKEND_DIR/pom.xml" -nt "$CLASSPATH_FILE" ]; then
    mkdir -p "$BACKEND_DIR/target"
    (cd "$BACKEND_DIR" && "$MVN" -q dependency:build-classpath \
        -Dmdep.includeScope=runtime -Dmdep.outputFile="$CLASSPATH_FILE")
  fi
  # Programa Java de un solo archivo que llama a la API de Flyway (no arranca Spring Boot).
  SALIDA_MIGRACION="$(mktemp)"                 # archivo temporal con la salida, para analizar errores
  trap 'rm -f "$SALIDA_MIGRACION"' EXIT        # borra el temporal al salir del script, pase lo que pase
  set +e                                       # desactiva temporalmente "cortar ante error" para capturar el código
  java -cp "$(cat "$CLASSPATH_FILE")" "$SCRIPT_DIR/Migrar.java" \
      "$DB_URL" "$DB_USER" "$DB_PASSWORD" "$SQL_DIR" 2>&1 \
    | grep -v -E '^(SLF4J|WARNING: )' | tee "$SALIDA_MIGRACION"
  estado_java=${PIPESTATUS[0]}                 # código de salida de java (el primer comando del pipe)
  set -e
  if [ "$estado_java" -ne 0 ]; then
    error "Falló la carga de los scripts SQL (ver mensaje arriba)."
    if grep -qi "checksum mismatch" "$SALIDA_MIGRACION"; then
      echo "   Se modificó un script V__ que ya estaba aplicado en la base. Opciones:"
      echo "     - Volver el archivo a como estaba y poner el cambio en un script nuevo (V4__..., V5__...)."
      echo "     - En desarrollo, recrear la base desde cero: ./script/db.sh --reset"
    fi
    exit 1
  fi
  ok "Scripts SQL aplicados"

  info "Scripts aplicados en la base:"
  psql_app -c "SELECT coalesce(version, 'R') AS version, description AS descripcion, script AS archivo,
                      installed_on::timestamp(0) AS aplicado, success AS ok
                 FROM flyway_schema_history ORDER BY installed_rank;"
fi

ok "Base de datos '$DB_NAME' lista. Conexión: $DB_URL (usuario $DB_USER)"
