#!/usr/bin/env bash
# 1. Scale app to 0 — scrape fails / RPS drops.
# 2. Scale app back to 2 — metrics recover.

set -euo pipefail

STACK="${1:-smarthome}"
SERVICE="${STACK}_app"

echo "=== before ==="
docker service ls --filter "name=${STACK}"

echo
echo "Scaling ${SERVICE} to 0 (app outage)..."
docker service scale "${SERVICE}=0"

sleep 20
docker service ls --filter "name=${STACK}"

echo
echo "Scaling ${SERVICE} to 2 (recovery)..."
docker service scale "${SERVICE}=2"

echo
echo "Optional extra drills:"
echo "  docker service scale ${STACK}_db=0    # API/readiness fail; then scale back to 1"
echo "  docker service scale ${STACK}_db=1"
echo "  wrk -t2 -c20 -d30s http://127.0.0.1/actuator/health"
