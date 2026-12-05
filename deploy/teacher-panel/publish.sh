#!/usr/bin/env bash
set -euo pipefail

HOST="${HOST:?Set HOST, for example 83.222.24.64}"
SSH_USER="${SSH_USER:-root}"
SSH_PORT="${SSH_PORT:-22}"
DIR="${DIR:?Set DIR, for example /var/www/alena/teacher}"
SSH_KEY="${SSH_KEY:-}"

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/../.." && pwd)"
SRC="$ROOT_DIR/teacher-panel"

if [[ -z "$SSH_KEY" && -f "$HOME/.ssh/srv1_fleet" ]]; then
  SSH_KEY="$HOME/.ssh/srv1_fleet"
fi

if [[ "$DIR" != /* ]]; then
  echo "Refusing: DIR must be absolute" >&2
  exit 1
fi

case "$DIR" in
  */teacher|*/alena-teacher|*/teacher-panel) ;;
  *)
    echo "Refusing: DIR must end with /teacher, /alena-teacher or /teacher-panel" >&2
    exit 1
    ;;
esac

if [[ ! -f "$SRC/index.html" ]]; then
  echo "Refusing: teacher-panel/index.html not found" >&2
  exit 1
fi

SSH_OPTS=(-p "$SSH_PORT" -o ConnectTimeout=15)
SCP_OPTS=(-P "$SSH_PORT" -o ConnectTimeout=15)
if [[ -n "$SSH_KEY" ]]; then
  SSH_OPTS+=(-i "$SSH_KEY")
  SCP_OPTS+=(-i "$SSH_KEY")
fi

TARGET="$SSH_USER@$HOST"

echo "Target: $TARGET:$DIR"
ssh "${SSH_OPTS[@]}" "$TARGET" "mkdir -p '$DIR'"
scp "${SCP_OPTS[@]}" -r "$SRC"/* "$TARGET:$DIR/"
ssh "${SSH_OPTS[@]}" "$TARGET" "ls -la '$DIR'"

echo "Uploaded: $TARGET:$DIR"
echo "Next: add the Nginx location or server, run nginx -t, then reload Nginx."
