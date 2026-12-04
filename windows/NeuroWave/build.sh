#!/usr/bin/env bash
# Baut NeuroWave Studio (App + Windows-Installer) und sammelt die Artefakte in dist/
set -euo pipefail
cd "$(dirname "$0")"

echo "==> NeuroWave Studio - Windows-Build"

echo "[1/3] Baue Anwendung (release) ..."
cargo build -p neurowave-app --release

echo "[2/3] Baue Installer (release) ..."
cargo build -p neurowave-setup --release

echo "[3/3] Sammle Artefakte in dist/ ..."
mkdir -p dist
cp target/release/NeuroWave.exe dist/
cp target/release/NeuroWaveSetup.exe dist/
ls -la dist/

echo "==> Fertig: dist/NeuroWave.exe (App) und dist/NeuroWaveSetup.exe (Installer)"
