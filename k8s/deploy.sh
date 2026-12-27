#!/usr/bin/env bash
# Deploys the application to a small Kubernetes cluster (k3s) that runs in one Docker container.
# Uses the images already on this computer. Result: http://localhost:30080
set -euo pipefail
cd "$(dirname "$0")"

K3S_IMAGE=rancher/k3s:v1.33.3-k3s1
IMAGES=(
    zou7all/mysql:8.0
    zou7all/ismailhassen-5sim1-appgestiondesprojets:latest
    zou7all/ismailhassen-5sim1-frontend:latest
)
kube() { docker exec -i k3s kubectl "$@"; }

if [ -z "$(docker ps -q --filter name='^k3s$')" ]; then
    available=$(awk '/MemAvailable/ {print int($2 / 1024)}' /proc/meminfo)
    if [ "$available" -lt 1800 ]; then
        echo "ERROR: Kubernetes needs about 1800 MB of free memory, but only $available MB is available."
        echo "Give WSL more memory, or stop SonarQube, then try again."
        exit 1
    fi
    if [ -n "$(docker ps -aq --filter name='^k3s$')" ]; then
        docker start k3s
    else
        docker run -d --name k3s --hostname k3s --privileged \
            --tmpfs /run --tmpfs /var/run -v k3s-data:/var/lib/rancher/k3s \
            -p 30080:30080 "$K3S_IMAGE" \
            server --disable=traefik,servicelb,metrics-server
    fi
fi

echo "Waiting for the cluster..."
for i in $(seq 1 60); do
    if kube get nodes 2>/dev/null | grep -q ' Ready'; then break; fi
    if [ "$i" = 60 ]; then docker logs --tail 40 k3s; exit 1; fi
    sleep 3
done

echo "Copying the images into the cluster..."
platform=()
if docker save --help | grep -q -- --platform; then platform=(--platform linux/amd64); fi
for image in "${IMAGES[@]}"; do
    docker save "${platform[@]}" "$image" | docker exec -i k3s ctr images import -
done

diagnose() {
    kube get pods -o wide
    kube get events --sort-by=.lastTimestamp | tail -20
    kube logs "deployment/$1" --tail=40 || true
    exit 1
}
kube apply -f - < mysql.yaml
kube rollout status deployment/mysql --timeout=300s || diagnose mysql
for app in backend frontend; do
    kube apply -f - < "$app.yaml"
    kube rollout restart "deployment/$app"   # use the image that was just built
    kube rollout status "deployment/$app" --timeout=300s || diagnose "$app"
done

kube get nodes,pods,services
for i in $(seq 1 20); do
    if curl -fsS http://localhost:30080/entreprise/all; then
        echo; echo "Kubernetes is ready: http://localhost:30080"
        exit 0
    fi
    sleep 3
done
echo "The application does not answer on port 30080."
diagnose backend
