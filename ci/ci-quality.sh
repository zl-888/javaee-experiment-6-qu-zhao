#!/usr/bin/env bash
set -euo pipefail

echo "[quality] Java version"
java -version

echo "[quality] Maven version"
mvn -version

echo "[quality] Run Maven verify"
mvn -B -ntp verify