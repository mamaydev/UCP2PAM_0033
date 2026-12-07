#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"

if ! docker info >/dev/null 2>&1; then
  echo "Docker Desktop belum berjalan. Buka Docker Desktop lalu jalankan ulang." >&2
  exit 1
fi

if [ ! -f .env.docker ]; then
  DB_PASS="$(openssl rand -hex 16)"
  ROOT_PASS="$(openssl rand -hex 16)"
  JWT_SECRET="$(openssl rand -hex 32)"
  cat > .env.docker <<ENV
DB_NAME=ternak
DB_USER=ternak
DB_PASSWORD=$DB_PASS
DB_ROOT_PASSWORD=$ROOT_PASS
JWT_SECRET=$JWT_SECRET
SEED_EMAIL=demo@ternakku.local
SEED_USERNAME=demoternak
SEED_PASSWORD=DemoTernak123
ENV
  echo ".env.docker dibuat dengan password/secret acak."
fi

RUNNING="$(docker compose --env-file .env.docker ps --status running -q api 2>/dev/null || true)"
if [ -z "$RUNNING" ] && command -v lsof >/dev/null 2>&1; then
  if lsof -nP -iTCP:3000 -sTCP:LISTEN >/dev/null 2>&1; then
    echo "Port 3000 sedang dipakai. Hentikan backend lokal (node src/index.js) dulu." >&2
    exit 1
  fi
fi

docker compose --env-file .env.docker up -d --build

for _ in $(seq 1 90); do
  if curl -fsS http://localhost:3000/health >/dev/null 2>&1; then
    sleep 2
    echo "Backend siap: http://localhost:3000"
    echo "Login demo: demo@ternakku.local / DemoTernak123"
    docker compose --env-file .env.docker ps
    exit 0
  fi
  sleep 2
done

echo "Backend belum sehat. Cek log:" >&2
docker compose --env-file .env.docker logs --tail=80 api db >&2
exit 1
