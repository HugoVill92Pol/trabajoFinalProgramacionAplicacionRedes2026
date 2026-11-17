#!/usr/bin/env bash
# Muestra en vivo los logs del proyecto mientras está levantado (Ctrl+C para salir; la aplicación sigue corriendo).
#
# Uso:
#   ./script/logs.sh               Llamadas HTTP a la API (logs/accesos.log), con colores según el estado
#   ./script/logs.sh backend       Salida completa del backend (Spring Boot, SQL, errores)
#   ./script/logs.sh frontend      Salida del servidor de desarrollo de Angular
#   ./script/logs.sh todo          Todo junto: llamadas, backend y frontend
#   ./script/logs.sh errores       Solo las llamadas que respondieron 4xx o 5xx
#
# Formato de cada llamada:  fecha hora  IP  "MÉTODO /url HTTP/1.1"  estado  tamaño  duración
set -euo pipefail
source "$(dirname "$0")/config.sh"

MODO="${1:-llamadas}"   # primer argumento: qué log mostrar (por defecto "llamadas")
mkdir -p "$LOGS_DIR"

# Colorea cada línea del log de accesos según el código de estado HTTP.
colorear() {
  awk '{
    estado = "";
    for (i = 1; i <= NF; i++) if ($i ~ /HTTP\/[0-9.]+"$/) { estado = $(i+1); break }
    if      (estado ~ /^5/) color = "\033[1;31m";   # rojo: error del servidor
    else if (estado ~ /^4/) color = "\033[33m";     # amarillo: error del cliente (401, 403, 404, 400...)
    else if (estado ~ /^3/) color = "\033[36m";     # cian: redirección
    else if (estado ~ /^2/) color = "\033[32m";     # verde: OK
    else                    color = "";
    print color $0 "\033[0m"; fflush();
  }'
}

# Filtra las líneas del log de accesos y deja pasar solo las de estado 4xx o 5xx.
solo_errores() {
  awk '{ for (i = 1; i <= NF; i++) if ($i ~ /HTTP\/[0-9.]+"$/) { if ($(i+1) ~ /^[45]/) { print; fflush() } break } }'
}

# Muestra un aviso si el backend no está escuchando en su puerto (el log no va a avanzar).
avisar_si_no_corre() {
  if ! puerto_en_uso "$BACKEND_PORT"; then
    aviso "El backend no está corriendo en el puerto $BACKEND_PORT. Levantalo con ./script/levantar.sh"
  fi
}

# tail -F: muestra las últimas líneas y sigue mostrando las nuevas a medida que se escriben
# (la F mayúscula sigue funcionando aunque el archivo se recree). touch crea el archivo si no existe.
case "$MODO" in
  llamadas|accesos)
    avisar_si_no_corre
    touch "$LOG_ACCESOS"
    info "Llamadas a la API ($LOG_ACCESOS). Ctrl+C para salir."
    tail -n 20 -F "$LOG_ACCESOS" | colorear
    ;;
  errores)
    avisar_si_no_corre
    touch "$LOG_ACCESOS"
    info "Llamadas con error 4xx/5xx. Ctrl+C para salir."
    tail -n 200 -F "$LOG_ACCESOS" | solo_errores | colorear
    ;;
  backend)
    avisar_si_no_corre
    touch "$LOG_BACKEND"
    info "Log del backend ($LOG_BACKEND). Ctrl+C para salir."
    tail -n 50 -F "$LOG_BACKEND"
    ;;
  frontend)
    touch "$LOG_FRONTEND"
    info "Log del frontend ($LOG_FRONTEND). Ctrl+C para salir."
    tail -n 50 -F "$LOG_FRONTEND"
    ;;
  todo)
    avisar_si_no_corre
    touch "$LOG_ACCESOS" "$LOG_BACKEND" "$LOG_FRONTEND"
    info "Todos los logs. Ctrl+C para salir."
    # tail muestra "==> archivo <==" cada vez que cambia de archivo.
    tail -n 10 -F "$LOG_ACCESOS" "$LOG_BACKEND" "$LOG_FRONTEND"
    ;;
  -h|--help)
    sed -n '2,/^set /p' "$0" | grep '^#' | sed 's/^# \{0,1\}//'
    ;;
  *)
    error "Modo desconocido: $MODO (usá --help)"; exit 1 ;;
esac
