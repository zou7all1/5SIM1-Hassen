#!/usr/bin/env bash
# Deploys one part of the application. Usage: deploy.sh backend|frontend IMAGE_TAG
set -euo pipefail
cd "$(dirname "$0")"

app="$1"
tag="$2"
case "$app" in
    backend)  image=zou7all/ismailhassen-5sim1-appgestiondesprojets ;;
    frontend) image=zou7all/ismailhassen-5sim1-frontend ;;
    *) echo "Usage: deploy.sh backend|frontend IMAGE_TAG"; exit 1 ;;
esac
kube() { docker exec -i k3s kubectl "$@"; }

bash cluster.sh
bash load-image.sh "$image:$tag"

# The files say "latest"; the exact version is used here, so Kubernetes sees a new one.
sed "s#image: docker.io/$image:.*#image: docker.io/$image:$tag#" "$app.yaml" | kube apply -f -

if ! kube rollout status "deployment/$app" --timeout=300s; then
    kube get pods -o wide
    kube logs "deployment/$app" --tail=40 || true
    echo "The new version does not start. Going back to the previous one."
    kube rollout undo "deployment/$app" || true
    exit 1
fi
kube get pods -o wide
