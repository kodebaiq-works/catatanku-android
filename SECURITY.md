# Kebijakan Keamanan (Security Policy)

Keamanan data catatan dan integritas file APK adalah prioritas utama proyek **Catatanku** (`id.catatanku.app`).

## Versi yang Didukung

| Versi | Status Dukungan |
| :--- | :--- |
| `1.0.x` | ✅ Didukung aktif |
| `< 1.0.0` | ❌ Tidak didukung |

## Cara Melaporkan Kerentanan Keamanan

**Mohon jangan melaporkan celah keamanan melalui Issue publik.**

Jika Anda menemukan potensi kerentanan (misalnya celah injeksi SQLite, parsing backup JSON berbahaya, kebocoran izin, atau risiko pada workflow GitHub Actions):
1. Buka tab **Security** di halaman repositori GitHub ini.
2. Pilih **Advisories** → **Report a vulnerability** (pastikan fitur *Private vulnerability reporting* diaktifkan di **Settings → Code security** repositori).
3. Sertakan detail berikut agar cepat ditangani:
   - Deskripsi singkat kerentanan dan potensi dampaknya.
   - Langkah reproduksi (*steps to reproduce*) atau contoh file JSON/skenario pemicu.
   - Versi APK/commit dan versi Android yang diuji.
   - Saran perbaikan jika tersedia.

## Arsitektur Keamanan & Catatan Penting

- **Offline 100%**: Catatanku tidak memerlukan koneksi internet dan tidak mengirim data ke server eksternal mana pun.
- **Database lokal aman**: kueri SQLite menggunakan *parameterized queries* untuk mencegah SQL injection lokal.
- **Izin penyimpanan minimal**: ekspor dan impor backup `.json` memakai *Storage Access Framework* (SAF) bawaan Android sehingga aplikasi hanya mengakses file yang dipilih langsung oleh pengguna.
- **File backup `.json` belum terenkripsi**: simpan file cadangan `.json` di lokasi yang aman dan jangan meng-upload-nya ke repositori publik jika berisi informasi pribadi atau rahasia.
- **Penggunaan debug keystore**: APK bawaan dari workflow `build-apk.yml` dikompilasi menggunakan *debug keystore* standar untuk pemakaian pribadi (munculnya peringatan Google Play Protect adalah wajar). Jika suatu saat Anda berencana merilis aplikasi ke publik atau Google Play Store, buat **release keystore** pribadi dan simpan di **GitHub Secrets**—**jangan pernah** meng-commit file `.jks` atau `.keystore` ke dalam repositori.
