$ErrorActionPreference = "Stop"
Write-Host "=== WorkPulse Windows PowerShell Setup ==="
if (-not (Test-Path ".env")) { Copy-Item ".env.example" ".env" }
Push-Location backend
mvn test -B
Pop-Location
Push-Location frontend
npm ci --no-audit --no-fund
npm run build
Pop-Location
Write-Host "Setup complete. Populate secrets in .env and start with: docker compose -f infra/docker-compose.yml up -d"
