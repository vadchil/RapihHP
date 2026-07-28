# PRODUCT REQUIREMENTS DOCUMENT

# RapihHP — Android Storage Cleaner & Performance Diagnostic

**Status:** Siap diimplementasikan
**Versi dokumen:** 1.0
**Platform:** Android
**Bahasa aplikasi:** Bahasa Indonesia
**Working title:** RapihHP
**Package dasar:** `com.rapihhp.app`

---

# 0. Instruksi untuk Claude Code

Dokumen ini adalah **single source of truth** untuk pembangunan aplikasi RapihHP.

Claude Code wajib:

1. Membaca seluruh PRD sebelum membuat atau mengubah kode.
2. Membuat aplikasi secara bertahap mengikuti urutan milestone pada dokumen ini.
3. Tidak menambahkan fitur di luar scope tanpa kebutuhan teknis yang jelas.
4. Tidak mengubah fitur aman menjadi penghapusan otomatis.
5. Tidak membuat klaim palsu seperti:

   * mempercepat HP 300%;
   * menambah RAM;
   * memperbaiki prosesor;
   * membuat HP benar-benar seperti baru;
   * meningkatkan baterai secara instan.
6. Menggunakan API Android resmi apabila tersedia.
7. Menjalankan build, unit test, dan Android lint setelah setiap milestone.
8. Memperbaiki seluruh error build sebelum melanjutkan milestone berikutnya.
9. Tidak meninggalkan placeholder, pseudocode, atau TODO pada fitur inti.
10. Menggunakan asumsi dalam PRD ini tanpa meminta pertanyaan produk tambahan, kecuali implementasi benar-benar terblokir oleh informasi eksternal seperti keystore atau nama repository.

Prioritas ketika terjadi konflik:

```text
Keamanan data pengguna
> Aturan platform Android
> Stabilitas aplikasi
> Requirement dalam PRD
> Kenyamanan implementasi
```

---

# 1. Ringkasan Produk

RapihHP adalah aplikasi Android untuk:

* mendiagnosis penyebab umum HP terasa lambat;
* menganalisis penggunaan penyimpanan;
* menemukan file besar;
* menemukan file duplikat yang benar-benar identik;
* menemukan screenshot dan unduhan lama;
* menemukan file APK yang tertinggal;
* membantu pengguna menghapus aplikasi yang jarang digunakan;
* memberikan rekomendasi pembersihan yang transparan;
* menghapus atau memindahkan file ke trash hanya setelah persetujuan pengguna.

RapihHP bukan aplikasi “RAM booster” dan tidak boleh menjalankan proses mematikan aplikasi secara agresif.

Produk memiliki dua varian:

```text
standard
root
```

Varian `standard` bekerja menggunakan API Android resmi dan ditujukan untuk pengguna umum.

Varian `root` memiliki kemampuan tambahan pada perangkat yang sudah mendapatkan akses root. Semua fungsi root harus bersifat opsional, transparan, dan memiliki pengamanan ketat.

---

# 2. Masalah yang Diselesaikan

Pengguna sering mengalami HP lambat tanpa mengetahui penyebabnya. Mereka kemudian menginstal aplikasi cleaner yang:

* memberikan informasi palsu;
* menampilkan angka sampah yang tidak transparan;
* menutup aplikasi secara agresif;
* menampilkan terlalu banyak iklan;
* meminta izin berlebihan;
* menghapus data tanpa penjelasan;
* mengklaim dapat meningkatkan RAM atau prosesor.

RapihHP menyelesaikan masalah tersebut dengan pendekatan:

```text
Analisis → Penjelasan → Rekomendasi → Persetujuan → Tindakan
```

Aplikasi tidak boleh langsung melakukan:

```text
Analisis → Hapus otomatis
```

---

# 3. Tujuan Produk

## 3.1 Tujuan utama

RapihHP harus membantu pengguna:

1. Mengetahui kondisi penyimpanan perangkat.
2. Mengetahui kategori yang menggunakan ruang terbesar.
3. Menemukan file yang aman untuk ditinjau.
4. Menghapus file secara sadar dan terkendali.
5. Mengetahui aplikasi yang sudah lama tidak digunakan.
6. Mempertahankan ruang kosong yang cukup.
7. Menjalankan pemindaian berkala tanpa melakukan penghapusan otomatis.
8. Memahami keterbatasan perangkat tanpa klaim menyesatkan.

## 3.2 Indikator keberhasilan produk

MVP dianggap berhasil apabila pengguna dapat:

* menyelesaikan onboarding;
* memindai penyimpanan;
* melihat file besar;
* melihat screenshot lama;
* melihat unduhan lama;
* melihat APK tersimpan;
* menemukan file duplikat;
* memilih file;
* mengonfirmasi penghapusan melalui mekanisme yang aman;
* melihat jumlah ruang yang berhasil dibebaskan;
* melihat riwayat pembersihan;
* menghasilkan APK melalui GitHub Actions.

---

# 4. Non-Goals

Versi awal tidak bertujuan untuk:

* melakukan factory reset;
* memperbaiki kerusakan hardware;
* meningkatkan kapasitas RAM;
* melakukan overclock atau underclock;
* menghapus seluruh cache tanpa persetujuan;
* menghapus data aplikasi;
* menghapus akun pengguna;
* menghapus file sistem;
* menghapus folder WhatsApp atau aplikasi lain secara buta;
* melakukan antivirus berbasis cloud;
* mengunggah nama atau isi file ke server;
* mencari foto yang “mirip” menggunakan AI;
* melakukan kompresi foto atau video;
* menjadi file manager lengkap;
* menjadi pengganti aplikasi Settings;
* memaksa berhenti aplikasi secara massal;
* membersihkan RAM setiap beberapa menit;
* menampilkan iklan pada MVP.

---

# 5. Target Pengguna

## 5.1 Pengguna umum

Karakteristik:

* menggunakan HP Android setiap hari;
* sering kehabisan penyimpanan;
* tidak memahami folder sistem;
* takut menghapus foto atau dokumen penting;
* membutuhkan penjelasan sederhana;
* tidak memiliki akses root.

