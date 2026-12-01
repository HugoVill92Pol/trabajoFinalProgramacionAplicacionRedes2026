#!/usr/bin/env bash
# Levanta el proyecto en segundo plano: backend (Spring Boot, puerto 8080) y frontend (Angular, puerto 4200).
#
# La salida de cada uno queda en logs/backend.log y logs/frontend.log, y cada llamada HTTP a la API
# se registra en logs/accesos.log. Para verlos mientras corre: ./script/logs.sh
# Para detener todo: ./script/detener.sh
#
# Uso:
#   ./script/levantar.sh                  Backend y frontend
#   ./script/levantar.sh --backend        Solo el backend
#   ./script/levantar.sh --frontend       Solo el frontend
#   ./script/levantar.sh --logs           Levanta y queda mostrando las llamadas a la API (Ctrl+C sale del log, la app sigue)
set -euo pipefail
source "$(dirname "$0")/config.sh"

# Opciones (según los argumentos):
LEVANTAR_BACKEND=true    # --frontend lo pone en false
LEVANTAR_FRONTEND=true   # --backend lo pone en false
SEGUIR_LOGS=false        # --logs: al final queda mostrando los logs en vivo

for arg in "$@"; do
  case "$arg" in
    --backend)  LEVANTAR_FRONTEND=false ;;
    --frontend) LEVANTAR_BACKEND=false ;;
    --logs)     SEGUIR_LOGS=true ;;
    -h|--help)  sed -n '2,/^set /p' "$0" | grep '^#' | sed 's/^# \{0,1\}//'; exit 0 ;;
    *) error "Opción desconocida: $arg (usá --help)"; exit 1 ;;
  esac
done

mkdir -p "$LOGS_DIR" "$PIDS_DIR"

# Cada proceso en segundo plano queda en su propio grupo de procesos,
# así detener.sh puede cerrar Maven/npm junto con los procesos hijos (java, ng).
set -m

# Espera hasta que el puerto esté escuchando. Si el proceso muere antes, muestra el final del log.
#   $1 nombre (backend/frontend)  $2 puerto  $3 PID del proceso  $4 archivo de log  $5 segundos máximos
# Devuelve error si el proceso muere antes (kill -0 solo comprueba si sigue vivo) o si se agota el tiempo.
esperar_puerto() {
  local nombre="$1" puerto="$2" pid="$3" log="$4" segundos="$5"
  printf '   Esperando a %s en el puerto %s' "$nombre" "$puerto"
  for _ in $(seq 1 "$segundos"); do
    if puerto_en_uso "$puerto"; then echo; return 0; fi
    if ! kill -0 "$pid" 2>/dev/null; then
      echo; error "$nombre terminó con error. Últimas líneas de $log:"
      tail -n 30 "$log" >&2
      rm -f "$PIDS_DIR/$nombre.pid"
      return 1
    fi
    printf '.'; sleep 1
  done
  echo; error "$nombre no respondió en ${segundos}s. Revisá $log"; return 1
}

# --- Backend ---
if $LEVANTAR_BACKEND; then
  requiere java
  if puerto_en_uso "$BACKEND_PORT"; then
    aviso "Ya hay algo escuchando en el puerto $BACKEND_PORT; no se levanta el backend."
  else
    if ! db_disponible; then
      error "PostgreSQL no responde en $DB_HOST:$DB_PORT. Ejecutá primero ./script/db.sh"
      exit 1
    fi

    # Log de accesos de Tomcat: una línea por llamada (fecha, IP, método y URL, estado, tamaño, duración).
    export SERVER_TOMCAT_ACCESSLOG_ENABLED=true
    export SERVER_TOMCAT_ACCESSLOG_DIRECTORY="$LOGS_DIR"
    export SERVER_TOMCAT_ACCESSLOG_PREFIX="accesos"
    export SERVER_TOMCAT_ACCESSLOG_SUFFIX=".log"
    export SERVER_TOMCAT_ACCESSLOG_ROTATE=false
    export SERVER_TOMCAT_ACCESSLOG_BUFFERED=false
    export SERVER_TOMCAT_ACCESSLOG_PATTERN='%{yyyy-MM-dd HH:mm:ss}t %a "%r" %s %b bytes %{ms}T ms'

    info "Levantando backend (los logs van a logs/backend.log)..."
    : > "$LOG_BACKEND"   # vacía el log anterior
    (cd "$BACKEND_DIR" && PORT="$BACKEND_PORT" exec nohup "$MVN" spring-boot:run) </dev/null >"$LOG_BACKEND" 2>&1 &
    # nohup + & : corre en segundo plano y sigue vivo aunque se cierre la terminal.
    # $! es el PID del último proceso lanzado; se guarda para que detener.sh pueda matarlo.
    echo $! > "$PIDS_DIR/backend.pid"
    esperar_puerto backend "$BACKEND_PORT" "$!" "$LOG_BACKEND" 180
    ok "Backend:    http://localhost:$BACKEND_PORT/api"
    ok "Swagger UI: http://localhost:$BACKEND_PORT/swagger-ui.html"
  fi
fi

# --- Frontend ---
if $LEVANTAR_FRONTEND; then
  requiere node npm
  if puerto_en_uso "$FRONTEND_PORT"; then
    aviso "Ya hay algo escuchando en el puerto $FRONTEND_PORT; no se levanta el frontend."
  else
    if [ ! -d "$FRONTEND_DIR/node_modules" ]; then
      info "Instalando dependencias del frontend (npm install, solo la primera vez)..."
      (cd "$FRONTEND_DIR" && npm install --no-audit --no-fund)
    fi
    info "Levantando frontend (los logs van a logs/frontend.log)..."
    : > "$LOG_FRONTEND"   # vacía el log anterior
    (cd "$FRONTEND_DIR" && unset PORT && NG_CLI_ANALYTICS=false exec nohup npm start -- --port "$FRONTEND_PORT") \
      </dev/null >"$LOG_FRONTEND" 2>&1 &
    echo $! > "$PIDS_DIR/frontend.pid"
    esperar_puerto frontend "$FRONTEND_PORT" "$!" "$LOG_FRONTEND" 180
    ok "Frontend:   http://localhost:$FRONTEND_PORT"
  fi
fi

echo
info "Ver las llamadas a la API:  ./script/logs.sh"
info "Detener todo:               ./script/detener.sh"

if $SEGUIR_LOGS; then
  echo
  exec "$SCRIPT_DIR/logs.sh"
fi
