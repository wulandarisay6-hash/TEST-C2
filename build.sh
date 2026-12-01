#!/bin/bash
echo "🔨 Building APK..."
cd android
echo "sdk.dir=$HOME/android-sdk" > local.properties
chmod +x gradlew
./gradlew assembleDebug
if [ -f "app/build/outputs/apk/debug/app-debug.apk" ]; then
    cp app/build/outputs/apk/debug/app-debug.apk ~/storage/downloads/app-debug.apk 2>/dev/null
    echo "✅ APK saved: ~/storage/downloads/app-debug.apk"
else
    echo "❌ Build failed."
fi