## 5.2 Pengguna tingkat lanjut

Karakteristik:

* memahami risiko akses root;
* menggunakan Magisk atau mekanisme root serupa;
* ingin menghapus cache lebih dalam;
* mampu membaca detail teknis;
* menerima bahwa fitur root memiliki risiko lebih tinggi.

---

# 6. Prinsip Produk

## 6.1 Transparan

Setiap rekomendasi harus menjelaskan:

* apa yang ditemukan;
* mengapa file direkomendasikan;
* berapa ukuran file;
* lokasi atau kategori file;
* konsekuensi penghapusan.

## 6.2 User-controlled

Tidak ada file yang dihapus hanya karena aplikasi menemukannya.

## 6.3 Local-first

Seluruh pemindaian, hashing, analisis, dan riwayat dilakukan di perangkat.

MVP tidak memiliki backend dan tidak membutuhkan login.

## 6.4 Safe by default

Apabila API Android menyediakan mekanisme trash atau dialog persetujuan sistem, gunakan mekanisme tersebut.

## 6.5 Tidak menyesatkan

Gunakan istilah:

* “ruang yang dapat ditinjau”;
* “file yang direkomendasikan untuk diperiksa”;
* “potensi ruang yang dapat dibebaskan.”

Jangan langsung menyebut semua hasil pemindaian sebagai “sampah”.

---

# 7. Batasan Platform Android

Android modern menggunakan scoped storage. Aplikasi harus mengakses media melalui `MediaStore` dan dokumen melalui Storage Access Framework apabila memungkinkan. Akses semua file menggunakan `MANAGE_EXTERNAL_STORAGE` merupakan akses khusus dan tidak menghilangkan seluruh pembatasan penyimpanan.

Pada Android 14 dan versi setelahnya, pengguna dapat memberikan akses hanya pada foto dan video tertentu. Aplikasi harus dapat berjalan dalam mode akses terbatas dan menjelaskan apabila hasil pemindaian tidak mencakup seluruh media.

Penghapusan atau pemindahan media milik aplikasi lain harus menggunakan mekanisme persetujuan sistem seperti `MediaStore.createTrashRequest()` atau request terkait apabila diperlukan.

`UsageStatsManager` dapat digunakan untuk membaca statistik penggunaan aplikasi setelah pengguna memberikan Usage Access melalui pengaturan perangkat.

Pekerjaan pemindaian berkala harus menggunakan WorkManager. WorkManager dirancang untuk pekerjaan background persisten, termasuk pekerjaan satu kali dan periodik.

Izin `MANAGE_EXTERNAL_STORAGE` dan akses daftar aplikasi secara luas dapat terkena kebijakan khusus Google Play. Karena itu, varian standard tidak boleh bergantung pada izin tersebut untuk fungsi dasarnya.

---

# 8. Varian Aplikasi

Gunakan Android product flavors:

```kotlin
productFlavors {
    create("standard") {
        dimension = "distribution"
        applicationIdSuffix = ""
        buildConfigField("boolean", "ROOT_FEATURES_ENABLED", "false")
    }

    create("root") {
        dimension = "distribution"
        applicationIdSuffix = ".root"
        buildConfigField("boolean", "ROOT_FEATURES_ENABLED", "true")
    }
}
```

Hasil package:

```text
Standard: com.rapihhp.app
Root:     com.rapihhp.app.root
```

Kedua aplikasi dapat dipasang bersamaan.

## 8.1 Standard edition

Menggunakan:

* MediaStore;
* Storage Access Framework;
* UsageStatsManager;
* WorkManager;
* Android system intents;
* user confirmation dialogs.

Standard edition tidak boleh menjalankan perintah `su`.

## 8.2 Root edition

Root edition menggunakan fitur standard ditambah `RootGateway`.

Fitur root tersembunyi sampai:

1. Perangkat terdeteksi memiliki akses root.
2. Pengguna membuka menu “Fitur Root”.
3. Pengguna membaca peringatan.
4. Pengguna mengaktifkan toggle.
5. Pengguna memberikan akses root melalui root manager.

Root edition tidak boleh diasumsikan cocok untuk Google Play. Distribusi utama root edition adalah GitHub Release.

---

# 9. Teknologi

Gunakan:

```text
Language             Kotlin
UI                   Jetpack Compose
Design system        Material 3
Architecture         MVVM + repository pattern
Dependency injection Hilt
Async                Kotlin Coroutines + Flow
Database             Room
Preferences          DataStore Preferences
Background tasks     WorkManager
File/media access    MediaStore + SAF
Navigation           Navigation Compose
Build system         Gradle Kotlin DSL
Testing              JUnit + AndroidX Test + Compose UI Test
CI/CD                GitHub Actions
```

Gunakan versi dependency stabil terbaru yang kompatibel pada waktu implementasi.

Jangan gunakan versi alpha, beta, RC, atau preview tanpa kebutuhan yang tidak dapat dihindari.

Gunakan:

```text
minSdk = 26
compileSdk = versi stabil terbaru yang tersedia
targetSdk = versi stabil terbaru yang diwajibkan atau didukung
Java toolchain = 17 atau versi yang diwajibkan AGP stabil
```

Jangan menggunakan Android SDK preview.

---

# 10. Arsitektur Project

Gunakan satu application module pada MVP agar project tidak terlalu kompleks.

Struktur package:

```text
app/src/main/java/com/rapihhp/app/
├── RapihHpApplication.kt
├── MainActivity.kt
├── core/
│   ├── database/
│   ├── datastore/
│   ├── dispatchers/
│   ├── model/
│   ├── navigation/
│   ├── permission/
│   ├── result/
│   ├── ui/
│   └── util/
├── data/
│   ├── cleanup/
│   ├── files/
│   ├── media/
│   ├── root/
│   ├── scan/
│   ├── usage/
│   └── repository/
├── domain/
│   ├── repository/
│   └── usecase/
├── feature/
│   ├── onboarding/
│   ├── dashboard/
│   ├── scan/
│   ├── largefiles/
│   ├── duplicates/
│   ├── categories/
│   ├── apps/
│   ├── cleanup/
│   ├── history/
│   ├── root/
│   └── settings/
└── worker/
```

