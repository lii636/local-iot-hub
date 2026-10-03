#!/usr/bin/env bash
# Shared ops logging library (fullstack logging contract).
#
# Centralized tree (gitignored; Compose bind-mounts ./logs → /app/logs):
#   logs/app/<module>.log   Spring SLF4J via logback-spring.xml
#                           modules: gateway device control state appliances
#                                    infrastructure exception other
#   logs/ops/<name>.log     this library (LOG_MODULE=ops.e2e → logs/ops/e2e.log)
#   web                     browser DevTools only (VITE_LOG_LEVEL / VITE_LOG_FORMAT)
#
# Units are architecture modules, not workflow steps. Raise verbosity with levels:
#   LOG_LEVEL=TRACE                         ops scripts
#   logging.level.manager=TRACE             whole Spring app
#   logging.level.manager.gateway=DEBUG     one app module
# Dual format: LOG_FORMAT=human|json (CI e2e sets json).
#
# Env for this lib:
#   LOG_MODULE   required before first log, e.g. ops.e2e
#   LOG_LEVEL    TRACE|DEBUG|INFO|WARN|ERROR  (default INFO)
#   LOG_FORMAT   human|json                   (default human)
#   LOG_PATH     root logs dir                (default $ROOT_DIR/logs or ./logs)
#
# Every line is appended to the module file and mirrored to stderr.

_log_level_num() {
  case "${1^^}" in
    TRACE) echo 10 ;;
    DEBUG) echo 20 ;;
    INFO)  echo 30 ;;
    WARN)  echo 40 ;;
    ERROR) echo 50 ;;
    *)     echo 30 ;;
  esac
}

_log_enabled() {
  local want have
  want="$(_log_level_num "$1")"
  have="$(_log_level_num "${LOG_LEVEL:-INFO}")"
  [[ "$want" -ge "$have" ]]
}

_log_resolve_path() {
  local root module_file
  if [[ -n "${LOG_PATH:-}" ]]; then
    root="$LOG_PATH"
  elif [[ -n "${ROOT_DIR:-}" ]]; then
    root="$ROOT_DIR/logs"
  else
    root="logs"
  fi

  if [[ -z "${LOG_MODULE:-}" ]]; then
    echo "LOG_MODULE is not set" >&2
    return 1
  fi

  case "$LOG_MODULE" in
    ops.*)
      module_file="${LOG_MODULE#ops.}"
      printf '%s\n' "$root/ops/${module_file}.log"
      ;;
    *)
      # Fallback: treat whole module as a single file under ops/
      printf '%s\n' "$root/ops/${LOG_MODULE}.log"
      ;;
  esac
}

_log_ts() {
  date -u +"%Y-%m-%dT%H:%M:%SZ"
}

_log_emit() {
  local level="$1"
  shift
  local msg="$*"
  local line file dir

  if ! _log_enabled "$level"; then
    return 0
  fi

  if [[ "${LOG_FORMAT:-human}" == "json" ]]; then
    # Minimal JSON; message escaped for quotes/backslashes/newlines.
    local escaped
    escaped="$(printf '%s' "$msg" | sed -e 's/\\/\\\\/g' -e 's/"/\\"/g' -e ':a;N;$!ba;s/\n/\\n/g')"
    line="$(printf '{"ts":"%s","level":"%s","module":"%s","msg":"%s"}' \
      "$(_log_ts)" "${level^^}" "$LOG_MODULE" "$escaped")"
  else
    line="$(printf '%s %-5s [%s] %s' "$(_log_ts)" "${level^^}" "$LOG_MODULE" "$msg")"
  fi

  file="$(_log_resolve_path)" || return 1
  dir="$(dirname "$file")"
  mkdir -p "$dir"
  printf '%s\n' "$line" >>"$file"
  printf '%s\n' "$line" >&2
}

log_trace() { _log_emit TRACE "$*"; }
log_debug() { _log_emit DEBUG "$*"; }
log_info()  { _log_emit INFO  "$*"; }
log_warn()  { _log_emit WARN  "$*"; }
log_error() { _log_emit ERROR "$*"; }
