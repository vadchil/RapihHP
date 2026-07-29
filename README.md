# RapihHP — Android Storage Cleaner & Performance Diagnostic

**RapihHP** adalah aplikasi pembersih penyimpanan dan diagnosis kinerja perangkat Android transparan, aman, dan tanpa iklan.

## Fitur Utama

- 🔍 **Pemindaian Penyimpanan Transparan**: Menganalisis file besar, screenshot lama, unduhan lama, APK tersimpan, dan file kosong.
- 👯 **Duplicate Finder Precision**: Identifikasi file yang benar-benar duplikat menggunakan SHA-256 hash.
- 📱 **App Usage Analyzer**: Menemukan aplikasi yang jarang digunakan (opsional menggunakan `UsageAccess`).
- 🛡️ **Safe by Default**: RapihHP tidak pernah menghapus file secara otomatis. Pengguna selalu meninjau file sebelum penghapusan.
- ⏰ **Scheduled Scan**: Pemindaian berkala otomatis tanpa tindakan penghapusan otomatis.
- ⚡ **Root Edition**: Kemampuan khusus untuk menganalisis dan membersihkan cache sistem/aplikasi secara bertahap pada perangkat yang di-root.

## Varian Aplikasi

1. **Standard Edition (`standard`)**: Menggunakan API Android resmi (MediaStore & SAF). Ditujukan untuk pengguna umum.
2. **Root Edition (`root`)**: Menyediakan fitur pembersihan cache berbasis `su` dengan validasi keamanan path ketat dan konfirmasi dua tahap (press-and-hold).

## Arsitektur & Teknologi

- **Bahasa**: Kotlin
- **UI**: Jetpack Compose + Material 3
- **DI**: Hilt
- **Database**: Room
- **Preferences**: DataStore
- **Background Work**: WorkManager

## Cara Membangun (Build)

### Persyaratan
- JDK 17+
- Android SDK 35

### Command Build & Test

```bash
# Menjalankan unit test dan lint
./gradlew lint test

# Membangun APK Standard Edition Debug
./gradlew assembleStandardDebug

# Membangun APK Root Edition Debug
./gradlew assembleRootDebug
```

## Kebijakan Privasi & Keamanan

RapihHP berjalan sepenuhnya secara **Lokal (Local-first)**. Tidak ada data penyimpanan, nama file, atau data penggunaan aplikasi yang dikirimkan ke server eksternal. Aplikasi tidak mengandung analitik atau pelacak.