Flavor-specific implementation:

```text
app/src/standard/java/com/rapihhp/app/data/root/
└── StandardRootGateway.kt

app/src/root/java/com/rapihhp/app/data/root/
└── SuRootGateway.kt
```

Domain dan UI tidak boleh menjalankan shell command secara langsung.

Semua operasi root harus melalui:

```kotlin
interface RootGateway
```

---

# 11. Model Data Utama

## 11.1 ScannedFile

```kotlin
data class ScannedFile(
    val stableId: String,
    val uri: String,
    val displayName: String,
    val sizeBytes: Long,
    val mimeType: String?,
    val category: FileCategory,
    val relativePath: String?,
    val dateModifiedEpochSeconds: Long?,
    val dateAddedEpochSeconds: Long?,
    val source: FileSource,
    val canRequestTrash: Boolean,
    val canRequestDelete: Boolean,
    val hash: String? = null
)
```

## 11.2 ScanSession

```kotlin
data class ScanSession(
    val id: String,
    val startedAt: Long,
    val completedAt: Long?,
    val status: ScanStatus,
    val filesScanned: Long,
    val bytesScanned: Long,
    val duplicateBytes: Long,
    val reclaimableCandidateBytes: Long,
    val errorMessage: String?
)
```

## 11.3 DuplicateGroup

```kotlin
data class DuplicateGroup(
    val id: String,
    val hash: String,
    val sizePerFileBytes: Long,
    val files: List<ScannedFile>
)
```

## 11.4 CleanupRecord

```kotlin
data class CleanupRecord(
    val id: String,
    val timestamp: Long,
    val itemCount: Int,
    val requestedBytes: Long,
    val confirmedBytes: Long?,
    val cleanupType: CleanupType,
    val status: CleanupStatus
)
```

Jangan menyimpan thumbnail atau isi file di Room.

---

# 12. Navigasi Utama

Gunakan bottom navigation dengan empat menu:

```text
Beranda
Bersihkan
Aplikasi
Pengaturan
```

Halaman tambahan dibuka melalui navigation route:

```text
onboarding
scan
large-files
duplicates
screenshots
downloads
apk-files
cleanup-review
cleanup-result
history
root-tools
about
```

---

# 13. Onboarding dan Permission

## 13.1 Layar onboarding

Onboarding terdiri dari tiga halaman:

### Halaman 1 — Kenali penyebab HP lambat

Copy utama:

```text
RapihHP membantu menemukan file besar, file duplikat,
unduhan lama, dan aplikasi yang jarang digunakan.
```

### Halaman 2 — Tidak menghapus diam-diam

Copy utama:

```text
Anda selalu dapat meninjau file sebelum menghapusnya.
RapihHP tidak akan menghapus file secara otomatis.
```

### Halaman 3 — Privasi lokal

Copy utama:

```text
Pemindaian dilakukan langsung di perangkat.
Nama dan isi file tidak dikirim ke server.
```

Tombol:

```text
Mulai
```

## 13.2 Strategi permission

Jangan meminta semua permission saat aplikasi pertama dibuka.

Permission diminta secara kontekstual.

Contoh:

* Media permission diminta ketika pengguna memulai scan.
* Usage Access diminta ketika membuka menu Aplikasi.
* SAF folder access diminta ketika pengguna memilih “Pindai folder lain”.
* Root access diminta ketika pengguna menjalankan fitur root pertama kali.

Ketika permission ditolak:

* jangan crash;
* jangan memunculkan dialog berulang;
* jelaskan fitur mana yang terbatas;
* sediakan tombol “Buka Pengaturan”;
* izinkan pengguna melanjutkan dalam mode terbatas.

---

# 14. Dashboard

Dashboard menampilkan:

## 14.1 Storage overview

Tampilkan:

```text
Total penyimpanan
Ruang terpakai
Ruang tersedia
Persentase ruang tersedia
```

Status ruang:

```text
Hijau  : ruang kosong >= 20%
Kuning : ruang kosong 10% sampai <20%
Merah  : ruang kosong <10%
```

Warna bukan diagnosis kerusakan. Status hanya menggambarkan ruang penyimpanan.

## 14.2 Kartu rekomendasi

Kartu yang dapat muncul:

* Penyimpanan hampir penuh.
* Ada file berukuran besar.
* Ada screenshot lama.
* Ada unduhan lama.
* Ada APK yang tersimpan.
* Ada file duplikat.
* Pemindaian belum pernah dilakukan.
* Hasil scan sudah lebih dari tujuh hari.
* Usage Access belum diberikan.

## 14.3 Tombol utama

```text
Pindai Sekarang
```

Tampilkan tanggal pemindaian terakhir.

---

# 15. Sistem Pemindaian

## 15.1 Jenis scan

### Quick Scan

Memindai metadata yang tersedia melalui:

* MediaStore Images;
* MediaStore Video;
* MediaStore Audio;
* MediaStore Downloads;
* MediaStore Files apabila akses tersedia.

### Folder Scan

Pengguna memilih folder melalui SAF menggunakan `ACTION_OPEN_DOCUMENT_TREE`.

Akses folder yang diberikan harus disimpan menggunakan persistable URI permission.

### Root Scan

Hanya tersedia pada root flavor setelah root diaktifkan.

## 15.2 Perilaku scan

Scan harus:

* berjalan di `Dispatchers.IO`;
* dapat dibatalkan;
* menampilkan progress;
* tidak menahan reference Activity;
* tidak membaca seluruh file ke memori;
* melakukan paging atau batch processing;
* menyimpan hasil metadata secara incremental;
* menangani file yang hilang selama scan;
* menangani permission yang dicabut;
* menangani storage volume yang dilepas;
* tidak crash pada nama file Unicode;
* tidak crash pada ukuran file nol.

