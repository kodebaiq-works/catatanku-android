# Kebijakan Privasi (Privacy Policy) — Catatanku

**Terakhir diperbarui:** 31 Desember 2026  
**ID Aplikasi:** `id.catatanku.app`

Ringkasan singkat: **Semua catatan Anda tetap berada di perangkat Anda sendiri.** Catatanku tidak mengumpulkan, menjual, membagikan, maupun mengirim data pribadi ke server mana pun.

## 1. Data yang Disimpan Secara Lokal

Aplikasi Catatanku hanya menyimpan data berikut di dalam penyimpanan internal perangkat Anda:
- **Isi catatan & checklist**: judul, teks catatan, status centang, kategori, warna kartu, status sematan (*pin*), arsip, dan sampah (*trash*), disimpan menggunakan database lokal SQLite.
- **Preferensi aplikasi**: mode tampilan (Grid/List), tema (Terang/Gelap/Sistem), dan pilihan pengurutan catatan, disimpan secara lokal di perangkat.

## 2. Pengumpulan & Pelacakan Data

Catatanku:
- **Tidak** memiliki server backend atau layanan cloud.
- **Tidak** memakai SDK analitik, pelacakan (*telemetry*), ataupun jaringan iklan.
- **Tidak** meminta izin akun, lokasi, kontak, mikrofon, maupun kamera.

## 3. Backup `.json` & Fitur Bagikan (Share)

- Saat Anda memilih **Ekspor Backup `.json`**, aplikasi menulis file hanya ke lokasi yang Anda pilih sendiri melalui *Storage Access Framework* (SAF) bawaan Android.
- Saat Anda memilih **Impor Backup `.json`**, aplikasi hanya membaca file yang Anda pilih sendiri.
- Saat Anda mengetuk tombol **Bagikan**, isi catatan diserahkan ke aplikasi tujuan yang Anda pilih (misalnya WhatsApp atau Telegram) dan tunduk pada kebijakan privasi aplikasi tujuan tersebut.
- **Catatan keamanan:** File hasil ekspor `.json` berbentuk teks biasa (*plaintext*), bukan file terenkripsi. Lindungi file cadangan tersebut jika berisi catatan sensitif.

## 4. Menghapus Data

Anda memiliki kendali penuh atas data Anda:
- Hapus catatan satuan melalui menu **Sampah → Hapus permanen**, atau gunakan **Kosongkan sampah**.
- Hapus seluruh data aplikasi melalui **Setelan HP → Aplikasi → Catatanku → Penyimpanan → Hapus data** (atau dengan meng-uninstall aplikasi).

## 5. Perubahan Kebijakan

Setiap perubahan pada kebijakan privasi ini (misalnya jika suatu saat ditambahkan fitur opsional baru) akan dicatat di file ini dan di `CHANGELOG.md`.

## 6. Pertanyaan

Pertanyaan terkait privasi aplikasi dapat diajukan melalui tab **Issues** di repositori GitHub proyek ini.
