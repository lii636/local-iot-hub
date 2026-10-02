#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$ROOT_DIR"

ENV_FILE="${ENV_FILE:-.env.example}"
COMPOSE=(docker compose --env-file "$ENV_FILE")
WAIT_TIMEOUT="${WAIT_TIMEOUT:-300}"

resolve_postman() {
  if [[ -n "${POSTMAN_BIN:-}" && -x "${POSTMAN_BIN}" ]]; then
    printf '%s\n' "$POSTMAN_BIN"
    return 0
  fi
  # Official CLI install path (preferred over a desktop snap named "postman").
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
  echo "Postman CLI not found. Install with: curl -o- https://dl-cli.pstmn.io/install/unix.sh | sh" >&2
  echo "If a Postman desktop snap is on PATH, set POSTMAN_BIN to the CLI binary." >&2
  exit 1
fi

cleanup() {
  "${COMPOSE[@]}" down -v --remove-orphans >/dev/null 2>&1 || true
}
trap cleanup EXIT

echo "Starting Compose stack (wait-timeout=${WAIT_TIMEOUT}s)..."
"${COMPOSE[@]}" up -d --wait --wait-timeout "$WAIT_TIMEOUT"

echo "Running Postman e2e collection with ${POSTMAN}..."
set +e
"$POSTMAN" collection run postman/e2e.collection.json
status=$?
set -e

if [[ "$status" -ne 0 ]]; then
  echo "E2E failed (exit ${status}). Dumping Compose status and recent logs..." >&2
  "${COMPOSE[@]}" ps >&2 || true
  "${COMPOSE[@]}" logs --no-color --tail=200 >&2 || true
  exit "$status"
fi

echo "E2E passed."
