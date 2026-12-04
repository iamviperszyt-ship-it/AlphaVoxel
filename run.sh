#!/bin/bash
set -e
cd "$(dirname "$0")"
JME="$HOME/Downloads/jME3.9.0-stable"

if [ ! -d "$JME/lib" ]; then
    echo "jMonkeyEngine libraries not found: $JME/lib"
    exit 1
fi

mkdir -p build/classes build/natives
unzip -oq "$JME/lib/lwjgl-platform-natives-linux.jar" -d build/natives
unzip -oq "$JME/lib/jinput-natives-all.jar" -d build/natives

NATIVE_LIB=$(find build/natives -name 'liblwjgl.so' -print -quit)
if [ -z "$NATIVE_LIB" ]; then
    echo "Linux LWJGL native library not found."
    exit 1
fi

NATIVE_DIR=$(dirname "$NATIVE_LIB")
rm -rf build/classes
mkdir -p build/classes

echo "Compiling AlphaVoxel..."
javac --release 17 -cp "$JME/lib/*" -d build/classes \
    $(find src/main/java -name '*.java')

echo "Launching AlphaVoxel..."
java --enable-native-access=ALL-UNNAMED \
    --add-opens=java.base/java.nio=ALL-UNNAMED \
    -Djava.library.path="$NATIVE_DIR" \
    -Dorg.lwjgl.librarypath="$NATIVE_DIR" \
    -cp "build/classes:$JME/lib/*" com.alphavoxel.Main
