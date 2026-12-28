# Toko Adrian Android (APK)

Wrapper Android untuk kasir web di root repo. File PWA (`index.html`, `manifest.json`, `sw.js`) tetap menjadi sumber tampilan kasir.

Versi 1.1 menambah tampilan kasir yang lebih baru: animasi bisa dimatikan, beberapa warna kulit, dan grid 2/4/8 kolom. Pengaturan itu ada di tombol **Tampilan** dan di layar **Suara**.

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
