# GEMOY

**Bahasa:** [Bahasa Indonesia](#bahasa-indonesia) | [English](#english)

## Bahasa Indonesia

GEMOY adalah aplikasi Android untuk membantu pemantauan kondisi lahan jagung. Aplikasi menampilkan data sensor, analisis kesiapan tanam, prakiraan, peta, dan informasi perangkat. Data sensor pada versi MVP ini masih berupa simulasi lokal; aplikasi belum terhubung ke perangkat IoT atau backend.

### Fitur

- Ringkasan kondisi lahan dan rekomendasi waktu tanam.
- Monitoring kelembapan tanah, suhu udara, suhu tanah, dan curah hujan.
- Analisis skor tiap faktor dan prakiraan kondisi untuk 7 hari.
- Peta untuk melihat atau menandai lokasi/petak lahan.
- Pilihan mode demo untuk menyimulasikan kondisi sensor yang berbeda.

### Persyaratan

- Android Studio dengan Android SDK Platform 37.
- JDK 25 (Gradle Wrapper proyek menggunakan toolchain JDK 25).
- Emulator atau perangkat Android 7.0 (API 24) atau lebih baru untuk menjalankan aplikasi.

### Menjalankan aplikasi

**Dengan Android Studio**

1. Clone repository dan buka folder proyek di Android Studio.
2. Tunggu Android Studio menyelesaikan sinkronisasi Gradle.
3. Pilih emulator atau perangkat Android yang terhubung.
4. Pilih konfigurasi **app**, lalu klik **Run**.

**Dengan Gradle**

Dari direktori root proyek, buat APK debug:

```bash
bash ./gradlew :app:assembleDebug
```

APK tersedia di `app/build/outputs/apk/debug/app-debug.apk`. Untuk memasang aplikasi langsung ke emulator atau perangkat yang terhubung melalui ADB:

```bash
bash ./gradlew :app:installDebug
```

Jalankan unit test dengan:

```bash
bash ./gradlew test
```

### Screenshot

Screenshot aplikasi belum disertakan. Untuk mengambil screenshot dari emulator atau perangkat yang sedang menampilkan aplikasi, jalankan perintah berikut dari root proyek:

```bash
mkdir -p screenshots
adb exec-out screencap -p > screenshots/beranda.png
```

Navigasikan aplikasi ke tab lain sebelum mengambil screenshot berikutnya, lalu simpan dengan nama yang sesuai, misalnya `screenshots/monitoring.png`, `screenshots/saran.png`, `screenshots/peta.png`, atau `screenshots/lahan.png`. Setelah file gambar tersedia, tampilkan di bagian ini menggunakan Markdown, misalnya:

```markdown
![Beranda GEMOY](screenshots/beranda.png)
```

## English

GEMOY is an Android app for monitoring corn field conditions. It displays sensor data, planting-readiness analysis, forecasts, maps, and device information. Sensor data in this MVP is simulated locally; the app is not connected to an IoT device or backend.

### Features

- Field condition summary and planting-time recommendations.
- Monitoring of soil moisture, air temperature, soil temperature, and rainfall.
- Per-factor scores and a 7-day forecast.
- A map for viewing or marking field locations and plots.
- Demo scenarios that simulate different sensor conditions.

### Requirements

- Android Studio with Android SDK Platform 37.
- JDK 25 (the project Gradle Wrapper uses the JDK 25 toolchain).
- An Android 7.0 (API 24) or newer emulator or device to run the app.

### Run the app

**With Android Studio**

1. Clone the repository and open the project folder in Android Studio.
2. Wait for Android Studio to finish Gradle sync.
3. Select a connected Android device or emulator.
4. Select the **app** configuration and click **Run**.

**With Gradle**

From the project root, build a debug APK:

```bash
bash ./gradlew :app:assembleDebug
```

The APK is written to `app/build/outputs/apk/debug/app-debug.apk`. To install the app on a connected emulator or device using ADB:

```bash
bash ./gradlew :app:installDebug
```

Run the unit tests with:

```bash
bash ./gradlew test
```

### Screenshots

App screenshots are not included yet. To capture a screenshot from an emulator or device currently displaying the app, run this command from the project root:

```bash
mkdir -p screenshots
adb exec-out screencap -p > screenshots/home.png
```

Navigate to another tab before capturing the next screenshot, then save it with a suitable name, such as `screenshots/monitoring.png`, `screenshots/recommendations.png`, `screenshots/map.png`, or `screenshots/field.png`. Once an image is available, embed it in this section using Markdown, for example:

```markdown
![GEMOY home screen](screenshots/home.png)
```
