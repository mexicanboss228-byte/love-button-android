#!/usr/bin/env sh
set -eu

GRADLE_VERSION="9.6.0"
CACHE_ROOT="${GRADLE_USER_HOME:-$HOME/.gradle}/love-button-bootstrap"
INSTALL_DIR="$CACHE_ROOT/gradle-$GRADLE_VERSION"
ARCHIVE="$CACHE_ROOT/gradle-$GRADLE_VERSION-bin.zip"

if [ ! -x "$INSTALL_DIR/bin/gradle" ]; then
    mkdir -p "$CACHE_ROOT"
    URL="https://services.gradle.org/distributions/gradle-$GRADLE_VERSION-bin.zip"
    if command -v curl >/dev/null 2>&1; then
        curl --fail --location --retry 3 "$URL" --output "$ARCHIVE"
    elif command -v wget >/dev/null 2>&1; then
        wget "$URL" -O "$ARCHIVE"
    else
        echo "Нужен curl или wget, чтобы скачать Gradle $GRADLE_VERSION." >&2
        exit 1
    fi
    if ! command -v unzip >/dev/null 2>&1; then
        echo "Нужна утилита unzip, чтобы распаковать Gradle." >&2
        exit 1
    fi
    unzip -q -o "$ARCHIVE" -d "$CACHE_ROOT"
    rm -f "$ARCHIVE"
fi

exec "$INSTALL_DIR/bin/gradle" "$@"
