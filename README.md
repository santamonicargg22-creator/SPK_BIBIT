# SPK_BIBIT — Sistem Pendukung Keputusan Pemilihan Bibit

## Nama dan Ringkasan

SPK_BIBIT adalah aplikasi berbasis Java untuk membantu proses evaluasi dan pemilihan bibit unggul secara objektif dan terukur. Aplikasi ini mempermudah pengguna dalam mengelola data alternatif bibit, menentukan bobot kriteria penilaian, melakukan perhitungan peringkat rekomendasi, serta menampilkan hasil keputusan terbaik secara sistematis.

## Masalah yang Diselesaikan

Sebelum menggunakan aplikasi ini, proses pemilihan bibit sering dilakukan secara subjektif dan manual sehingga rawan terjadi ketidakkonsistenan penilaian antar kriteria maupun kesalahan perhitungan peringkat. SPK_BIBIT memusatkan pengelolaan data bibit, pembobotan kriteria, dan kalkulasi nilai preferensi agar proses pengambilan keputusan menjadi lebih cepat, akurat, dan terdokumentasi.

## Teknologi yang Dipakai

- Java (JDK 17 LTS)
- Apache NetBeans (IDE pengembangan dan build proyek)
- MySQL / JDBC (penyimpanan dan akses data, jika digunakan)
- Git dan GitHub (version control dan rilis)

## Cara Memasang

1. Clone repositori `SPK_BIBIT` ke komputer lokal lalu buka proyek di Apache NetBeans (atau IDE Java yang mendukung JDK 17).
2. Pastikan konfigurasi JDK 17 pada proyek sudah sesuai, serta aktifkan server basis data dan pustaka pendukung jika proyek terhubung ke database.
3. Lakukan proses **Clean and Build** pada NetBeans untuk menghasilkan berkas `dist/SPK_BIBIT.jar`.

## Cara Menjalankan

- **Melalui IDE (NetBeans):** Buka proyek `SPK_BIBIT`, lalu jalankan proyek melalui menu **Run Project** (`F6`).
- **Melalui berkas JAR:** Unduh berkas `SPK_BIBIT.jar` dari halaman **Releases** (atau gunakan hasil build di folder `dist/`), lalu jalankan melalui terminal dengan perintah `java -jar dist/SPK_BIBIT.jar` (sesuaikan path JDK jika `java` belum terdaftar di `PATH`).
