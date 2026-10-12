#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$ROOT_DIR"

source "$ROOT_DIR/scripts/lib/log.sh"
LOG_MODULE="${LOG_MODULE:-ops.deploy}"

WAIT_TIMEOUT="${WAIT_TIMEOUT:-300}"
SMOKE_URL="${SMOKE_URL:-http://127.0.0.1/actuator/health}"
REQUIRED_ENV_KEYS=(POSTGRES_DB POSTGRES_USER POSTGRES_PASSWORD ADMIN_USERNAME ADMIN_PASSWORD)

DEFAULT_IMAGE_REPO="ghcr.io/lii636/smart-home-manager-dev"

TAG=""
SSH_TARGET=""
REMOTE_DIR=""
SKIP_LOGIN=0
ENV_FILE_ARG=""

usage() {
  cat <<'EOF'
Usage: ./scripts/deploy.sh --tag <sha> [options]
       APP_IMAGE=ghcr.io/...:<tag> ./scripts/deploy.sh [options]

Deploy the Compose stack from a published app image (no local rebuild).

Options:
  --tag <sha>           Image tag (commit SHA). Sets
                        APP_IMAGE=ghcr.io/lii636/smart-home-manager-dev:<sha>
  --ssh <user@host>     Run this script on a remote LAN host over SSH
  --remote-dir <path>   Project directory on the remote host (required with --ssh)
  --env-file <path>     Compose env file (default: resolve .env / .env.example)
  --skip-login          Do not attempt docker login to ghcr.io
  -h, --help            Show this help

Environment:
  APP_IMAGE             Full image reference (used when --tag is omitted)
  ENV_FILE              Same as --env-file
  WAIT_TIMEOUT          Compose --wait timeout in seconds (default: 300)
  SMOKE_URL             HTTP check after up (default: http://127.0.0.1/actuator/health)
  GHCR_USER / GHCR_TOKEN  If both set and login is not skipped, docker login ghcr.io
EOF
}

while [[ $# -gt 0 ]]; do
  case "$1" in
    --tag)
      TAG="${2:?--tag requires a value}"
      shift 2
      ;;
    --ssh)
      SSH_TARGET="${2:?--ssh requires user@host}"
      shift 2
      ;;
    --remote-dir)
      REMOTE_DIR="${2:?--remote-dir requires a path}"
      shift 2
      ;;
    --env-file)
      ENV_FILE_ARG="${2:?--env-file requires a path}"
      shift 2
      ;;
    --skip-login)
      SKIP_LOGIN=1
      shift
      ;;
    -h|--help)
      usage
      exit 0
      ;;
    *)
      echo "Unknown option: $1" >&2
      usage >&2
      exit 1
      ;;
  esac
done

if [[ -n "$ENV_FILE_ARG" ]]; then
  ENV_FILE="$ENV_FILE_ARG"
fi

# --- SSH target: re-invoke the same script on the LAN host ---
if [[ -n "$SSH_TARGET" ]]; then
  if [[ -z "$REMOTE_DIR" ]]; then
    log_error "--ssh requires --remote-dir <path> on the remote host"
    exit 1
  fi

  remote_cmd=(./scripts/deploy.sh)
  if [[ -n "$TAG" ]]; then
    remote_cmd+=(--tag "$TAG")
  fi
  if [[ -n "${ENV_FILE:-}" ]]; then
    remote_cmd+=(--env-file "$ENV_FILE")
  fi
  if [[ "$SKIP_LOGIN" -eq 1 ]]; then
    remote_cmd+=(--skip-login)
  fi

  remote_script="cd $(printf '%q' "$REMOTE_DIR") && "
  remote_script+="WAIT_TIMEOUT=$(printf '%q' "$WAIT_TIMEOUT") "
  remote_script+="SMOKE_URL=$(printf '%q' "$SMOKE_URL") "
  remote_script+="LOG_LEVEL=$(printf '%q' "${LOG_LEVEL:-INFO}") "
  remote_script+="LOG_FORMAT=$(printf '%q' "${LOG_FORMAT:-human}") "
  remote_script+="APP_IMAGE=$(printf '%q' "${APP_IMAGE:-}") "
  for arg in "${remote_cmd[@]}"; do
    remote_script+="$(printf '%q' "$arg") "
  done

  log_info "Deploying over SSH target=${SSH_TARGET} remote_dir=${REMOTE_DIR}"
  # shellcheck disable=SC2029
  ssh -o BatchMode=yes "$SSH_TARGET" "$remote_script"
  exit $?
