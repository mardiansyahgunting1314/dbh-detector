# DBH Meter

Aplikasi Android untuk memperkirakan **DBH** (diameter batang setinggi dada, 1,3 m dari tanah) dari satu foto.
Bekerja offline, tanpa login, tanpa kartu acuan.

*An offline Android app that estimates a tree's DBH (trunk diameter at chest height) from one photo.
The app is available in Indonesian and English.*

<p>
<img src="docs/screenshots/ponsel-intro.png" width="180" alt="Intro">
<img src="docs/screenshots/ponsel-kamera.png" width="180" alt="Kamera">
<img src="docs/screenshots/ponsel-hasil.png" width="180" alt="Hasil DBH">
<img src="docs/screenshots/ponsel-daftar.png" width="180" alt="Daftar pohon">
</p>
<img src="docs/screenshots/tablet-lanskap-hasil.png" width="560" alt="Hasil di tablet">

Batang pada gambar di atas adalah gambar uji, bukan pohon asli.

## Cara mengukur

1. Berdiri **1 meter** dari batang. Jarak dihitung dari kamera ke sisi depan batang.
2. Pegang HP tegak setinggi dada, 1,3 m.
3. Taruh garis di tengah batang, lalu ambil foto.
4. Periksa dua garis di tepi batang. Geser jika belum pas, lalu simpan.

**Hasilnya perkiraan.** Berdiri 10 cm terlalu dekat atau jauh mengubah hasil sekitar 10%.
Rumusnya diuji dengan ukuran yang diketahui, tetapi akurasinya di pohon asli belum diuji dengan pita ukur.

## Fitur

- Tepi batang dicari otomatis dan bisa digeser.
- Tanpa angka tebakan: jika batang tidak ditemukan, DBH baru muncul setelah kedua garis digeser.
- Daftar pohon dengan foto, nama atau jenis, dan catatan.
- Ekspor semua pohon beserta fotonya ke satu ZIP: disimpan ke HP atau dibagikan.
- Reset data, hanya setelah ekspor tersimpan dan isinya sudah diperiksa.
- Bahasa Indonesia dan Inggris, bisa diganti di dalam aplikasi.
- Ponsel dan tablet, potret dan lanskap.
- Data dan foto hanya disimpan di HP. Aplikasi tidak punya izin internet.

## Cara menghitung

Tepi batang yang terlihat adalah tempat garis pandang menyinggung kulit batang. Dengan `d` = 100 cm dan `a` =
setengah sudut antara kedua tepi:

```
DBH = 2 · d · sin(a) / (1 − sin(a))
```

Sudutnya dihitung dari panjang fokus dan ukuran sensor kamera pada zoom 1x. Jika HP tidak memberi data itu,
aplikasi mengatakannya dan tidak menampilkan angka. Kodenya ada di
[`Dbh.kt`](app/src/main/java/com/treemonitoring/measure/Dbh.kt) dan
[`TrunkEdges.kt`](app/src/main/java/com/treemonitoring/measure/TrunkEdges.kt).

## Ekspor dan reset

Ekspor menghasilkan `DBH-Meter_<tanggal-jam>.zip`, berisi `data-pohon.csv` dan folder `foto/`. Kolom `foto` di CSV
menunjuk ke file fotonya. CSV memakai UTF-8, pemisah koma, dan desimal titik. Kolom `tepi_kiri` dan `tepi_kanan`
adalah posisi garis tepi batang, dari 0 sampai 1 lebar foto.

**Reset data** baru aktif setelah **Simpan ke HP** selesai dan file-nya terbaca kembali dengan lengkap.
Jika ada pohon yang ditambah atau dihapus setelah itu, reset terkunci sampai data diekspor lagi. Berbagi saja
tidak membuka reset, karena aplikasi tidak bisa memastikan file-nya sampai.

## Build

Perlu JDK 17 dan Android SDK 35. Minimal Android 7.0 (API 24).

```bash
./gradlew testDebugUnitTest assembleRelease
```

APK-nya ada di `app/build/outputs/apk/release/`. Untuk memasangnya, salin ke HP, buka filenya, lalu izinkan
pemasangan dari sumber tersebut. APK release ditandatangani dengan `~/.android/debug.keystore` jika ada.

## Lisensi

[MIT](LICENSE). Dibuat oleh Mardiansyah Gunting, <https://github.com/mardiansyahgunting1314>.

Memakai AndroidX, Jetpack Compose, CameraX, Kotlin, dan Coil (Apache License 2.0).
