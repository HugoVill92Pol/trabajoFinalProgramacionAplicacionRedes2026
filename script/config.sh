#!/usr/bin/env bash
# Configuración compartida por los scripts de esta carpeta.
# No se ejecuta directamente: los otros scripts la cargan con "source".
# Cada valor se puede cambiar con una variable de entorno antes de llamar al script,
# por ejemplo: DB_PORT=5433 ./script/db.sh

# Rutas del proyecto (calculadas a partir de la ubicación de este archivo).
# Sintaxis "${VAR:-valor}": usa la variable de entorno VAR si está definida; si no, el valor por defecto.
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"   # carpeta script/
RAIZ="$(cd "$SCRIPT_DIR/.." && pwd)"                           # raíz del repositorio
BACKEND_DIR="$RAIZ/backend"
FRONTEND_DIR="$RAIZ/frontend"
SQL_DIR="${SQL_DIR:-$RAIZ/sql}"   # scripts SQL de la base (migraciones de Flyway)
LOGS_DIR="$RAIZ/logs"            # carpeta con los logs de backend y frontend
PIDS_DIR="$LOGS_DIR/pids"        # guarda el PID de cada proceso levantado, para poder detenerlo después

# Base de datos (los mismos valores por defecto que backend/src/main/resources/application.yml).
DB_HOST="${DB_HOST:-localhost}"
DB_PORT="${DB_PORT:-5432}"
DB_NAME="${DB_NAME:-biblioteca}"
DB_USER="${DB_USER:-biblioteca}"
DB_PASSWORD="${DB_PASSWORD:-biblioteca}"

# Superusuario de PostgreSQL local, usado solo para crear el rol y la base.
# En Postgres.app el superusuario es el usuario de macOS.
PG_SUPERUSER="${PG_SUPERUSER:-$USER}"

# Puertos de la aplicación.
BACKEND_PORT="${BACKEND_PORT:-8080}"
FRONTEND_PORT="${FRONTEND_PORT:-4200}"

# Archivos de log.
LOG_BACKEND="$LOGS_DIR/backend.log"
LOG_FRONTEND="$LOGS_DIR/frontend.log"
LOG_ACCESOS="$LOGS_DIR/accesos.log"   # una línea por cada llamada HTTP a la API

# Datos que lee el backend (Spring Boot toma estas variables de entorno).
export DB_URL="jdbc:postgresql://$DB_HOST:$DB_PORT/$DB_NAME"
export DB_USER DB_PASSWORD
# Ojo: PORT (puerto del backend) NO se exporta acá, porque Angular también lee PORT
# y terminaría usando 8080. levantar.sh se lo pasa solo al backend.

# Usa Maven instalado si existe; si no, el wrapper del proyecto.
if command -v mvn >/dev/null 2>&1; then MVN="mvn"; else MVN="$BACKEND_DIR/mvnw"; fi

# --- Utilidades ---
# Funciones para imprimir mensajes con color (códigos ANSI): azul = info, verde = ok, amarillo = aviso, rojo = error.
info()  { printf '\033[1;34m==>\033[0m %s\n' "$*"; }
ok()    { printf '\033[1;32m✔\033[0m  %s\n' "$*"; }
aviso() { printf '\033[1;33m!\033[0m  %s\n' "$*"; }
error() { printf '\033[1;31m✘\033[0m  %s\n' "$*" >&2; }

# Verifica que existan los comandos indicados (ej: requiere psql java); si falta alguno, aborta.
requiere() {
  for cmd in "$@"; do
    if ! command -v "$cmd" >/dev/null 2>&1; then
      error "No se encontró el comando '$cmd'. Instalalo antes de continuar."
      exit 1
    fi
  done
}

# Devuelve 0 si hay un proceso escuchando en el puerto indicado.
puerto_en_uso() { lsof -nP -iTCP:"$1" -sTCP:LISTEN >/dev/null 2>&1; }

# Devuelve 0 si la base acepta conexiones.
db_disponible() { pg_isready -h "$DB_HOST" -p "$DB_PORT" -q >/dev/null 2>&1; }
