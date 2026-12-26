#!/usr/bin/env bash
# #21 (BL-21): deletes all data of the LOCAL demo database and loads scripts/demo-data.sql.
# Usage: scripts/reset-demo-data.sh [container]
# Without an argument it uses the running Compose database or the container "helpdesk-db" of the setup guide.
set -euo pipefail
cd "$(dirname "$0")/.."

compose_db=$(docker compose ps -q db 2>/dev/null || true)
single_db=$(docker ps -q --filter 'name=^helpdesk-db$')
container="${1:-}"

if [ -z "$container" ]; then
    if [ -n "$compose_db" ] && [ -n "$single_db" ]; then
        echo "Two databases are running. Name the one to reset:" >&2
        echo "  scripts/reset-demo-data.sh helpdesk-db" >&2
        echo "  scripts/reset-demo-data.sh $(docker inspect -f '{{.Name}}' "$compose_db" | tr -d /)" >&2
        exit 1
    fi
    container="${compose_db:-$single_db}"
fi
if [ -z "$container" ]; then
    echo "No local database is running. Start it first (docs/operations/setup-guide.md)." >&2
    exit 1
fi

# User and database name come from the container itself, so no password is needed here.
run_psql() {
    docker exec -i "$container" sh -c 'exec psql -X -q -v ON_ERROR_STOP=1 -U "$POSTGRES_USER" -d "$POSTGRES_DB" "$@"' psql "$@"
}

ready=$(run_psql -At -c "SELECT count(*) FROM information_schema.columns
    WHERE table_name = 'ticket_audit' AND column_name = 'new_value'" < /dev/null)
if [ "$ready" != "1" ]; then
    echo "The tables are missing or old. Start the application once, so that Flyway creates them." >&2
    exit 1
fi

# One transaction: if a line fails, the old data stays.
run_psql --single-transaction < scripts/demo-data.sql
run_psql -c "SELECT status, count(*) AS tickets FROM tickets GROUP BY status ORDER BY status" < /dev/null
echo "Demo data loaded."
