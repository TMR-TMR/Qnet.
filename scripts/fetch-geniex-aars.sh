#!/usr/bin/env bash
set -euo pipefail

VERSION="0.12.2"
BASE="https://github.com/qualcomm/GenieX/releases/download/v${VERSION}"
DEST="app/libs"
mkdir -p "$DEST"

fetch_verified() {
  local asset="$1"
  local expected_sha256="$2"
  curl -fsSL "$BASE/$asset" -o "$DEST/$asset"
  printf '%s  %s\n' "$expected_sha256" "$asset" > "$DEST/$asset.sha256"
  (
    cd "$DEST"
    sha256sum --check "$asset.sha256"
  )
}

fetch_verified \
  "geniex-android-aar-v${VERSION}.aar" \
  "f72de7d1262970f7980e6c684623ebff4275bc3c7258e132000244b4c5218d3d"
fetch_verified \
  "geniex-android-aar-cpu-v${VERSION}.aar" \
  "6c7fa48a7ca60dbc299b1495e921c07fe57978432a336ecc49c9fcc3d1b42c33"
