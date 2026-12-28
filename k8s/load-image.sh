#!/usr/bin/env bash
# Copies a Docker image into the cluster, so it is not downloaded again.
set -euo pipefail
platform=()
if docker save --help | grep -q -- --platform; then platform=(--platform linux/amd64); fi
docker save "${platform[@]}" "$1" | docker exec -i k3s ctr images import -
