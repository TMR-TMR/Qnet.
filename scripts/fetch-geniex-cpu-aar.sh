#!/usr/bin/env bash
set -euo pipefail

VERSION="0.12.2"
ASSET="geniex-android-aar-cpu-v${VERSION}.aar"
BASE="https://github.com/qualcomm/GenieX/releases/download/v${VERSION}"
DEST="app/libs"
mkdir -p "$DEST"
curl -fsSL "$BASE/$ASSET" -o "$DEST/$ASSET"
curl -fsSL "$BASE/$ASSET.sha256" -o "$DEST/$ASSET.sha256"
(
  cd "$DEST"
  sha256sum --check "$ASSET.sha256"
)
