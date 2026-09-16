#!/usr/bin/env bash
# Deploy or update the smarthome Swarm stack.
# Run from any cwd; resolves the repo root from this script's location.
# docker stack deploy does not load .env automatically — this script does.

set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "${ROOT}"

if [[ -f .env ]]; then
  set -a
  # shellcheck disable=SC1091
  source .env
  set +a
else
  echo "warning: ${ROOT}/.env not found; using shell env and stack defaults" >&2
fi

export APP_IMAGE="${APP_IMAGE:-ghcr.io/lii636/smart-home-manager-dev:latest}"

docker stack deploy -c docker-stack.yml smarthome

echo
docker service ls
echo
echo "Published entrypoints (manager):"
echo "  app     http://<manager>:80"
echo "  prom    http://<manager>:9090"
