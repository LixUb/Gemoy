# GEMOY

GEMOY adalah aplikasi Android untuk membantu memantau kondisi lahan dan sensor, melihat petak di peta, serta membaca analisis dan rekomendasi waktu tanam.

## Fitur

- Ringkasan kondisi lahan pada halaman beranda.
- Pemantauan kelembapan tanah, suhu udara, dan suhu tanah.
- Analisis kondisi dan rekomendasi waktu tanam.
- Peta untuk melihat dan menandai titik serta batas petak lahan.
- Informasi lahan, perangkat sensor, dan mode demo.

## Persyaratan

- Android Studio dengan Android SDK 37.
- JDK 25. Gradle Wrapper proyek dikonfigurasi untuk menggunakan versi ini.
- Emulator atau perangkat Android 7.0 (API 24) ke atas.
- Koneksi internet untuk mengunduh dependensi saat build pertama dan memuat peta.

## Menjalankan aplikasi

### Dengan Android Studio

1. Buka folder proyek ini di Android Studio.
2. Tunggu proses sinkronisasi Gradle selesai. Jika diminta, pasang Android SDK 37.
3. Pilih emulator atau hubungkan perangkat Android dengan USB debugging aktif.
4. Pilih konfigurasi **app**, lalu klik **Run**.

### Dengan Gradle

Jalankan perintah dari folder utama proyek:

```bash
# Linux atau macOS: build APK debug
./gradlew :app:assembleDebug

# Instal ke emulator/perangkat yang terhubung
./gradlew :app:installDebug
```

Di Windows, gunakan `gradlew.bat` sebagai pengganti `./gradlew`. APK debug tersedia di `app/build/outputs/apk/debug/app-debug.apk`.

## Screenshot

<p align="center">
  <img src="Screenshoot/WhatsApp%20Image%202026-12-08%20at%207.27.27%20PM.jpeg" width="220" alt="Beranda GEMOY">
  <img src="Screenshoot/WhatsApp%20Image%202026-12-08%20at%207.27.28%20PM.jpeg" width="220" alt="Pemantauan kondisi lahan">
  <img src="Screenshoot/WhatsApp%20Image%202026-12-08%20at%207.27.29%20PM.jpeg" width="220" alt="Peta lahan">
</p>
<p align="center"><sub>Beranda · Monitoring · Peta</sub></p>

<p align="center">
  <img src="Screenshoot/WhatsApp%20Image%202026-12-08%20at%207.27.29%20oPM.jpeg" width="220" alt="Ringkasan parameter monitoring">
  <img src="Screenshoot/WhatsApp%20Image%202026-12-08%20at%207.27.31%20PM.jpeg" width="220" alt="Prakiraan dan langkah rekomendasi">
  <img src="Screenshoot/WhatsApp%20Image%202026-12-08%20at%207.27.31PM.jpeg" width="220" alt="Analisis dan rekomendasi tanam">
</p>
<p align="center"><sub>Ringkasan parameter · Prakiraan · Analisis</sub></p>

<p align="center">
  <img src="Screenshoot/WhatsApp%20Image%202026-12-08%20at%207.27.32%20%3DPM.jpeg" width="220" alt="Peta dengan batas petak lahan">
  <img src="Screenshoot/WhatsApp%20Image%202026-12-08%20at%207.27.32%20PpM.jpeg" width="220" alt="Titik sensor dan lokasi lahan">
  <img src="Screenshoot/WhatsApp%20Image%202026-12-08%20at%207.27.32%20oPM.jpeg" width="220" alt="Informasi lahan dan perangkat">
</p>
<p align="center"><sub>Batas petak · Titik lokasi · Lahan dan perangkat</sub></p>
