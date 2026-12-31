# Roadmap Pengembangan Catatanku

Peta jalan ini bersifat fleksibel dan dapat berubah mengikuti kebutuhan pengguna maupun kontribusi komunitas.

## v1.0.x — Fondasi & Stabilitas (Saat Ini)
- [x] Aplikasi native Android (Kotlin + Material Design 3 XML + ViewBinding).
- [x] Database SQLite lokal (`WAL` mode) 100% offline.
- [x] Catatan teks & checklist interaktif dengan badge progres.
- [x] 8 warna pastel adaptif (Light / Dark / Ikuti Sistem).
- [x] Sematkan (Pin), filter kategori, pencarian instan, Grid ↔ List, dan pengurutan.
- [x] Arsip, Sampah (Trash), Snackbar Undo, duplikat, autosave, dan bagikan catatan.
- [x] Ekspor / impor backup `.json` via Storage Access Framework.
- [x] Build APK otomatis lewat GitHub Actions + dokumentasi standar repositori.
- [ ] Penyempurnaan kontras, aksesibilitas (`contentDescription`), dan penanganan edge-case rotasi layar.

## v1.1.0 — Produktivitas Harian
- [ ] Pengingat notifikasi lokal (*reminder*) terjadwal menggunakan `AlarmManager` / `WorkManager`.
- [ ] Multi-pilih catatan (hapus, arsip, atau ubah warna sekaligus).
- [ ] Filter tambahan: hanya catatan ber-checklist atau yang sudah disematkan.
- [ ] Opsi ukuran font editor (Kecil / Normal / Besar).

## v1.2.0 — Keamanan & Privasi Tambahan
- [ ] Kunci catatan individual atau kunci aplikasi dengan PIN & biometrik (`BiometricPrompt`).
- [ ] Opsi enkripsi file backup `.json` dengan kata sandi (AES-GCM).
- [ ] Pengaturan *release keystore* via GitHub Secrets untuk distribusi publik yang lebih rapi.

## v2.0.0 — Eksplorasi Jangka Panjang
- [ ] Widget layar utama Android (tambah catatan cepat & tampilkan catatan sematan).
- [ ] Format teks ringan (tebal, miring, *heading*) atau dukungan Markdown dasar.
- [ ] Ekspor catatan satuan menjadi file `.txt` / `.md` / `.pdf`.
