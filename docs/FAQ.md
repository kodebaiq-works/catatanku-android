# Pertanyaan yang Sering Diajukan (FAQ)

## Penggunaan Aplikasi di HP

### 1. Apakah aplikasi ini butuh internet?
Tidak. Catatanku bekerja **100% offline** menggunakan database SQLite lokal di dalam perangkat Anda.

### 2. Kenapa muncul peringatan Google Play Protect saat install APK?
Hal itu wajar untuk APK hasil build pribadi yang ditandatangani dengan *debug keystore* (bukan diunduh dari Google Play Store). Selama kode sumber berasal dari repositori Anda sendiri, ketuk **Detail selengkapnya → Tetap instal**.

### 3. Apakah catatan saya aman saat update ke versi APK baru?
Selama **Application ID (`id.catatanku.app`)** dan **kunci penandatanganan (keystore)** tetap sama, memasang versi APK baru akan memperbarui aplikasi tanpa menghapus catatan lama. Namun, sangat disarankan rutin menekan **Ekspor Backup `.json`** sebelum melakukan update besar.

### 4. Bagaimana cara memindahkan catatan ke HP baru?
1. Di HP lama, ekspor catatan melalui fitur **Backup `.json`**.
2. Kirim file `.json` tersebut ke HP baru (kabel data, Nearby Share/Quick Share, atau cloud pribadi).
3. Di HP baru, pasang Catatanku lalu pilih **Impor Backup `.json`** dan arahkan ke file tersebut.

### 5. Apakah file backup `.json` terenkripsi?
Belum. Isi file backup `.json` bisa dibaca sebagai teks biasa. Simpan di folder atau layanan yang aman jika Anda mencatat informasi sensitif.

## GitHub & Build APK

### 6. Di mana lokasi unduh APK setelah build berhasil?
- **Cara utama:** tab **Code → Releases →** pilih rilis terbaru → ketuk **`Catatanku-v1.0.apk`** di bagian **Assets**.
- **Cara cadangan:** tab **Actions →** buka run berstatus **centang hijau (✓) →** gulir ke bagian **Artifacts →** unduh `Catatanku-APK` lalu ekstrak satu kali di File Manager HP.

### 7. Kenapa file `.zip` tidak boleh dihapus sebelum proyek terekstrak?
Jika folder `app/` dan `settings.gradle.kts` belum terbuka di tab **Code**, workflow build masih membutuhkan file `.zip` sebagai bahan kompilasi. Setelah seluruh proyek terekstrak penuh dan terlihat di tab **Code**, barulah file `.zip` aman dihapus.

### 8. Build di tab Actions tiba-tiba silang merah (✕), apa yang harus dilakukan?
Buka baris run yang merah → ketuk langkah yang gagal → salin bagian pesan error (biasanya di dekat tulisan `FAILURE:` atau `error:`). Anda dapat mengecek kesalahan indentasi YAML, kesalahan ketik XML/Kotlin, atau memastikan izin **Settings → Actions → General → Read and write permissions** tetap aktif.

### 9. Kenapa file yang baru di-upload tidak tampil di bawah `README.md`?
GitHub hanya merender otomatis file **`README.md`** di halaman depan repositori. File lain seperti `LICENSE`, `CHANGELOG.md`, `CONTRIBUTING.md`, dan `SECURITY.md` otomatis dikenali sebagai tab khusus di bagian kanan atas ringkasan repositori atau bisa diklik langsung dari daftar file.
