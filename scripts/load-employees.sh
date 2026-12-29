#!/usr/bin/env bash
# Cách dùng: scripts/load-employees.sh [--force]
set -euo pipefail
export MSYS_NO_PATHCONV=1

cd "$(dirname "$0")/.."
docker compose up -d --wait mysql
docker compose exec -T mysql bash /opt/order-hub/load-employees.sh "$@"
