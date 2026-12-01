#!/usr/bin/env bash
# Detiene el backend y el frontend levantados con ./script/levantar.sh.
# La base de datos no se toca. Con Docker se detiene aparte: docker compose stop
#
# Uso:
#   ./script/detener.sh
set -uo pipefail
source "$(dirname "$0")/config.sh"

# Detiene un proceso levantado por levantar.sh.
#   $1 nombre (backend/frontend) -> se busca su PID en logs/pids/<nombre>.pid
#   $2 puerto -> se usa para confirmar que quedó libre
# Primero pide terminar amablemente (TERM), espera hasta 15 s y, si sigue vivo, lo fuerza (KILL).
detener() {
  local nombre="$1" puerto="$2" archivo="$PIDS_DIR/$1.pid"

  if [ -f "$archivo" ]; then
    local pid; pid="$(cat "$archivo")"   # PID guardado al levantar
    if kill -0 "$pid" 2>/dev/null; then
      info "Deteniendo $nombre (grupo de procesos $pid)..."
      # El "-" delante del PID envía la señal a todo el grupo (Maven + java, o npm + ng).
      kill -TERM -- "-$pid" 2>/dev/null || kill -TERM "$pid" 2>/dev/null
      for _ in $(seq 1 15); do kill -0 "$pid" 2>/dev/null || break; sleep 1; done
      kill -0 "$pid" 2>/dev/null && kill -KILL -- "-$pid" 2>/dev/null
      # El proceso hijo (java/ng) puede tardar unos segundos más en cerrar y liberar el puerto.
      for _ in $(seq 1 15); do puerto_en_uso "$puerto" || break; sleep 1; done
    fi
    rm -f "$archivo"
  fi

  # Por si quedó algún proceso escuchando en el puerto (por ejemplo, levantado a mano).
  if puerto_en_uso "$puerto"; then
    aviso "Sigue habiendo un proceso en el puerto $puerto; se cierra."
    lsof -nP -tiTCP:"$puerto" -sTCP:LISTEN | xargs kill -TERM 2>/dev/null
    sleep 2
  fi

  if puerto_en_uso "$puerto"; then
    error "No se pudo liberar el puerto $puerto."
  else
    ok "$nombre detenido"
  fi
}

detener frontend "$FRONTEND_PORT"
detener backend "$BACKEND_PORT"
