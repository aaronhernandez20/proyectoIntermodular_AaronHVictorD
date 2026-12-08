#!/usr/bin/env bash
# Igual que run-newman.ps1 para Linux/macOS/Git Bash. Uso (desde vulnfollowup): bash backend/tests/run-newman.sh
set -euo pipefail
TESTS="$(cd "$(dirname "$0")" && pwd)"
ROOT="$(cd "$TESTS/../.." && pwd)"
newman run "$TESTS/VulnFollowUp.postman_collection.json" \
  --environment "$TESTS/VulnFollowUp.local.postman_environment.json" \
  --working-dir "$ROOT" --insecure --reporters cli
