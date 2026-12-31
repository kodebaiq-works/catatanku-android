# Panduan Berkontribusi (Contributing Guide)

Terima kasih sudah tertarik membantu mengembangkan **Catatanku** (`id.catatanku.app`)! Kontribusi dalam bentuk laporan bug, usulan fitur, perbaikan dokumentasi, maupun kode Kotlin/XML sangat diterima.

## Cara Berkontribusi

### 1. Melalui Browser di HP (Tanpa PC)
Cocok untuk perubahan dokumentasi, terjemahan teks (`strings.xml`), warna (`colors.xml`), atau perbaikan kecil:
1. Lakukan **Fork** repositori ini ke akun GitHub Anda.
2. Buka file yang ingin diubah → ketuk ikon pensil (*Edit this file*).
3. Buat perubahan seperlunya → pilih **Create a new branch for this commit and start a pull request**.
4. Jelaskan perubahan secara ringkas, lalu kirim **Pull Request (PR)**.

### 2. Melalui PC / Android Studio / Termux
Cocok untuk penambahan fitur baru atau refactor besar:
1. Fork dan clone repositori hasil fork:
   ```bash
   git clone https://github.com/<username-anda>/<nama-repo>.git
   cd <nama-repo>
   ```
2. Buat branch baru dari `main`:
   ```bash
   git checkout -b feat/nama-fitur-singkat
   ```
3. Lakukan perubahan kode, lalu pastikan build berjalan tanpa error:
   ```bash
   gradle assembleDebug --no-daemon --stacktrace
   ```
4. Commit dan push ke branch Anda, lalu buka Pull Request ke branch `main`.

## Peta Struktur Proyek

| Path | Peran |
| :--- | :--- |
| `app/src/main/java/id/catatanku/app/model/Note.kt` | Model `Note`, `ChecklistItem`, kategori, warna, urutan sortir, dan parser JSON. |
| `app/src/main/java/id/catatanku/app/data/NoteDatabaseHelper.kt` | Database SQLite (`WAL` mode, query berparameter, catatan awal, backup/restore JSON). |
| `app/src/main/java/id/catatanku/app/data/NotePreferences.kt` | Preferensi pengguna (mode Grid/List, tema, urutan sortir). |
| `app/src/main/java/id/catatanku/app/ui/` | `MainActivity.kt`, `NoteEditorActivity.kt`, `NoteAdapter.kt`, `ChecklistAdapter.kt`. |
| `app/src/main/res/` | Layout Material Design 3 XML, palet Light/Dark (`values` & `values-night`), ikon vektor dan launcher PNG. |
| `.github/workflows/build-apk.yml` | Alur CI/CD GitHub Actions untuk membangun APK. |

## Standar Kode & Konvensi Commit

- **Gaya kode**: ikuti aturan di `.editorconfig` (UTF-8, line ending `LF`, indentasi 4 spasi untuk Kotlin/XML/Gradle dan 2 spasi untuk YAML/JSON).
- **Keamanan database**: wajib menggunakan *parameterized queries* di SQLite (jangan menggabungkan input pengguna langsung ke string SQL).
- **Prinsip offline & izin minimal**: jangan menambahkan izin `INTERNET` atau izin penyimpanan berisiko tanpa diskusi terlebih dahulu. Gunakan *Storage Access Framework* (SAF) untuk operasi file eksternal.
- **Tema & aksesibilitas**: setiap perubahan warna/layout wajib dicek pada **Mode Terang** maupun **Mode Gelap**, serta kompatibel mulai `minSdk 24` (Android 7.0) hingga `targetSdk 34`.
- **Format pesan commit** (disarankan mengacu pada *Conventional Commits*):
  - `feat:` fitur baru (contoh: `feat: tambah filter kategori favorit`)
  - `fix:` perbaikan bug (contoh: `fix: cegah duplikat checklist saat rotasi layar`)
  - `docs:` perubahan dokumentasi (contoh: `docs: perbarui FAQ backup JSON`)
  - `style:` kerapian format/UI tanpa mengubah logika
  - `refactor:` perapian struktur kode tanpa mengubah perilaku
  - `chore:` pemeliharaan build, dependensi, atau workflow

## Checklist Sebelum Mengirim Pull Request

- [ ] Perubahan fokus pada satu tujuan (hindari mencampur banyak perbaikan tidak terkait dalam satu PR).
- [ ] File yang sensitif (`.jks`, `.keystore`, `local.properties`, password) **tidak** ikut ter-commit.
- [ ] ID `ViewBinding` dan resource Light/Dark (`values/` & `values-night/`) sudah sinkron.
- [ ] Build GitHub Actions menghasilkan status **centang hijau (✓)** pada branch PR Anda.
