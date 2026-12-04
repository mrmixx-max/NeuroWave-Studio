# Baut NeuroWave Studio (App + Windows-Installer) und sammelt die Artefakte in dist\
# Verwendung:  powershell -ExecutionPolicy Bypass -File .\build-installer.ps1

$ErrorActionPreference = "Stop"
$root = Split-Path -Parent $MyInvocation.MyCommand.Path
Set-Location $root

Write-Host "==> NeuroWave Studio - Windows-Build" -ForegroundColor Cyan

if (-not (Get-Command cargo -ErrorAction SilentlyContinue)) {
    throw "cargo nicht gefunden. Bitte Rust via rustup installieren."
}

# 1) Anwendung (muss VOR dem Setup gebaut werden - der Installer bettet sie ein)
Write-Host "`n[1/3] Baue Anwendung (release) ..." -ForegroundColor Yellow
cargo build -p neurowave-app --release
if ($LASTEXITCODE -ne 0) { throw "App-Build fehlgeschlagen." }

$appExe = Join-Path $root "target\release\NeuroWave.exe"
if (-not (Test-Path $appExe)) { throw "NeuroWave.exe wurde nicht erzeugt." }
$appSize = [math]::Round((Get-Item $appExe).Length / 1MB, 2)
Write-Host "      OK: $appExe ($appSize MB)"

# 2) Installer
Write-Host "`n[2/3] Baue Installer (release) ..." -ForegroundColor Yellow
cargo build -p neurowave-setup --release
if ($LASTEXITCODE -ne 0) { throw "Setup-Build fehlgeschlagen." }

$setupExe = Join-Path $root "target\release\NeuroWaveSetup.exe"
if (-not (Test-Path $setupExe)) { throw "NeuroWaveSetup.exe wurde nicht erzeugt." }
$setupSize = [math]::Round((Get-Item $setupExe).Length / 1MB, 2)
Write-Host "      OK: $setupExe ($setupSize MB)"

# 3) Artefakte einsammeln
Write-Host "`n[3/3] Sammle Artefakte in dist\ ..." -ForegroundColor Yellow
$dist = Join-Path $root "dist"
New-Item -ItemType Directory -Force -Path $dist | Out-Null
Copy-Item $appExe   (Join-Path $dist "NeuroWave.exe")      -Force
Copy-Item $setupExe (Join-Path $dist "NeuroWaveSetup.exe") -Force

Get-ChildItem $dist | ForEach-Object {
    Write-Host ("      {0}  ({1} MB)" -f $_.Name, [math]::Round($_.Length/1MB, 2))
}

Write-Host "`n==> Fertig." -ForegroundColor Green
Write-Host "    App (portable):  $dist\NeuroWave.exe"
Write-Host "    Installer:       $dist\NeuroWaveSetup.exe"
