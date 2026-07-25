# Installa l'estensione pgvector su PostgreSQL Windows (es. 18).
# Richiede: Git, Visual Studio Build Tools (C++), diritti Amministratore.
#
# Uso (PowerShell come Amministratore):
#   cd spring-boot-rest\scripts
#   .\install-pgvector-windows.ps1
#
# Poi, una volta sola sul DB:
#   CREATE EXTENSION IF NOT EXISTS vector;

$ErrorActionPreference = "Stop"
$PgRoot = if ($env:PGROOT) { $env:PGROOT } else { "C:\Program Files\PostgreSQL\18" }
$VcVars = "C:\Program Files (x86)\Microsoft Visual Studio\2022\BuildTools\VC\Auxiliary\Build\vcvars64.bat"
$Version = "v0.8.5"
$BuildDir = Join-Path $env:TEMP "pgvector-build"

if (-not (Test-Path $PgRoot)) { throw "PostgreSQL non trovato: $PgRoot (imposta PGROOT)" }
if (-not (Test-Path $VcVars)) { throw "VS Build Tools non trovati: $VcVars" }

if (Test-Path $BuildDir) { Remove-Item -Recurse -Force $BuildDir }
git clone --branch $Version --depth 1 https://github.com/pgvector/pgvector.git $BuildDir

$cmd = @"
call "$VcVars" && set "PGROOT=$PgRoot" && cd /d "$BuildDir" && nmake /F Makefile.win && nmake /F Makefile.win install
"@
cmd.exe /c $cmd
if ($LASTEXITCODE -ne 0) { throw "Build/install fallita (esegui questo script come Amministratore)" }

Write-Host "OK: pgvector installato in $PgRoot"
Write-Host "Esegui: psql -U postgres -d hibproject -c `"CREATE EXTENSION IF NOT EXISTS vector;`""
