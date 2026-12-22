#!/usr/bin/env bash
# Starts an image, files a grievance through the API and checks the answer.
# Usage: scripts/smoke-test.sh <image>
set -euo pipefail

image=${1:?usage: $0 <image>}
container=$(docker run -d -P "$image")
trap 'docker rm -f "$container" >/dev/null' EXIT

base="http://$(docker port "$container" 8080/tcp | head -1 | sed 's/0\.0\.0\.0/localhost/')"

for _ in $(seq 1 45); do
  curl -fs "$base/actuator/health/readiness" >/dev/null 2>&1 && break
  sleep 1
done
curl -fsS "$base/actuator/health/readiness" >/dev/null || { docker logs "$container"; exit 1; }

response=$(curl -fsS "$base/api/grievances" -H 'Content-Type: application/json' \
  -d '{"category":"Streetlight","description":"Not working","ward":"Ward 4"}')
grep -q '"status":"OPEN"' <<<"$response" || { echo "Unexpected response: $response"; exit 1; }
echo "Smoke test passed: $image"
