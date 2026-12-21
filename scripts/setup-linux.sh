#!/usr/bin/env bash
set -euo pipefail

echo "=== WorkPulse Linux Setup ==="
cp -n .env.example .env || true
echo "Running backend tests..."
(cd backend && mvn test -B)
echo "Building frontend..."
(cd frontend && npm ci --no-audit --no-fund && npm run build)
echo "Setup complete. Copy secrets into .env and run: docker compose -f infra/docker-compose.yml up -d"