fi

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

  if [[ -f .env ]] && env_file_has_required_keys .env; then
    printf '%s\n' .env
    return 0
  fi

  require_env_file .env.example
  printf '%s\n' .env.example
}

resolve_app_image() {
  if [[ -n "$TAG" ]]; then
    printf '%s\n' "${DEFAULT_IMAGE_REPO}:${TAG}"
    return 0
  fi
  if [[ -n "${APP_IMAGE:-}" ]]; then
    printf '%s\n' "$APP_IMAGE"
    return 0
  fi
  log_error "Set --tag <sha> or APP_IMAGE to a registry image (not smart-home-manager:local)."
  exit 1
}

maybe_ghcr_login() {
  if [[ "$SKIP_LOGIN" -eq 1 ]]; then
    log_debug "Skipping GHCR login (--skip-login)"
    return 0
  fi
  if [[ -z "${GHCR_USER:-}" || -z "${GHCR_TOKEN:-}" ]]; then
    log_debug "GHCR_USER/GHCR_TOKEN not set; assuming public pull or existing docker login"
    return 0
  fi
  log_info "Logging in to ghcr.io as ${GHCR_USER}"
  echo "$GHCR_TOKEN" | docker login ghcr.io -u "$GHCR_USER" --password-stdin
}

dump_diagnostics() {
  log_error "Dumping Compose status and recent service logs (diagnostics)"
  "${COMPOSE[@]}" ps -a >&2 || true
  "${COMPOSE[@]}" logs --no-color --tail=200 >&2 || true
}

log_info "Resolving env file"
ENV_FILE="$(resolve_env_file)"
log_info "Using env file=${ENV_FILE}"

export APP_IMAGE
APP_IMAGE="$(resolve_app_image)"
log_info "Using APP_IMAGE=${APP_IMAGE}"

if [[ "$APP_IMAGE" == "smart-home-manager:local" ]]; then
  log_error "Refusing to deploy the local default image name. Pass --tag or a registry APP_IMAGE."
  exit 1
fi

COMPOSE=(docker compose --env-file "$ENV_FILE")

maybe_ghcr_login

log_info "Pulling images (no build)"
set +e
"${COMPOSE[@]}" pull
pull_status=$?
set -e
if [[ "$pull_status" -ne 0 ]]; then
  if docker image inspect "$APP_IMAGE" >/dev/null 2>&1; then
    log_warn "Compose pull failed exit=${pull_status}; APP_IMAGE already present locally, continuing"
  else
    log_error "Compose pull failed exit=${pull_status} and APP_IMAGE is not available locally"
    log_error "For a private GHCR package, run: docker login ghcr.io  (or set GHCR_USER and GHCR_TOKEN)"
    dump_diagnostics
    exit "$pull_status"
  fi
fi

log_info "Starting Compose stack env=${ENV_FILE} wait_timeout=${WAIT_TIMEOUT}s (no-build)"
set +e
"${COMPOSE[@]}" up -d --no-build --wait --wait-timeout "$WAIT_TIMEOUT"
up_status=$?
set -e
if [[ "$up_status" -ne 0 ]]; then
  log_error "Compose failed to become healthy exit=${up_status}"
  dump_diagnostics
  exit "$up_status"
fi

log_info "Smoke check url=${SMOKE_URL}"
set +e
smoke_body="$(curl -fsS --max-time 15 "$SMOKE_URL")"
smoke_status=$?
set -e
if [[ "$smoke_status" -ne 0 ]]; then
  log_error "Smoke check failed exit=${smoke_status} url=${SMOKE_URL}"
  dump_diagnostics
  exit "$smoke_status"
fi
log_info "Smoke check ok body=${smoke_body}"

log_info "Compose service status"
"${COMPOSE[@]}" ps

log_info "Deploy complete APP_IMAGE=${APP_IMAGE}"
