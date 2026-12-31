# Checklist Rilis Versi Baru APK

Gunakan daftar periksa ini setiap kali akan menaikkan versi **Catatanku** (misalnya dari `v1.0.0` ke `v1.1.0`).

## 1. Persiapan Kode & Versi
- [ ] Perbarui `versionCode` (naikkan +1) dan `versionName` (misalnya `"1.1.0"`) di `app/build.gradle.kts`.
- [ ] Pastikan tidak ada file sensitif (`*.jks`, `*.keystore`, password, data pribadi) ikut ter-commit.
- [ ] Pastikan nama file APK pada `.github/workflows/build-apk.yml` sudah sesuai jika ingin diubah (opsional).

## 2. Dokumentasi
- [ ] Pindahkan daftar perubahan dari bagian `[Unreleased]` ke versi baru (beserta tanggal rilis) di `CHANGELOG.md`.
- [ ] Perbarui `docs/ROADMAP.md` (centang fitur yang sudah selesai).
- [ ] Perbarui `PRIVACY.md` jika ada izin Android baru atau perubahan penanganan data.

## 3. Build & Pengujian di HP
- [ ] Tunggu workflow GitHub Actions selesai berstatus **centang hijau (✓)**.
- [ ] Unduh APK dari menu **Releases** atau **Artifacts**.
- [ ] Uji instalasi (termasuk uji *upgrade* dari versi sebelumnya tanpa menghapus data lama).
- [ ] Uji fungsi utama:
  - [ ] Buat, ubah, dan autosave catatan teks & checklist.
  - [ ] Pin, kategori, pencarian instan, Grid ↔ List, dan urutan sortir.
  - [ ] Arsip, Sampah, Undo, dan hapus permanen.
  - [ ] Mode Terang dan Mode Gelap (pastikan kontras warna kartu tetap terbaca jelas).
  - [ ] Ekspor dan impor ulang file backup `.json`.

## 4. Publikasi Rilis
- [ ] Pastikan rilis di tab **Releases** memiliki catatan perubahan singkat (bisa salin dari `CHANGELOG.md`).
- [ ] Uji tautan unduhan file `.apk` di bagian **Assets**.
