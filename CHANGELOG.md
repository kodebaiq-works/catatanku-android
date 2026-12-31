# Changelog

Semua perubahan penting pada proyek **Catatanku** (`id.catatanku.app`) dicatat di file ini.

Format mengacu pada [Keep a Changelog](https://keepachangelog.com/id-ID/1.1.0/) dan penomoran versi mengikuti [Semantic Versioning](https://semver.org/lang/id/).

## [Unreleased]

### Planned
- Pengingat notifikasi lokal (reminder) untuk catatan dan daftar tugas.
- Kunci catatan dengan PIN atau autentikasi biometrik (sidik jari).
- Opsi enkripsi file backup `.json` dengan kata sandi.
- Widget layar utama Android untuk melihat catatan sematan dan tambah cepat.

## [1.0.0] - 2026-12-31

### Added
- **Catatan Teks & Mode Checklist Interaktif**: kotak centang, coret teks otomatis (*strikethrough*), tombol tambah item cepat, dan badge progres (contoh: `✓ 2/4 selesai`) pada kartu utama.
- **Desain Material Design 3**: antarmuka XML Views + ViewBinding dengan **8 warna pastel adaptif** yang otomatis menyesuaikan kontras pada Mode Terang, Mode Gelap, maupun Ikuti Sistem.
- **Sematkan (Pin), Kategori & Pencarian Instan**: filter cepat (`Semua`, `Umum`, `Kerja`, `Belajar`, `Ide`, `Belanja`, `Pribadi`), catatan sematan selalu di posisi teratas, serta pencarian di judul, isi, kategori, dan item checklist.
- **Tata Letak & Pengurutan Fleksibel**: alih tampilan Grid 2 kolom (*Staggered*) ↔ List, dengan urutan berdasarkan terbaru diubah, terbaru dibuat, judul A–Z, atau warna.
- **Arsip, Sampah (Trash) & Undo**: dilengkapi *Snackbar* **Urungkan**, fitur pulihkan catatan, duplikat catatan, kosongkan sampah, dan dialog konfirmasi hapus permanen.
- **Autosave, Statistik & Bagikan**: simpan otomatis saat keluar editor, penghitung kata/karakter, dan fitur bagikan catatan teks/checklist ke aplikasi lain (WhatsApp, Telegram, dll.).
- **Ekspor & Impor Backup `.json`**: menggunakan *Storage Access Framework* (SAF) bawaan Android tanpa izin penyimpanan berisiko.
- **Database Lokal SQLite (Offline 100%)**: `WAL` mode, *parameterized queries*, dan 3 catatan contoh siap pakai saat pertama kali dibuka.
- **Ikon Launcher Adaptif**: ikon vektor untuk Android 8.0+ dan aset PNG (`mdpi`–`xxxhdpi`) untuk Android 7.0–7.1.
- **Otomasi Build APK**: dukungan kompilasi otomatis APK native Android (`minSdk 24`, `compileSdk 34`, `targetSdk 34`, Java 17, Gradle 8.7) melalui GitHub Actions.

### Documentation & Repository Standards
- Menambahkan `LICENSE` (MIT), `CHANGELOG.md`, `CONTRIBUTING.md`, `CODE_OF_CONDUCT.md`, `SECURITY.md`, `PRIVACY.md`, dan `THIRD_PARTY_NOTICES.md`.
- Menambahkan `.gitignore`, `.editorconfig`, `.gitattributes`, dokumentasi di `docs/`, serta template Issue/PR dan Dependabot di `.github/`.