## 15.3 Progress UI

Tampilkan:

```text
Kategori yang sedang dipindai
Jumlah file ditemukan
Ukuran metadata yang dianalisis
Tombol batalkan
```

Jangan menampilkan progress palsu.

Apabila total file tidak dapat diketahui, gunakan indeterminate progress.

## 15.4 Hasil scan

Hasil scan menampilkan:

* jumlah file;
* ukuran total yang dianalisis;
* file besar;
* screenshot lama;
* unduhan lama;
* APK;
* file kosong;
* kandidat duplikat;
* error atau kategori yang tidak dapat diakses.

---

# 16. File Besar

## 16.1 Definisi

Default file besar:

```text
>= 100 MB
```

Pengguna dapat memilih batas:

```text
25 MB
50 MB
100 MB
250 MB
500 MB
1 GB
```

## 16.2 Tampilan

Setiap item menampilkan:

* nama file;
* ukuran;
* jenis file;
* lokasi relatif;
* tanggal perubahan;
* thumbnail apabila tersedia;
* checkbox;
* menu detail.

Sorting:

```text
Terbesar
Terkecil
Terbaru
Terlama
Nama
```

Filtering:

```text
Semua
Video
Gambar
Audio
Dokumen
Arsip
APK
Lainnya
```

## 16.3 Acceptance criteria

* Pengguna dapat melihat file terbesar.
* Sorting tidak mengubah selection.
* File tidak terhapus ketika hanya dipilih.
* File baru diproses setelah masuk halaman review.
* File yang sudah hilang ditandai dan dilewati dengan aman.

---

# 17. Duplicate Finder

## 17.1 Scope

MVP hanya mendeteksi **exact duplicate**, bukan foto yang terlihat mirip.

Dua file dinyatakan duplikat hanya apabila:

```text
Ukuran sama
dan
SHA-256 penuh sama
```

## 17.2 Algoritma

Gunakan tahapan:

```text
1. Abaikan file berukuran 0 byte dari duplicate scan.
2. Kelompokkan file berdasarkan ukuran.
3. Abaikan kelompok yang hanya berisi satu file.
4. Hitung fingerprint awal untuk kandidat.
5. Kelompokkan kembali berdasarkan fingerprint.
6. Hitung SHA-256 penuh untuk kandidat yang masih sama.
7. Buat DuplicateGroup hanya untuk hash dengan anggota >1.
```

Fingerprint awal:

```text
SHA-256 dari maksimal 64 KiB pertama
+ ukuran file
```

Full hash:

* gunakan stream;
* buffer terbatas;
* proses di IO dispatcher;
* mendukung cancellation;
* jangan memuat seluruh file ke RAM.

## 17.3 Aturan selection

Aplikasi tidak boleh otomatis memilih seluruh anggota kelompok.

Dalam setiap kelompok, minimal satu file harus tetap tidak terpilih.

Tampilkan rekomendasi “Pertahankan” berdasarkan:

1. File berada di folder Camera/DCIM.
2. File memiliki resolusi lebih tinggi jika metadata tersedia.
3. File memiliki tanggal lebih lama.
4. Jika tidak dapat menentukan, pilih file pertama hanya sebagai rekomendasi, bukan keputusan otomatis.

Pengguna tetap menentukan file yang dihapus.

## 17.4 Tampilan kelompok

Setiap kelompok menampilkan:

* jumlah file;
* ukuran setiap file;
* potensi ruang yang dapat dibebaskan;
* thumbnail;
* lokasi;
* tanggal;
* label rekomendasi pertahankan.

---

# 18. Kategori Pembersihan

## 18.1 Screenshot lama

Kriteria default:

```text
Kategori screenshot
dan
umur lebih dari 30 hari
```

Filter umur:

```text
7 hari
30 hari
90 hari
1 tahun
```

## 18.2 Unduhan lama

Kriteria default:

```text
File dalam kategori Downloads
dan
umur lebih dari 30 hari
```

Jangan menganggap seluruh download sebagai sampah.

## 18.3 APK tersimpan

Temukan file dengan:

* MIME type APK yang sesuai; atau
* ekstensi `.apk`.

Tampilkan informasi bahwa menghapus APK tersimpan tidak menghapus aplikasi yang sudah terpasang.

## 18.4 File kosong

File kosong adalah file berukuran nol byte.

Jangan menampilkan folder sebagai file kosong.

## 18.5 File sementara

Standard flavor hanya boleh menampilkan file sementara dari:

* folder yang dipilih pengguna melalui SAF;
* shared storage yang memang dapat diakses.

Ekstensi kandidat:

```text
.tmp
.temp
.part
.crdownload
```

File tersebut tetap harus ditinjau pengguna.

Jangan menghapus file `.nomedia`.

---

# 19. Analisis Aplikasi

## 19.1 Tujuan

Membantu pengguna menemukan aplikasi yang jarang digunakan.

## 19.2 Data yang ditampilkan

Untuk aplikasi yang dapat ditemukan secara legal melalui platform:

* nama aplikasi;
* icon;
* package name pada halaman detail;
* waktu penggunaan terakhir apabila tersedia;
* total foreground time dalam 30 hari;
* status tidak pernah digunakan dalam periode;
* tombol buka detail aplikasi;
* tombol uninstall melalui intent sistem.

Standard flavor tidak boleh memakai `QUERY_ALL_PACKAGES` hanya demi menampilkan seluruh aplikasi.

Prioritaskan aplikasi launchable/user-facing.

## 19.3 Kategori

```text
Tidak digunakan 30 hari
Tidak digunakan 90 hari
Sering digunakan
Usage data tidak tersedia
```

## 19.4 Uninstall

RapihHP tidak melakukan uninstall diam-diam.

Gunakan intent uninstall Android sehingga sistem meminta konfirmasi pengguna.

## 19.5 Larangan

Jangan:

