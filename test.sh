#!/bin/bash
set -eu
cd "$(dirname "$0")"
mkdir -p build/test
javac -J-XX:TieredStopAtLevel=1 -encoding UTF-8 -d build/test $(find src -name "*.java" ! -name Main.java) test/*.java
java -Xmx128m -XX:ActiveProcessorCount=2 -cp build/test tr.hopla.summit.Sim
java -cp build/test tr.hopla.summit.Features
python3 server/test_scores.py
java -cp build/test tr.hopla.summit.QA
java -cp build/test tr.hopla.summit.Rotation
java -cp build/test tr.hopla.summit.TrickTest
