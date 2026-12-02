#!/usr/bin/env bash
set -Eeuo pipefail

image="${1:?image URI is required}"
region="${2:?AWS region is required}"

if [[ ! "$image" =~ ^[0-9]{12}\.dkr\.ecr\.[a-z0-9-]+\.amazonaws\.com/sonora-admin:[0-9a-f]{40}$ ]]; then
  echo "Invalid API ECR image URI." >&2
  exit 2
fi

if [[ ! "$region" =~ ^[a-z0-9-]+$ ]]; then
  echo "Invalid AWS region." >&2
  exit 2
fi

registry="${image%%/*}"
docker_config="$(mktemp -d /tmp/sonora-admin-ecr-docker.XXXXXX)"
export DOCKER_CONFIG="$docker_config"

cleanup() {
  if [[ -n "$docker_config" ]]; then
    rm -rf -- "$docker_config"
    docker_config=""
  fi
}
trap cleanup EXIT

aws ecr get-login-password --region "$region" \
  | docker login --username AWS --password-stdin "$registry" >/dev/null

docker pull "$image"
docker logout "$registry" >/dev/null 2>&1 || true

backup=""
new_container_attempted=false

rollback() {
  status=$?
  trap - EXIT

  if (( status != 0 )); then
    if [[ "$new_container_attempted" == true ]] && docker inspect sonora-admin >/dev/null 2>&1; then
      docker rm -f sonora-admin >/dev/null
    fi

    if [[ -n "$backup" ]] && docker inspect "$backup" >/dev/null 2>&1; then
      docker rename "$backup" sonora-admin
      docker start sonora-admin
      echo "API deployment failed; previous container restored." >&2
    fi
  fi

  cleanup
  exit "$status"
}
trap rollback EXIT

if docker inspect sonora-admin >/dev/null 2>&1; then
  backup="sonora-admin-rollback-$(date +%s%N)"
  docker rename sonora-admin "$backup"
  docker stop "$backup" >/dev/null
fi

new_container_attempted=true

docker run -d \
  --name sonora-admin \
  --restart unless-stopped \
  --publish 127.0.0.1:8082:8082 \
  --add-host=host.docker.internal:host-gateway \
  -e SONORA_USUARIOS_URL=http://host.docker.internal \
  -e SONORA_PUBLICACIONES_URL=http://host.docker.internal \
  "$image" >/dev/null

healthy=false

for attempt in $(seq 1 60); do
  if response="$(curl --fail --silent --show-error --max-time 10 http://127.0.0.1:8082/api/admin/health)" && [[ "$response" == "OK" ]]; then
    healthy=true
    break
  fi
  sleep 5
done

if [[ "$healthy" != true ]]; then
  echo "Admin API health check failed." >&2
  exit 1
fi

if [[ -n "$backup" ]]; then
  docker rm "$backup" >/dev/null
fi

backup=""
cleanup
trap - EXIT

echo "API deployed successfully: $image"
