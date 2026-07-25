# Avvia Whisper ASR locale (porta 9000). Richiede Docker Desktop avviato.
# Uso:  .\scripts\start-whisper.ps1

$ErrorActionPreference = "Stop"
$compose = Join-Path (Split-Path (Split-Path $PSScriptRoot -Parent) -Parent) "docker-compose.yml"
if (-not (Test-Path $compose)) {
  $compose = Join-Path (Split-Path $PSScriptRoot -Parent) ".." "docker-compose.yml" | Resolve-Path -ErrorAction SilentlyContinue
}
# Path progetto: spring-boot-rest/scripts → root Practice-Project
$root = Resolve-Path (Join-Path $PSScriptRoot "..\..")
$compose = Join-Path $root "docker-compose.yml"

Write-Host "Compose file: $compose"
try {
  docker info | Out-Null
} catch {
  Write-Host "ERRORE: Docker Desktop non e' avviato." -ForegroundColor Red
  Write-Host "1) Apri 'Docker Desktop' e attendi che sia Running (verde)"
  Write-Host "2) Rilancia questo script"
  exit 1
}

docker compose -f $compose up -d whisper
Write-Host "Attendo health su http://localhost:9000 ..."
for ($i = 1; $i -le 40; $i++) {
  try {
    $r = Invoke-WebRequest -Uri "http://localhost:9000/docs" -UseBasicParsing -TimeoutSec 3
    if ($r.StatusCode -ge 200) {
      Write-Host "OK Whisper raggiungibile: http://localhost:9000" -ForegroundColor Green
      exit 0
    }
  } catch {
    Write-Host "  tentativo $i/40..."
    Start-Sleep -Seconds 3
  }
}
Write-Host "Container avviato ma /docs non risponde ancora (primo pull modello puo' richiedere minuti)."
Write-Host "Controlla: docker logs -f hibproject-whisper"
exit 0
