#!/usr/bin/env bash
# #47 (BL-48): deploy a built image to the test environment (Compose), then health and smoke checks.
# Usage: scripts/deploy-test.sh <image>
# The test environment is a separate Compose project with its own database, removed afterwards.
set -euo pipefail

export APP_IMAGE="${1:?usage: scripts/deploy-test.sh <image>}"
export APP_PORT="${APP_PORT:-8080}"
# Throwaway password of the throwaway database.
export POSTGRES_PASSWORD="${POSTGRES_PASSWORD:-$(openssl rand -hex 16)}"
cd "$(dirname "$0")/.."
compose=(docker compose -p helpdesk-test)

cleanup() {
    status=$?
    [ "$status" -eq 0 ] || "${compose[@]}" logs --no-color --tail 200 >&2 || true
    "${compose[@]}" down -v >/dev/null 2>&1 || true
    exit "$status"
}
trap cleanup EXIT

# --wait fails if a health check does not become healthy; --no-build keeps the released image.
"${compose[@]}" up -d --no-build --wait --wait-timeout 180
scripts/smoke-test.sh "http://localhost:$APP_PORT"