* force-stop massal;
* disable aplikasi otomatis;
* uninstall melalui shell pada standard flavor;
* menyebut aplikasi sebagai berbahaya tanpa scanner keamanan;
* menghapus data aplikasi.

---

# 20. Review dan Penghapusan

## 20.1 Alur wajib

```text
Pilih file
→ Lihat ringkasan
→ Konfirmasi
→ Dialog sistem jika dibutuhkan
→ Eksekusi
→ Tampilkan hasil
```

## 20.2 Halaman review

Tampilkan:

* jumlah file;
* estimasi ukuran;
* daftar kategori;
* peringatan file tidak dapat dikembalikan apabila permanent delete;
* tombol kembali;
* tombol “Pindahkan ke Sampah” apabila didukung;
* tombol “Hapus” hanya jika trash tidak didukung.

## 20.3 Trash

Gunakan `MediaStore.createTrashRequest()` untuk media apabila tersedia dan sesuai.

Pengguna harus menyelesaikan dialog konfirmasi sistem.

Jangan menganggap tindakan berhasil hanya karena intent telah dibuka. Periksa kembali file atau hasil operasi.

## 20.4 Partial failure

Operasi dapat menghasilkan:

```text
Berhasil
Gagal
Dibatalkan pengguna
File sudah tidak ditemukan
Izin dicabut
```

Hasil harus menampilkan jumlah masing-masing.

Jangan membatalkan seluruh operasi hanya karena satu file gagal.

## 20.5 Ringkasan hasil

Copy contoh:

```text
Pembersihan selesai

28 file diproses
24 berhasil
2 sudah tidak ditemukan
2 gagal diproses

1,4 GB ruang berhasil dibebaskan
```

Gunakan ukuran yang benar-benar berhasil diproses, bukan estimasi awal.

---

# 21. Riwayat Pembersihan

Riwayat menyimpan:

* waktu;
* jenis tindakan;
* jumlah item;
* ukuran yang dikonfirmasi;
* status operasi.

Secara default, jangan menyimpan nama file dalam riwayat permanen.

Riwayat dapat dihapus pengguna.

Tombol:

```text
Hapus Riwayat
```

---

# 22. Scheduled Scan

## 22.1 Perilaku

Scheduled scan bersifat opt-in.

Pilihan:

```text
Mati
Mingguan
Dua mingguan
Bulanan
```

Gunakan unique periodic work agar tidak membuat jadwal duplikat.

## 22.2 Batasan

Scheduled scan:

* hanya menganalisis;
* tidak menghapus file;
* tidak membuka root prompt;
* tidak meminta permission dari background;
* tidak menjalankan full hashing jika perangkat sedang low battery;
* menghormati battery dan storage constraints.

Setelah menemukan rekomendasi, tampilkan notifikasi:

```text
RapihHP menemukan file yang dapat ditinjau.
Ketuk untuk melihat hasil.
```

Jangan menampilkan angka ruang yang dapat dibebaskan apabila scan belum selesai.

---

# 23. Root Edition

## 23.1 Tujuan root

Root digunakan untuk memberikan analisis dan pembersihan cache yang tidak dapat dilakukan standard edition.

Root bukan syarat utama agar aplikasi berfungsi.

## 23.2 RootGateway

Interface minimal:

```kotlin
interface RootGateway {
    suspend fun checkAvailability(): RootAvailability
    suspend fun requestAccess(): RootAccessResult
    suspend fun analyzeCacheTargets(): List<RootCacheTarget>
    suspend fun cleanSelectedCaches(
        targets: List<RootCacheTarget>
    ): RootCleanupResult
}
```

## 23.3 Root availability

Status:

```text
Unsupported
NotGranted
Granted
Denied
Error
```

Deteksi root tidak boleh membuat aplikasi crash apabila `su` tidak tersedia.

## 23.4 Fitur root yang diperbolehkan

Root MVP hanya boleh:

* membaca ukuran direktori cache aplikasi;
* membersihkan isi direktori cache aplikasi yang dipilih pengguna;
* menjalankan pembersihan cache sistem yang telah melalui adapter terkontrol;
* menemukan cache aplikasi yang sudah tidak terpasang;
* menampilkan estimasi ukuran sebelum tindakan.

## 23.5 Fitur root yang dilarang

Jangan pernah menghapus atau mengubah:

```text
/system
/vendor
/product
/boot
/recovery
/efs
/persist
/metadata
/data/system
/data/misc
/data/adb
/data/property
/data/keystore
/data/user_de
/data/media
```

Jangan:

* menghapus database aplikasi;
* menghapus shared preferences aplikasi;
* menghapus akun;
* menghapus folder `files`;
* menghapus folder `databases`;
* menghapus Dalvik/ART cache;
* menghapus aplikasi sistem;
* mengubah SELinux;
* melakukan remount system;
* menjalankan factory reset;
* menerima shell command bebas dari UI;
* menggunakan string dari pengguna sebagai perintah shell;
* menjalankan `rm -rf` terhadap path yang belum divalidasi.

## 23.6 Validasi path root

Sebelum menghapus cache:

1. Canonicalize path.
2. Pastikan path berada dalam allowlist cache.
3. Pastikan path tidak sama dengan root direktori allowlist.
4. Pastikan tidak mengandung `..`.
5. Pastikan bukan symbolic link menuju lokasi lain.
6. Pastikan target bukan block device.
7. Tampilkan package dan ukuran kepada pengguna.
8. Minta konfirmasi kedua.
9. Catat hasil, bukan isi file.

## 23.7 Konfirmasi root

Gunakan konfirmasi dua tahap:

### Tahap 1

Tampilkan daftar target dan ukurannya.

### Tahap 2

Pengguna menekan dan menahan tombol:

```text
Tahan untuk Bersihkan Cache
```

Root cleanup tidak boleh berjalan di background tanpa interaksi pengguna.

---

# 24. Pengaturan

Menu Pengaturan berisi:

```text
Jadwal pemindaian
Batas file besar
Umur screenshot lama
Umur unduhan lama
Tampilkan file tersembunyi pada folder SAF
Tema sistem/terang/gelap
Riwayat pembersihan
Kelola izin
Fitur root — root flavor saja
Tentang aplikasi
Kebijakan privasi lokal
```

