#!/usr/bin/env bash
set -euo pipefail

WORLD_DIR="world"
FLAG_FILE="../shared/regenerate_world.flag"
SERVER_CMD=(java -Xmx4G -jar neoforge-server.jar --nogui)

while true; do
    if [[ -f "$FLAG_FILE" ]]; then
        echo "[TimeRetrieval] Found $FLAG_FILE - deleting '$WORLD_DIR' for full regeneration..."
        rm -rf "$WORLD_DIR"
        rm -f "$FLAG_FILE"
    fi

    echo "[TimeRetrieval] Starting GAME server..."
    "${SERVER_CMD[@]}" || true

    if [[ -f "$FLAG_FILE" ]]; then
        echo "[TimeRetrieval] Restart requested via $FLAG_FILE. Looping..."
        sleep 2
        continue
    fi

    echo "[TimeRetrieval] Server stopped normally."
    break
done
