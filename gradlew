#!/usr/bin/env sh
set -eu
V=8.13
D="${GRADLE_USER_HOME:-$HOME/.gradle}/manual-wrapper/gradle-$V"
BIN="$D/gradle-$V/bin/gradle"
ZIP="$D/gradle-$V-bin.zip"
if [ ! -x "$BIN" ]; then
  mkdir -p "$D"
  if [ ! -f "$ZIP" ]; then
    if command -v curl >/dev/null 2>&1; then curl -fL "https://services.gradle.org/distributions/gradle-$V-bin.zip" -o "$ZIP"
    elif command -v wget >/dev/null 2>&1; then wget "https://services.gradle.org/distributions/gradle-$V-bin.zip" -O "$ZIP"
    else echo "curl or wget required"; exit 1; fi
  fi
  unzip -q -o "$ZIP" -d "$D"
fi
exec "$BIN" "$@"
