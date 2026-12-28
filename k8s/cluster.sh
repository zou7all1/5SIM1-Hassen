#!/usr/bin/env bash
# Makes sure the Kubernetes cluster (k3s, in one Docker container) is running and ready.
set -euo pipefail

if [ -z "$(docker ps -aq --filter name='^k3s$')" ]; then
    # Left: port on this computer. Right: port of the Kubernetes service.
    docker create --name k3s --hostname k3s --privileged --restart unless-stopped \
        --tmpfs /run --tmpfs /var/run -v k3s-data:/var/lib/rancher/k3s \
        -p 4200:30080 -p 30080:30080 -p 8081:30081 \
        -p 9000:30900 -p 9090:30090 -p 3000:30300 \
        rancher/k3s:v1.33.3-k3s1 \
        server --disable=traefik,servicelb,metrics-server --disable-network-policy
    # The cluster remembers this node's password, so a new container must reuse it.
    if [ -n "${NODE_FILES:-}" ]; then docker cp "$NODE_FILES" k3s:/etc/; fi
fi
if [ -z "$(docker ps -q --filter name='^k3s$')" ]; then docker start k3s; fi

echo "Waiting for Kubernetes..."
for i in $(seq 1 60); do
    if docker exec k3s kubectl get nodes 2>/dev/null | grep -q ' Ready'; then
        echo "Kubernetes is ready."
        exit 0
    fi
    sleep 3
done
docker logs --tail 40 k3s
exit 1
