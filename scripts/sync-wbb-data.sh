#!/bin/sh
# Copy Stop Report's shared data from the Worthing Brighton Bus repository
# (data/stop_report/) into the app's assets, and the shared test cases into
# the tests. The data is curated there, never edited here (docs/PLAN.md, part A).
# usage: scripts/sync-wbb-data.sh [path to adur-worthing-bus]
set -eu
WBB="${1:-$HOME/adur-worthing-bus}"
SRC="$WBB/data/stop_report"
cd "$(dirname "$0")/.."
for f in contacts responsibility elements templates; do
  cp "$SRC/$f.json" "app/src/main/assets/stop_report/$f.json"
done
cp "$SRC/test_vectors.json" "app/src/test/resources/stop_report/test_vectors.json"
mkdir -p app/src/main/assets/stop_report/stops
for a in 440 149 140; do
  cp "$SRC/stops/$a.json" "app/src/main/assets/stop_report/stops/$a.json"
done
echo "copied from $SRC at $(git -C "$WBB" rev-parse --short HEAD 2>/dev/null || echo unknown)"
