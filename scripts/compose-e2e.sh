#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$ROOT_DIR"

source "$ROOT_DIR/scripts/lib/log.sh"
LOG_MODULE="${LOG_MODULE:-ops.e2e}"

WAIT_TIMEOUT="${WAIT_TIMEOUT:-300}"
REQUIRED_ENV_KEYS=(POSTGRES_DB POSTGRES_USER POSTGRES_PASSWORD ADMIN_USERNAME ADMIN_PASSWORD)

env_file_has_required_keys() {
  local file="$1" key value
  for key in "${REQUIRED_ENV_KEYS[@]}"; do
    value="$(grep -E "^${key}=" "$file" 2>/dev/null | tail -n1 | cut -d= -f2- || true)"
    if [[ -z "$value" ]]; then
      return 1
    fi
  done
  return 0
}

require_env_file() {
  local file="$1"
  if [[ ! -f "$file" ]]; then
    log_error "Env file '${file}' not found."
    exit 1
  fi
}

resolve_env_file() {
  if [[ -n "${ENV_FILE:-}" ]]; then
    require_env_file "$ENV_FILE"
    printf '%s\n' "$ENV_FILE"
    return 0
  fi

  local project pg_volume
  project="${COMPOSE_PROJECT_NAME:-$(basename "$ROOT_DIR" | tr '[:upper:]' '[:lower:]')}"
  pg_volume="${project}_pgdata"

  if docker volume inspect "$pg_volume" >/dev/null 2>&1; then
    if [[ ! -f .env ]] || ! env_file_has_required_keys .env; then
      log_error "Project Postgres volume '${pg_volume}' exists, but .env is missing or incomplete."
      log_error "Required keys: ${REQUIRED_ENV_KEYS[*]}"
      log_error "Provide a matching .env (do not use .env.example against an existing volume)."
      exit 1
    fi
    printf '%s\n' .env
    return 0
  fi

  require_env_file .env.example
  printf '%s\n' .env.example
}

log_info "Resolving env file"
ENV_FILE="$(resolve_env_file)"
log_info "Using env file=${ENV_FILE}"
COMPOSE=(docker compose --env-file "$ENV_FILE")

env_value() {
  local key="$1"
  grep -E "^${key}=" "$ENV_FILE" 2>/dev/null | tail -n1 | cut -d= -f2- || true
}

ADMIN_USERNAME="$(env_value ADMIN_USERNAME)"
ADMIN_PASSWORD="$(env_value ADMIN_PASSWORD)"
if [[ -z "$ADMIN_USERNAME" || -z "$ADMIN_PASSWORD" ]]; then
  log_error "ADMIN_USERNAME/ADMIN_PASSWORD missing in env file '${ENV_FILE}'."
  exit 1
fi

resolve_postman() {
  if [[ -n "${POSTMAN_BIN:-}" && -x "${POSTMAN_BIN}" ]]; then
    printf '%s\n' "$POSTMAN_BIN"
    return 0
  fi

  if [[ -x /usr/local/bin/postman ]]; then
    printf '%s\n' /usr/local/bin/postman
    return 0
  fi
  if command -v postman >/dev/null 2>&1; then
    local resolved
    resolved="$(command -v postman)"
    case "$resolved" in
      */snap/*)
        return 1
        ;;
    esac
    printf '%s\n' "$resolved"
    return 0
  fi
  return 1
}

if ! POSTMAN="$(resolve_postman)"; then
  log_error "Postman CLI not found. Install with: curl -o- https://dl-cli.pstmn.io/install/unix.sh | sh"
  log_error "If a Postman desktop snap is on PATH, set POSTMAN_BIN to the CLI binary."
  exit 1
fi
log_debug "Postman CLI=${POSTMAN}"

dump_diagnostics() {
  log_error "Dumping Compose status and recent service logs (diagnostics)"
  "${COMPOSE[@]}" ps -a >&2 || true
  "${COMPOSE[@]}" logs --no-color --tail=200 >&2 || true
}

cleanup() {
  log_debug "Tearing down Compose stack"
  "${COMPOSE[@]}" down --remove-orphans >/dev/null 2>&1 || true
}
trap cleanup EXIT

log_info "Starting Compose stack env=${ENV_FILE} wait_timeout=${WAIT_TIMEOUT}s"
set +e
"${COMPOSE[@]}" up -d --build --wait --wait-timeout "$WAIT_TIMEOUT"
up_status=$?
set -e
if [[ "$up_status" -ne 0 ]]; then
  log_error "Compose failed to become healthy exit=${up_status}"
  dump_diagnostics
  exit "$up_status"
fi

log_info "Running Postman e2e collection bin=${POSTMAN}"
set +e
"$POSTMAN" collection run postman/e2e.collection.json \
  --env-var "adminUsername=${ADMIN_USERNAME}" \
  --env-var "adminPassword=${ADMIN_PASSWORD}"
status=$?
set -e

if [[ "$status" -ne 0 ]]; then
  log_error "E2E failed exit=${status}"
  dump_diagnostics
  exit "$status"
fi

log_info "E2E passed"
