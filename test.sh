#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
pack=${1:?Provide absolute pack path}
mvn -q test-compile dependency:build-classpath -Dmdep.includeScope=test -Dmdep.outputFile=target/test-classpath.txt
cp="$PWD/target/classes:$PWD/target/test-classes:$(cat target/test-classpath.txt)"
cd src/test/fixtures
for t in Update Tempo Reel BaitScan Weight Fishery Pack Controls Window Tides Sell Price Marin Rod MarinMenu Legends Coins Cycle FishHelp; do
  java -ea -cp "$cp" "studio.hexnity.${t}Test" "$pack"
  echo "$t OK"
done
