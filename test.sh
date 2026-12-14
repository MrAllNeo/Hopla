#!/bin/bash
set -eu
cd "$(dirname "$0")"
mkdir -p build/test
javac -J-XX:TieredStopAtLevel=1 -encoding UTF-8 -d build/test src/{Game,Mesh,Art,Scene}.java test/*.java
java -Xmx128m -XX:ActiveProcessorCount=2 -cp build/test tr.hopla.sky.Sim