Nilai default:

```text
File besar          100 MB
Screenshot lama     30 hari
Unduhan lama        30 hari
Scheduled scan      Mati
Tema                 Mengikuti sistem
Root feature         Mati
```

---

# 25. UI dan Visual

Gunakan Material 3.

Arah desain:

* bersih;
* tenang;
* tidak menakut-nakuti;
* tidak menggunakan animasi scan palsu;
* tidak menggunakan warna merah secara berlebihan;
* mendukung dark mode;
* ukuran teks dapat mengikuti font scale perangkat.

Komponen utama:

* storage progress indicator;
* recommendation cards;
* file list;
* filter chips;
* modal bottom sheet;
* confirmation dialog;
* empty state;
* error state;
* scan progress screen;
* result summary.

Semua teks harus berada di Android string resources.

Bahasa default:

```text
values-id/strings.xml
```

Sediakan struktur agar bahasa lain dapat ditambahkan kemudian.

---

# 26. Accessibility

Aplikasi harus:

* memiliki content description pada icon penting;
* memiliki touch target minimal sesuai panduan Material;
* tidak mengandalkan warna saja untuk status;
* mendukung TalkBack;
* mendukung font scaling;
* memberikan label pada progress indicator;
* memungkinkan navigasi keyboard dasar;
* tidak menggunakan teks kecil untuk informasi penting.

---

# 27. Privacy dan Security

## 27.1 Local processing

Tidak ada API backend pada MVP.

Jangan mengirim:

* nama file;
* path file;
* hash file;
* thumbnail;
* daftar aplikasi;
* statistik penggunaan;
* hasil root scan;
* riwayat penghapusan.

## 27.2 Logging

Debug build boleh mencatat:

* jumlah item;
* durasi operasi;
* jenis error;
* nama class.

Release build tidak boleh mencatat:

* nama file;
* path penuh;
* URI lengkap;
* hash;
* package yang dianggap sensitif;
* output shell root lengkap.

## 27.3 Analytics

Tidak ada analytics SDK pada MVP.

## 27.4 Network

Jangan meminta permission internet apabila aplikasi tidak membutuhkannya.

GitHub release update checker bukan bagian MVP.

---

# 28. Error Handling

Gunakan sealed result type.

Contoh:

```kotlin
sealed interface AppResult<out T> {
    data class Success<T>(val value: T) : AppResult<T>
    data class Failure(
        val error: AppError,
        val cause: Throwable? = null
    ) : AppResult<Nothing>
}
```

Kategori error:

```text
PermissionDenied
PermissionRevoked
FileNotFound
StorageUnavailable
UnsupportedOperation
UserCancelled
RootUnavailable
RootDenied
SecurityViolation
DatabaseError
Unknown
```

UI harus menampilkan pesan yang dapat dipahami pengguna.

Jangan menampilkan stack trace kepada pengguna.

---

# 29. Performance Requirements

Aplikasi harus:

* tidak melakukan file I/O pada main thread;
* tidak menampilkan ribuan thumbnail sekaligus;
* menggunakan lazy list;
* menggunakan thumbnail caching terbatas;
* menggunakan pagination atau batching;
* mendukung pembatalan scan;
* menutup seluruh cursor dan stream;
* tidak menyimpan byte file di database;
* tidak menghitung ulang hash jika metadata file belum berubah;
* menyimpan hash cache berdasarkan URI, ukuran, dan waktu perubahan;
* menghindari full hash ketika hanya ada satu file dengan ukuran tersebut.

Target teknis:

```text
Cold start target        < 2,5 detik pada perangkat menengah
Tidak ada ANR            selama scan dan cleanup
Memory scan              tidak bertambah linear terhadap ukuran file
File list                tetap responsif pada 10.000 item metadata
Operasi dapat dibatalkan maksimal beberapa detik setelah permintaan
```

Angka merupakan target pengembangan, bukan klaim pemasaran.

---

# 30. Database

Gunakan Room untuk:

```text
scan_sessions
scanned_files
file_hash_cache
cleanup_records
folder_permissions
```

Aturan:

* gunakan migration;
* jangan gunakan destructive migration pada release;
* database tidak menyimpan isi file;
* bersihkan metadata file yang sudah tidak ditemukan;
* sediakan maintenance setelah scan selesai;
* hash cache boleh dihapus melalui Settings.

---

# 31. Testing

## 31.1 Unit tests

Wajib mencakup:

* format ukuran file;
* klasifikasi kategori;
* umur file;
* grouping berdasarkan ukuran;
* fingerprint grouping;
* duplicate grouping;
* aturan mempertahankan minimal satu file;
* storage status;
* root path allowlist;
* root path blocklist;
* scan result aggregation;
* partial cleanup result;
* scheduling preferences.

## 31.2 Instrumented tests

Wajib mencakup:

* Room DAO;
* DataStore;
* navigation utama;
* permission state handling;
* cleanup review state;
* onboarding state.

## 31.3 Compose UI tests

Minimal:

* dashboard tampil;
* tombol scan membuka halaman scan;
* hasil scan membuka kategori;
* pemilihan file memperbarui total;
* konfirmasi cleanup tampil;
* permission denied state tampil;
* empty state tampil.

## 31.4 Root tests

Jangan menjalankan perintah root nyata dalam unit test.

Gunakan fake `RootGateway`.

Test wajib memverifikasi bahwa blocked path tidak pernah diteruskan ke executor.

---

# 32. Build Types

Gunakan:

```text
debug
release
```

Debug:

* application ID suffix bila diperlukan;
* verbose logging;
* debuggable;
* menggunakan debug signing.

Release:

* minify enabled setelah seluruh fitur stabil;
* resource shrinking enabled;
* release logging dibatasi;
* signed dengan keystore CI;
* tidak debuggable.

Build variants utama:

```text
standardDebug
standardRelease
rootDebug
rootRelease
```

