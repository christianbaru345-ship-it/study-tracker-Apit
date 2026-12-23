# STUDY TRACKER – FATHUR

Project Android native Kotlin + Jetpack Compose. Tidak perlu memasang Android Studio di HP; build dilakukan melalui GitHub Actions.

## Fitur
- Jadwal mingguan (Senin–Minggu)
- Tambah dan hapus jadwal
- Checklist sesi belajar dan statistik progres
- Penyimpanan lokal
- Pengingat mingguan menggunakan AlarmManager (pengingat bersifat inexact agar tidak memerlukan izin exact alarm)
- Menjadwalkan ulang alarm setelah perangkat dinyalakan ulang
- Izin notifikasi Android 13+

## Cara membuat APK melalui GitHub
1. Buat repository baru di GitHub, misalnya `study-tracker-fathur`.
2. Upload seluruh isi folder project ini ke repository (termasuk folder `.github`).
3. Buka tab **Actions** dan jalankan workflow **Build Study Tracker APK** (atau push ke branch `main`).
4. Setelah selesai, buka hasil run workflow, bagian **Artifacts**, lalu unduh `Study-Tracker-Fathur-debug-apk`.
5. Ekstrak ZIP artifact dan instal `app-debug.apk` di HP Android.
6. Saat pertama dibuka, izinkan notifikasi. Pastikan jam dan nama hari di jadwal benar.

Catatan: GitHub Actions perlu akses internet untuk mengunduh Gradle dan dependensi Android. Penghemat baterai dari beberapa merek HP dapat menunda notifikasi; bila perlu, izinkan aktivitas latar belakang untuk aplikasi.
