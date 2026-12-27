#!/usr/bin/env bash
# #51 (BL-51): smoke test of a running application: health (with database), sign-in, create one ticket.
# Usage: scripts/smoke-test.sh [base-url]        default base URL: http://localhost:8080
# The user is a synthetic seed account. SMOKE_USER and SMOKE_PASSWORD can replace the defaults.
# Each run creates one ticket with the title "Smoke test <UTC time>".
set -euo pipefail

base="${1:-http://localhost:8080}"
base="${base%/}"
user="${SMOKE_USER:-requester1}"
password="${SMOKE_PASSWORD:-helpdesk-demo-only}"
run_id="smoke-$(date -u +%Y%m%dT%H%M%SZ)"
jar=$(mktemp)
page=$(mktemp)
trap 'rm -f "$jar" "$page"' EXIT

step=0
fail() {
    echo "FAIL (request $step): $1" >&2
    echo "Request ID for the application log: $run_id-$step" >&2
    exit 1
}
# call <curl arguments>: one request with the cookie jar and a request ID; prints "status redirect-url".
# The step counter is raised before each call, because the call itself runs in a subshell.
call() {
    curl -sS --max-time 15 -b "$jar" -c "$jar" -H "X-Request-Id: $run_id-$step" -o "$page" \
        -w '%{http_code} %{redirect_url}' "$@" || fail "no answer from $base"
}
csrf_token() {
    sed -n 's/.*name="_csrf"[^>]*value="\([^"]*\)".*/\1/p' "$page" | head -n 1
}

step=$((step + 1)); result=$(call "$base/actuator/health")
[ "${result%% *}" = "200" ] || fail "health returned HTTP ${result%% *} (503 means that the database is not reachable)"
grep -q '"status":"UP"' "$page" || fail "health status is not UP"
echo "ok  1 health is UP (application and database)"

step=$((step + 1)); result=$(call "$base/login")
[ "${result%% *}" = "200" ] || fail "login page returned HTTP ${result%% *}"
token=$(csrf_token)
[ -n "$token" ] || fail "no CSRF token in the login page"

step=$((step + 1)); result=$(call --data-urlencode "username=$user" --data-urlencode "password=$password" \
    --data-urlencode "_csrf=$token" "$base/login")
case "$result" in
    "302 "*/tickets) echo "ok  2 signed in as $user" ;;
    *) fail "sign-in was not accepted (HTTP ${result%% *}, redirect '${result#* }')" ;;
esac

step=$((step + 1)); result=$(call "$base/tickets/new")
[ "${result%% *}" = "200" ] || fail "ticket form returned HTTP ${result%% *}"
token=$(csrf_token)
[ -n "$token" ] || fail "no CSRF token in the ticket form"

step=$((step + 1)); result=$(call --data-urlencode "title=Smoke test ${run_id#smoke-}" \
    --data-urlencode "description=Created by scripts/smoke-test.sh" \
    --data-urlencode "category=SOFTWARE" --data-urlencode "requestType=SERVICE_REQUEST" \
    --data-urlencode "location=Remote / Online" --data-urlencode "_csrf=$token" "$base/tickets")
ticket_id=$(printf '%s' "${result#* }" | sed -n 's/.*[?&]created=\([0-9a-f-]\{36\}\)$/\1/p')
[ "${result%% *}" = "302" ] && [ -n "$ticket_id" ] || fail "ticket was not created (HTTP ${result%% *})"

step=$((step + 1)); result=$(call "$base/tickets/new?created=$ticket_id")
[ "${result%% *}" = "200" ] || fail "page after the creation returned HTTP ${result%% *}"
grep -q "$ticket_id" "$page" || fail "the new ticket $ticket_id is not shown to its requester"
echo "ok  3 ticket created and shown: $ticket_id"

echo "Smoke test passed ($base, request IDs $run_id-1 to $run_id-$step)."
