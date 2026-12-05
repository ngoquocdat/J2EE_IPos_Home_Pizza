#!/usr/bin/env sh
set -eu
cd "$(dirname "$0")"
jar=ipos-1.0.0.jar
[ -f "$jar" ] || jar=target/ipos-1.0.0.jar
if [ ! -f "$jar" ]; then
  echo "JAR not found. Download the CI demo artifact or run mvn clean verify." >&2
  exit 1
fi
echo "Open http://localhost:8080 after startup. Press Ctrl+C to stop."
exec java -jar "$jar" --server.address=127.0.0.1
