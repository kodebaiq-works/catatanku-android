# Third-Party Notices & Lisensi Ekosistem

Kode sumber asli aplikasi **Catatanku** (`id.catatanku.app`) dilisensikan di bawah **MIT License** (lihat file `LICENSE`).

Dalam proses kompilasi menjadi APK native Android, proyek ini bergantung pada pustaka dan perkakas standar ekosistem Android/Kotlin. Daftar kategori berikut merupakan referensi umum — **selalu periksa versi dan deklarasi lisensi pasti di file `build.gradle.kts`, `app/build.gradle.kts`, serta masing-masing repositori resmi** apabila proyek Anda dikembangkan lebih lanjut atau didistribusikan secara komersial.

| Komponen / Ekosistem | Peran dalam Build | Lisensi Umum |
| :--- | :--- | :--- |
| **Kotlin Standard Library** | Bahasa pemrograman utama aplikasi | Apache License 2.0 |
| **AndroidX / Jetpack Libraries** | Kompatibilitas UI, RecyclerView, dan komponen inti Android | Apache License 2.0 |
| **Material Components for Android** | Komponen desain Material Design 3 dan tema Light/Dark | Apache License 2.0 |
| **Gradle Build Tool** | Sistem otomasi kompilasi APK | Apache License 2.0 |
| **Eclipse Temurin (OpenJDK 17)** | JDK yang digunakan pada server build GitHub Actions | GPL v2 with Classpath Exception |
| **GitHub Actions (`actions/*`, `gradle/actions/*`)** | Otomasi CI/CD build APK di workflow | Sesuai lisensi repositori masing-masing (umumnya MIT / Apache 2.0) |

> **Catatan untuk distribusi ulang (Play Store / F-Droid / rilis publik):** Jika Anda menambahkan library pihak ketiga baru di `app/build.gradle.kts`, perbarui tabel ini dan pastikan syarat lisensi masing-masing library terpenuhi.
