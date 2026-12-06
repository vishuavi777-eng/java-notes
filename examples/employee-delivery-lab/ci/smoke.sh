#!/bin/sh
# Run from the example directory with a locally built APP_IMAGE.
set -eu
: "${APP_IMAGE:?Set APP_IMAGE to the tested local image}"
export APP_IMAGE
run_dir=$(mktemp -d)
run_id=$(basename "$run_dir" | tr '[:upper:]' '[:lower:]' | tr -cd 'a-z0-9')
export COMPOSE_PROJECT_NAME="employee-smoke-$run_id"
export APP_PORT=0

finish() {
    status=$?
    trap - EXIT
    if [ "$status" -ne 0 ]; then
        docker compose ps -a || true
        docker compose logs --no-color || true
    fi
    docker compose down --volumes || status=1
    rmdir "$run_dir" || status=1
    exit "$status"
}
trap finish EXIT
trap 'exit 130' INT
trap 'exit 143' TERM

docker compose config --quiet
docker compose up -d --no-build
address=$(docker compose port app 8080)
case "$address" in
    127.0.0.1:*) ;;
    *) echo "Unexpected published address: $address" >&2; exit 1 ;;
esac
base_url="http://$address"
attempt=0
until curl -fsS --max-time 3 "$base_url/actuator/health" >/dev/null 2>&1; do
    attempt=$((attempt + 1))
    if [ "$attempt" -ge 30 ]; then
        echo "App did not become healthy at $base_url" >&2
        exit 1
    fi
    sleep 1
done

body=$(curl -fsS --max-time 5 -X POST "$base_url/employees/42/views")
printf '%s\n' "$body" | python3 -c 'import json,sys; x=json.load(sys.stdin); assert x == {"employeeId":42,"views":1}, x'
body2=$(curl -fsS --max-time 5 -X POST "$base_url/employees/42/views")
printf '%s\n' "$body2" | python3 -c 'import json,sys; x=json.load(sys.stdin); assert x == {"employeeId":42,"views":2}, x'
printf 'Smoke test passed: %s; %s\n' "$body" "$body2"
