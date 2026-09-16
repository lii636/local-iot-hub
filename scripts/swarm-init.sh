#!/usr/bin/env bash
# Initialize Swarm on this Ubuntu manager (single-node is valid for the course).
# Optional: ./scripts/swarm-init.sh <advertise-addr>
# A second worker is not provisioned here; the join token is printed for you.

set -euo pipefail

ADVERTISE="${1:-}"

state="$(docker info --format '{{.Swarm.LocalNodeState}}' 2>/dev/null || true)"
if [[ "${state}" == "active" ]]; then
  echo "Swarm already active on this node."
else
  if [[ -n "${ADVERTISE}" ]]; then
    docker swarm init --advertise-addr "${ADVERTISE}"
  else
    docker swarm init
  fi
fi

echo
echo "Nodes:"
docker node ls

echo
echo "To add a worker VM, run this on the worker:"
docker swarm join-token worker

echo
echo "Then deploy from the repo root on this manager:"
echo "  cp -n .env.example .env   # edit credentials"
echo "  ./scripts/deploy-stack.sh"
