# Cara pasang aplikasi kasir Toko Adrian (APK)

Aplikasi web (PWA) tetap bisa dipakai seperti biasa. File APK ini untuk tablet Android, supaya pembayaran QRIS bisa **dibacakan suaranya** seperti soundbox.

Versi 1.1 memakai tampilan kasir yang lebih baru. Nama file APK tetap `TokoAdrian-kasir-debug.apk`. Kalau tablet sudah terpasang versi suara sebelumnya, pasang APK baru ini di atasnya. Data kasir di aplikasi biasanya tetap ada.

Kasir di dalam aplikasi tetap jalan tanpa WiFi toko. Notifikasi pembayaran dari GoPay Merchant atau ShopeePay tetap butuh internet di tablet, misalnya data seluler atau hotspot HP.

Data kasir di PWA dan di APK tersimpan terpisah. Kalau sebelumnya memakai versi web, unduh backup di tab **Rekap**, lalu pulihkan di aplikasi APK.

## 1. Pasang APK

1. Salin file `TokoAdrian-kasir-debug.apk` ke tablet.
2. Buka file itu dari File Manager atau folder Download.
3. Kalau Android menolak, buka **Setelan → Keamanan** (atau **Aplikasi**) lalu izinkan **Install aplikasi tidak dikenal** untuk aplikasi yang dipakai membuka APK.
4. Tekan **Install**, lalu buka **Toko Adrian**.

## 2. Izinkan akses notifikasi

Tanpa izin ini, kasir tetap bisa dipakai, tetapi pembayaran tidak akan dibacakan.

1. Saat aplikasi pertama dibuka, tekan **Izinkan akses notifikasi**. Bisa juga lewat tombol **Suara** di atas.
2. Di daftar akses notifikasi Android, pilih **Toko Adrian**.
3. Nyalakan izinnya. Kalau muncul peringatan, pilih izinkan.
4. Kembali ke Toko Adrian. Banner kuning harus hilang.

Nama menu bisa sedikit beda antar tablet. Cari **Akses notifikasi**, **Notification access**, atau **Akses khusus**.

## 3. Siapkan aplikasi pembayaran

1. Pasang dan login **GoPay Merchant** dan/atau **Shopee Partner** (ShopeePay merchant) di tablet yang sama.
2. Nyalakan notifikasi pembayaran di aplikasi itu.
3. Di Android 13 ke atas, izinkan notifikasi untuk aplikasi merchant tersebut.
4. Pastikan volume media / speaker tablet tidak diam.

## 4. Tes suara

1. Buka Toko Adrian, tekan **Suara**.
2. Pastikan saklar **Umumkan pembayaran dengan suara** menyala.
3. Tekan **Tes suara: lima puluh ribu**. Tablet harus mengucapkan: *Pembayaran masuk, lima puluh ribu rupiah*.
4. Kalau tidak ada suara Indonesia, tekan **Pengaturan suara Android** dan pasang bahasa Indonesia.

Setelah itu, setiap pembayaran QRIS yang masuk akan dibacakan, misalnya *Pembayaran masuk, lima puluh ribu rupiah*. Chat, promo, dan pesanan makanan tidak dibacakan.

Suara bisa dimatikan kapan saja dari tombol **Suara nyala / Suara mati** di atas layar kasir.

## 5. Atur tampilan kasir

1. Di layar kasir, tekan **Tampilan**. Bisa juga lewat tombol **Suara**, bagian **Tampilan kasir**.
2. Nyalakan atau matikan **Animasi tampilan**.
3. Pilih warna kulit, misalnya Hijau toko, Biru laut, Senja, Kopi, Malam, atau Arang.
4. Pilih **2 kolom** (kotak besar), **4 kolom**, atau **8 kolom** (kotak kecil, muat lebih banyak barang).
5. Pilihan ini diingat di tablet.
