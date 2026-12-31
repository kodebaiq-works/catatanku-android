# Catatanku — Aplikasi Catatan Native Android (Kotlin + Material 3)

Aplikasi catatan **100% Native Android** (bukan WebView / bukan web yang dikonversi). Dibangun dengan Kotlin, Material Design 3, ViewBinding, dan database lokal SQLite.

## Fitur Utama
- **Buat, Edit, Hapus, Sematkan (Pin)** catatan dengan autosave otomatis.
- **Mode Catatan Teks & Checklist Interaktif** (centang tugas, coret otomatis, progres checklist di kartu).
- **8 Warna Pastel Adaptif** (otomatis nyaman di Mode Terang & Mode Gelap).
- **Kategori & Filter Cepat** (Umum, Kerja, Belajar, Ide, Belanja, Pribadi).
- **Pencarian Instan** di judul, isi, dan item checklist.
- **Tampilan Grid 2 Kolom (Staggered) ↔ List** + **Urutkan** (Terbaru Diubah, Terbaru Dibuat, Judul A-Z, Warna).
- **Arsip & Sampah (Trash)** lengkap dengan Pulihkan & Undo Snackbar.
- **Bagikan Catatan**, **Duplikat**, serta **Hitung Kata & Karakter**.
- **Ekspor & Impor Backup JSON** menggunakan Storage Access Framework (tanpa izin penyimpanan berisiko).
- **Mode Terang / Gelap / Ikuti Sistem** tersimpan otomatis.

## Cara Build APK di GitHub Actions
Proyek ini sudah dilengkapi workflow `.github/workflows/build-apk.yml`.
1. Push / upload proyek ke branch `main`.
2. Buka tab **Actions** di repositori GitHub.
3. Setelah build selesai (hijau), unduh `Catatanku-v1.0.apk` dari tab **Releases** atau **Artifacts**.
4. Install APK di HP Android Anda.

## Tech Stack
- **Bahasa:** Kotlin 1.9.24
- **UI:** Android SDK XML Views + Material Components 1.12.0 (Material 3) + ViewBinding
- **Database:** SQLite (`SQLiteOpenHelper`, WAL mode, query berparameter)
- **Build:** Gradle 8.7 + AGP 8.5.2 + JDK 17
- **Kompatibilitas:** `minSdk 24` (Android 7.0+) sampai Android terbaru (`compileSdk 34`, `targetSdk 34`).
