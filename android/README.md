# Toko Adrian Android (APK)

Wrapper Android untuk kasir web di root repo. File PWA (`index.html`, `manifest.json`, `sw.js`) tetap menjadi sumber tampilan kasir.

## Build debug APK

Butuh JDK 17+ dan Android SDK 34.

```bash
cd android
./gradlew assembleDebug
```

APK keluar di `android/app/build/outputs/apk/debug/app-debug.apk`.

Saat build, Gradle menyalin file kasir web ke `app/src/main/assets/www/`.

## Tes logika suara

```bash
cd android
./gradlew test
```
