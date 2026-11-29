#!/bin/bash
# Aufruf: test/testen.sh <IP des Gen24>
set -e; cd "$(dirname "$0")/.."; T=$(mktemp -d); trap 'rm -rf "$T"' EXIT; J=~/android-build/jdk/bin; L=~/android-build/dl/json.jar
[ -f $L ] || curl -fsSL -o $L https://repo1.maven.org/maven2/org/json/json/20240303/json-20240303.jar
curl -fsS -m8 -o $T/f "http://$1/solar_api/v1/GetPowerFlowRealtimeData.fcgi"; curl -fsS -m8 -o $T/m "http://$1/solar_api/v1/GetMeterRealtimeData.cgi?Scope=System"
curl -fsS -m8 -o $T/e "http://$1/api/status/emrs"
S=src/local/gen24panel; $J/javac -nowarn -encoding UTF-8 -cp $L -d $T $S/{Daten,Lasten,Nacht,Summe,Speicher,Zeitraum,Suche,Naehe}.java test/Test.java
$J/java -Djava.io.tmpdir=$T -Dstdout.encoding=UTF-8 -cp $T:$L local.gen24panel.Test $T/f $T/m $T/e
