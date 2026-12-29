#!/usr/bin/env bash
set -eu
cd "$(dirname "$0")/src/test/fixtures"
for t in Reel BaitScan Weight Fishery Pack Controls Window Tides Sell Price; do
  java -ea -cp ../../../target/classes:../../../target/test-classes "studio.hexnity.${t}Test" "${1:?Provide absolute pack path}"
done
