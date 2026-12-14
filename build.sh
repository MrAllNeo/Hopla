#!/bin/bash
set -eu
cd "$(dirname "$0")"
SDK=${ANDROID_HOME:?Set ANDROID_HOME}
export PATH=$JAVA_HOME/bin:$SDK/build-tools/35.0.0:$PATH
JAR="$SDK/platforms/android-35/android.jar"
export JAVA_TOOL_OPTIONS="-XX:TieredStopAtLevel=1 -XX:ActiveProcessorCount=3 -Xmx512m"
mkdir -p build/{dex,gen,classes}
aapt package -f -m -J build/gen -M AndroidManifest.xml -I "$JAR" -S res -A assets -F build/resources.apk
javac --release 8 -encoding UTF-8 -classpath "$JAR" -d build/classes src/*.java build/gen/tr/hopla/summit/R.java
d8 --min-api 23 --lib "$JAR" --output build/dex build/classes/tr/hopla/summit/*.class
cp build/resources.apk build/unsigned.apk
(cd build/dex; zip -q -u ../unsigned.apk classes.dex)
zipalign -f 4 build/unsigned.apk build/aligned.apk
test -f ../signing.jks || keytool -genkeypair -keystore ../signing.jks -alias hopla -keyalg RSA -keysize 3072 -validity 11000 -dname "CN=Hopla Offline Build" -storepass "$HOPLA_KEY" -keypass "$HOPLA_KEY"
apksigner sign --ks ../signing.jks --ks-pass env:HOPLA_KEY --out build/Hopla-2.0.1.apk build/aligned.apk
apksigner verify -v build/Hopla-2.0.1.apk
zipalign -c 4 build/Hopla-2.0.1.apk
