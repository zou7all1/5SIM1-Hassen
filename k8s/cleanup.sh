#!/usr/bin/env bash
# Keeps the 3 newest versions of an image and deletes the older ones, to save disk space.
set -uo pipefail
image="$1"
docker images "$image" --format '{{.Tag}}' | grep '^build-' | sort -t- -k2 -n | head -n -3 | while read -r tag; do
    docker rmi "$image:$tag" < /dev/null || true
    docker exec k3s ctr images rm "docker.io/$image:$tag" < /dev/null || true
done
docker image prune -f < /dev/null || true
