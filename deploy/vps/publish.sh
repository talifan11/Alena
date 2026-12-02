#!/usr/bin/env bash
set -euo pipefail

HOST="${HOST:?Set HOST, e.g. 1.2.3.4}"
SSH_USER="${SSH_USER:-root}"
DIR="${DIR:?Set DIR, e.g. /var/www/alena}"
APK="${APK:?Set APK, path to the signed apk}"
VERSION="${VERSION:?Set VERSION, e.g. 0.0.0-alpha}"
BASE_URL="${BASE_URL:-https://$HOST/alena}"

if [[ "$DIR" != /* ]]; then
  echo "Refusing: DIR must be absolute" >&2
  exit 1
fi
if [[ "$DIR" != */alena ]]; then
  echo "Refusing: DIR must end with /alena" >&2
  exit 1
fi
case "$DIR" in
  /|/var|/var/www|/etc|/usr|/home|/root)
    echo "Refusing dangerous DIR: $DIR" >&2
    exit 1
    ;;
esac
if [[ ! -f "$APK" ]]; then
  echo "APK not found: $APK" >&2
  exit 1
fi

SSH_OPTS=()
if [[ -n "${SSH_KEY:-}" ]]; then
  SSH_OPTS=(-i "$SSH_KEY")
fi

APK_NAME="sovenok-${VERSION}.apk"
TARGET="$SSH_USER@$HOST"

echo "Target: $TARGET:$DIR"
ssh "${SSH_OPTS[@]}" "$TARGET" "mkdir -p '$DIR'"
scp "${SSH_OPTS[@]}" "$APK" "$TARGET:$DIR/$APK_NAME"

TMP_JSON="$(mktemp)"
cat > "$TMP_JSON" <<JSON
{
  "version": "$VERSION",
  "apk": "$BASE_URL/$APK_NAME",
  "notes": "Совёнок $VERSION"
}
JSON
scp "${SSH_OPTS[@]}" "$TMP_JSON" "$TARGET:$DIR/latest.json"
rm -f "$TMP_JSON"

echo "Done: $BASE_URL/$APK_NAME"
ssh "${SSH_OPTS[@]}" "$TARGET" "ls -la '$DIR'"