---

# 33. GitHub Actions

GitHub Actions harus membangun project menggunakan Gradle Wrapper. Android mendukung build command line melalui Gradle Wrapper, termasuk task build dan test.

GitHub Releases dapat menyimpan APK sebagai binary release assets.

## 33.1 Workflow CI

Buat:

```text
.github/workflows/ci.yml
```

Trigger:

```text
pull_request
push ke main
```

Tahapan:

```text
Checkout
Setup Java
Validasi Gradle Wrapper
Android lint
Unit test
Build standardDebug
Build rootDebug
Upload kedua debug APK sebagai workflow artifacts
```

Command utama:

```bash
./gradlew lint test assembleStandardDebug assembleRootDebug
```

Nama artifact:

```text
RapihHP-standard-debug
RapihHP-root-debug
```

## 33.2 Workflow release

Buat:

```text
.github/workflows/release.yml
```

Trigger:

```text
push tag v*
```

Contoh:

```bash
git tag v0.1.0
git push origin v0.1.0
```

Workflow wajib:

1. Checkout.
2. Setup Java.
3. Decode keystore dari secret.
4. Menjalankan test.
5. Menjalankan lint.
6. Build `standardRelease`.
7. Build `rootRelease`.
8. Mengubah nama APK.
9. Menghasilkan SHA-256 checksum.
10. Membuat GitHub Release.
11. Mengunggah kedua APK dan checksum.
12. Menghasilkan release notes.

Nama asset:

```text
RapihHP-standard-v0.1.0.apk
RapihHP-root-v0.1.0.apk
SHA256SUMS.txt
```

Gunakan:

```yaml
permissions:
  contents: write
```

Repository secrets:

```text
KEYSTORE_BASE64
KEYSTORE_PASSWORD
KEY_ALIAS
KEY_PASSWORD
```

Keystore tidak boleh disimpan di repository.

Apabila secret signing belum tersedia:

* CI debug tetap harus berhasil;
* workflow release harus gagal dengan pesan jelas;
* jangan menghasilkan APK release unsigned;
* jangan mengganti release signing dengan debug key.

GitHub menyarankan release dibuat bersama aset terkait, dan release dapat menyertakan binary serta release notes.

---

# 34. Versioning

Gunakan Semantic Versioning:

```text
MAJOR.MINOR.PATCH
```

Contoh:

```text
0.1.0 MVP internal
0.2.0 Duplicate finder stabil
0.3.0 Root tools
1.0.0 Rilis stabil pertama
```

`versionName` berasal dari tag release.

`versionCode` menggunakan nomor run GitHub Actions atau nilai integer monotonik.

Tag wajib diawali `v`.

---

# 35. README

Claude Code harus membuat `README.md` yang berisi:

* deskripsi produk;
* screenshot placeholder;
* fitur standard;
* fitur root;
* batasan Android;
* cara build;
* cara menjalankan test;
* cara membuat release;
* daftar GitHub Secrets;
* peringatan root;
* privacy statement;
* status pengembangan.

README bukan pengganti PRD.

---

# 36. Milestone Implementasi

## Milestone 0 — Project bootstrap

Deliverables:

* project Android dapat dibangun;
* Compose dan Material 3 aktif;
* Hilt aktif;
* Room aktif;
* DataStore aktif;
* navigation dasar;
* product flavors standard dan root;
* CI workflow;
* tema terang dan gelap.

Definition of done:

```bash
./gradlew lint test assembleStandardDebug assembleRootDebug
```

harus berhasil.

## Milestone 1 — Onboarding dan dashboard

Deliverables:

* onboarding tiga layar;
* status onboarding disimpan;
* dashboard;
* storage overview;
* permission state;
* recommendation cards;
* empty states.

## Milestone 2 — Scanner dasar

Deliverables:

* MediaStore scanner;
* SAF folder scanner;
* progress;
* cancellation;
* Room persistence;
* scan result;
* error handling.

## Milestone 3 — Kategori pembersihan

Deliverables:

* file besar;
* screenshot lama;
* unduhan lama;
* APK;
* file kosong;
* filter dan sorting;
* file selection.

## Milestone 4 — Safe cleanup

Deliverables:

* review;
* trash request;
* delete request fallback;
* partial result;
* cleanup history;
* accurate reclaimed bytes.

## Milestone 5 — Duplicate finder

Deliverables:

* size grouping;
* fingerprint;
* SHA-256 penuh;
* hash cache;
* duplicate groups;
* selection safety;
* cancellation.

## Milestone 6 — App usage analyzer

Deliverables:

* Usage Access flow;
* launchable app list;
* last-used analysis;
* kategori 30/90 hari;
* app detail intent;
* uninstall intent.

## Milestone 7 — Scheduled scan

Deliverables:

* WorkManager;
* unique periodic work;
* constraints;
* notification;
* setting jadwal;
* tidak ada auto-delete.

## Milestone 8 — Root features

Deliverables:

* RootGateway;
* fake standard implementation;
* root availability;
* root consent;
* cache analysis;
* allowlist dan blocklist;
* selected cache cleanup;
* double confirmation;
* root security tests.

## Milestone 9 — Release hardening

Deliverables:

* release signing;
* ProGuard/R8 rules;
* release workflow;
* APK assets;
* checksum;
* README lengkap;
* privacy page;
* seluruh test berhasil.

Claude Code tidak boleh memulai milestone berikutnya sebelum milestone aktif dapat dibangun.

---

# 37. Definition of Done MVP

MVP selesai apabila:

