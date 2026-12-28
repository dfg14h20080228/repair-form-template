#!/bin/bash
set -e
SDK=$HOME/android-sdk
BT=$SDK/build-tools/34.0.0
PLAT=$SDK/platforms/android-33/android.jar
export JAVA_HOME=$HOME/jdk17/jdk-17.0.21.1+2
export PATH=$JAVA_HOME/bin:$PATH
cd "$(dirname "$0")"

rm -rf build && mkdir -p build/classes build/dex build/res build/gen

$BT/aapt2 compile --dir res -o build/res.zip
$BT/aapt2 link -o build/base.apk -I "$PLAT" --manifest AndroidManifest.xml -R build/res.zip --auto-add-overlay --java build/gen

javac -source 8 -target 8 -nowarn -bootclasspath "$PLAT" -d build/classes \
  $(find java -name '*.java') $(find build/gen -name '*.java')

$BT/d8 --lib "$PLAT" --min-api 24 --output build/dex $(find build/classes -name '*.class')

cd build
cp base.apk unsigned.apk
zip -q -j unsigned.apk dex/classes.dex
$BT/zipalign -f 4 unsigned.apk aligned.apk
cd ..

if [ ! -f keystore.jks ]; then
  keytool -genkeypair -v -keystore keystore.jks -storepass ylgc5g -keypass ylgc5g \
    -alias ylgc5g -keyalg RSA -keysize 2048 -validity 10000 \
    -dname "CN=Yangling, OU=Shuidian, O=YLGC, L=Xianyang, ST=Shaanxi, C=CN" >/dev/null 2>&1
fi
$BT/apksigner sign --ks keystore.jks --ks-pass pass:ylgc5g --key-pass pass:ylgc5g \
  --out 报修模板.apk build/aligned.apk
$BT/apksigner verify --print-certs 报修模板.apk | head -3
ls -lh 报修模板.apk
