#!/usr/bin/env bash
# Builds the desktop mod jar without Gradle.
#
# Downloads the Mindustry/Arc API jars once into .deps, compiles src/ against
# them, and packs classes + mod.hjson + assets into build/Fission.jar.
#
#   ./build.sh            build
#   ./build.sh install    build, then copy into the Mindustry mods folder
set -euo pipefail

VERSION="${MINDUSTRY_VERSION:-v159.7}"
ROOT="$(cd "$(dirname "$0")" && pwd)"
DEPS="$ROOT/.deps"
OUT="$ROOT/build"
JAR="$OUT/Fission.jar"
# The Steam macOS build keeps its data INSIDE the app bundle, not in
# ~/Library/Application Support/Mindustry. Prefer the bundle when it exists -
# installing to the wrong one fails silently, the mod just never appears.
STEAM_DATA="$HOME/Library/Application Support/Steam/steamapps/common/Mindustry/Mindustry.app/Contents/Resources/saves"
if [ -d "$STEAM_DATA" ]; then
  MODS_DIR="$STEAM_DATA/mods"
else
  MODS_DIR="$HOME/Library/Application Support/Mindustry/mods"
fi

mkdir -p "$DEPS" "$OUT"

fetch(){
  local path="$1" file="$2"
  if [ ! -f "$DEPS/$file" ]; then
    echo "fetching $file"
    curl -sSL -f -o "$DEPS/$file" "https://jitpack.io/$path"
  fi
}
fetch "com/github/Anuken/Mindustry/core/$VERSION/core-$VERSION.jar" "core-$VERSION.jar"
fetch "com/github/Anuken/Arc/arc-core/$VERSION/arc-core-$VERSION.jar" "arc-core-$VERSION.jar"

CP="$DEPS/core-$VERSION.jar:$DEPS/arc-core-$VERSION.jar"

echo "generating sprites"
python3 "$ROOT/tools/gen_sprites.py" >/dev/null

echo "compiling against $VERSION"
rm -rf "$OUT/classes"
mkdir -p "$OUT/classes"
find "$ROOT/src" -name '*.java' > "$OUT/sources.txt"
javac -encoding UTF-8 -source 17 -target 17 -nowarn \
  -cp "$CP" -d "$OUT/classes" @"$OUT/sources.txt"

echo "packing $JAR"
rm -f "$JAR"
jar cf "$JAR" -C "$OUT/classes" . -C "$ROOT" mod.hjson -C "$ROOT/assets" .

echo "built $JAR ($(du -h "$JAR" | cut -f1))"

if [ "${1:-}" = "install" ]; then
  mkdir -p "$MODS_DIR"
  cp "$JAR" "$MODS_DIR/Fission.jar"
  echo "installed to $MODS_DIR/Fission.jar"
fi