1. Standard dan root flavor dapat dibangun.
2. Aplikasi tidak crash ketika permission ditolak.
3. Aplikasi dapat memindai media.
4. Aplikasi dapat memindai folder SAF.
5. Aplikasi dapat menemukan file besar.
6. Aplikasi dapat menemukan screenshot lama.
7. Aplikasi dapat menemukan unduhan lama.
8. Aplikasi dapat menemukan APK.
9. Aplikasi dapat menemukan exact duplicates.
10. Pengguna dapat meninjau file sebelum menghapus.
11. MediaStore trash atau delete request bekerja.
12. Partial failure ditangani.
13. Riwayat pembersihan tersedia.
14. Usage Access bersifat opsional.
15. Scheduled scan tidak menghapus file.
16. Root feature tidak aktif pada standard flavor.
17. Root executor menolak blocked path.
18. Seluruh unit test lulus.
19. Android lint lulus.
20. Push ke `main` menghasilkan debug APK artifact.
21. Push tag `v*` menghasilkan GitHub Release dengan APK.
22. Tidak ada file signing atau password dalam repository.
23. Tidak ada analytics dan upload data pengguna.
24. README menjelaskan batasan aplikasi.
25. Tidak ada klaim performa palsu.

---

# 38. Acceptance Test Manual

Sebelum rilis, lakukan skenario berikut:

## Perangkat tanpa permission

* Buka aplikasi.
* Tolak media permission.
* Pastikan aplikasi tidak crash.
* Pastikan mode terbatas dijelaskan.

## Perangkat dengan penyimpanan kosong

* Jalankan scan.
* Pastikan empty state tampil.
* Pastikan tidak ada rekomendasi palsu.

## Perangkat dengan banyak file

* Jalankan scan.
* Batalkan scan.
* Pastikan UI kembali responsif.
* Jalankan ulang.
* Pastikan hasil tidak terduplikasi.

## Duplicate test

* Buat tiga salinan file identik.
* Buat satu file dengan ukuran sama tetapi isi berbeda.
* Jalankan duplicate scan.
* Pastikan hanya file identik dikelompokkan.
* Pastikan minimal satu file tidak dipilih.

## Delete cancellation

* Pilih file.
* Buka dialog sistem.
* Batalkan.
* Pastikan file tidak dicatat sebagai berhasil dihapus.

## File disappeared

* Scan file.
* Hapus file dari aplikasi lain.
* Kembali ke RapihHP.
* Jalankan cleanup.
* Pastikan status “sudah tidak ditemukan” tampil.

## Usage Access

* Tolak Usage Access.
* Pastikan menu tetap dapat dibuka dengan penjelasan.
* Berikan akses.
* Pastikan data dapat dimuat ulang.

## Root unavailable

* Instal root APK pada perangkat non-root.
* Pastikan aplikasi standard tetap berfungsi.
* Pastikan root menu menampilkan “Root tidak tersedia”.

## Root denied

* Tolak prompt root.
* Pastikan aplikasi tidak crash.
* Pastikan tidak ada perintah pembersihan dijalankan.

## GitHub release

* Push tag semver.
* Pastikan workflow selesai.
* Pastikan release memiliki:

  * standard APK;
  * root APK;
  * checksum;
  * release notes.

---

# 39. Copy Utama

Gunakan copy berikut sebagai dasar.

## Dashboard normal

```text
Penyimpanan Anda masih dalam kondisi baik.
Lakukan pemindaian untuk menemukan file yang dapat ditinjau.
```

## Penyimpanan hampir penuh

```text
Ruang penyimpanan hampir penuh.
Meninjau file besar dan unduhan lama dapat membantu menyediakan ruang.
```

## Permission terbatas

```text
RapihHP hanya dapat memindai media yang Anda izinkan.
Anda tetap dapat menggunakan fitur lainnya.
```

## Exact duplicate

```text
File berikut memiliki isi yang sama persis.
Pastikan setidaknya satu salinan tetap disimpan.
```

## Root warning

```text
Fitur root memiliki akses lebih dalam ke perangkat.
Kesalahan penghapusan dapat menyebabkan kehilangan data.
RapihHP hanya akan membersihkan target yang Anda pilih.
```

## Tidak ada hasil

```text
Tidak ditemukan file pada kategori ini.
```

## Scan dibatalkan

```text
Pemindaian dibatalkan.
Hasil yang belum lengkap tidak digunakan sebagai rekomendasi akhir.
```

---

# 40. Keputusan Produk yang Dikunci

Claude Code tidak perlu meminta keputusan ulang untuk poin berikut:

```text
Nama sementara             RapihHP
Bahasa utama               Bahasa Indonesia
UI                         Jetpack Compose
Arsitektur                 MVVM + repository
Database                   Room
Preferences                DataStore
Background work            WorkManager
Standard storage           MediaStore + SAF
Minimum Android            API 26
Backend                    Tidak ada
Login                      Tidak ada
Analytics                  Tidak ada
Iklan                      Tidak ada pada MVP
Auto-delete                Dilarang
RAM booster                Dilarang
Factory reset              Dilarang
Duplicate type             Exact duplicate saja
Hash                       SHA-256
File besar default         100 MB
Screenshot lama default    30 hari
Unduhan lama default       30 hari
Scheduled scan default     Mati
Root distribution          GitHub Release
Release trigger            Git tag v*
```

---

# 41. Perintah Eksekusi untuk Claude Code

Setelah file ini diletakkan di root repository sebagai `PRD.md`, instruksi awal kepada Claude Code adalah:

```text
Read PRD.md completely and treat it as the single source of truth.

Start from Milestone 0. Inspect the existing repository before making changes.
Implement the milestones sequentially and do not skip safety requirements.

After each milestone, run:
./gradlew lint test assembleStandardDebug assembleRootDebug

Fix all build, test, and lint failures before continuing.
Do not leave TODO placeholders for core behavior.
Do not perform automatic deletion.
Do not execute root commands outside RootGateway.
Document completed work and remaining milestones in the final response.
```

---

# 42. Final Product Rule

RapihHP harus menjadi aplikasi yang membantu pengguna mengambil keputusan, bukan aplikasi yang berpura-pura dapat memperbaiki seluruh performa perangkat.

Prinsip final:

```text
Jangan hapus sesuatu yang tidak dipahami aplikasi.
Jangan hapus sesuatu yang belum disetujui pengguna.
Jangan menjanjikan sesuatu yang tidak dapat dilakukan Android.
```
