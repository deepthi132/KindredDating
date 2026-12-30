#!/usr/bin/env bash
set -euo pipefail

# Auto-commit, push to origin/main, and trigger GitHub Actions to run tests + update the latest APK release.
# Usage:
#   ./scripts/push-and-update-apk.sh "Your commit message"
#   ./scripts/push-and-update-apk.sh --check "Your commit message"

RUN_LOCAL_TESTS=false
if [[ "${1:-}" == "--check" ]]; then
  RUN_LOCAL_TESTS=true
  shift
fi

COMMIT_MSG="${1:-Auto update: $(date -u '+%Y-%m-%d %H:%M UTC')}"

REPO_ROOT="$(git rev-parse --show-toplevel)"
cd "$REPO_ROOT"

if [[ "$RUN_LOCAL_TESTS" == true ]]; then
  echo "Running local unit tests..."
  gradle testDebugUnitTest --no-daemon
fi

git add -A

if git diff --cached --quiet; then
  echo "No local changes to commit."
else
  git commit -m "$COMMIT_MSG"
fi

echo "Pushing main to origin..."
git push origin main

REMOTE_URL="$(git remote get-url origin | sed -E 's#\.git$##')"
echo ""
echo "Push complete! GitHub Actions is now running unit tests and rebuilding the APK."
echo "Actions status : ${REMOTE_URL}/actions"
echo "Direct APK link: ${REMOTE_URL}/releases/latest/download/app-debug.apk"
