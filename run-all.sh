#!/bin/sh
set -eu

cd "$(dirname "$0")"

sh ./gradlew installDist
mkdir -p reports

analyser=./build/install/bytecode-template/bin/bytecode-template
"$analyser" src/main/resources/sample.jar reports/sample.json
"$analyser" src/main/resources/guava.jar reports/guava.json
"$analyser" src/main/resources/fescar.jar reports/fescar.json
