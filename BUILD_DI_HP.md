# Build VirtualPad X hanya dengan HP (GitHub Actions)

Cara ini memakai server build GitHub, jadi HP hanya dipakai untuk mengunggah source dan mengambil APK.

1. Buat akun atau masuk ke https://github.com melalui browser.
2. Buat repository baru, misalnya `VirtualPadX`, pilih **Public** atau **Private**, lalu Create repository.
3. Ekstrak ZIP proyek di HP menggunakan pengelola file. Pastikan isi folder yang diunggah adalah `settings.gradle.kts`, `build.gradle.kts`, `gradle.properties`, folder `app`, dan folder `.github` (jangan mengunggah folder pembungkus `VirtualPadX_Prototype` sebagai satu tingkat tambahan).
4. Di halaman repository GitHub, pilih **Add file > Upload files**. Unggah seluruh isi proyek beserta folder `.github/workflows` dan file `android-build.yml`, lalu tekan **Commit changes**.
5. Buka tab **Actions** pada repository. Pilih workflow **Build VirtualPad X APK**. Jika belum berjalan otomatis, tekan **Run workflow**.
6. Tunggu sampai workflow selesai dengan tanda hijau. Buka hasil run, cari bagian **Artifacts**, lalu unduh `VirtualPadX-debug-apk`.
7. Ekstrak ZIP artifact tersebut. Di dalamnya ada `app-debug.apk`. Ketuk file itu untuk memasang di HP/Redfinger. Jika Android meminta izin instalasi dari sumber tersebut, izinkan untuk aplikasi yang dipakai mengunduh/membuka APK.

Catatan:
- Ini menghasilkan APK debug untuk pengujian, bukan rilis Play Store.
- GitHub Actions menjalankan build di server; tidak perlu memasang Android Studio di HP.
- Build yang sukses hanya membuktikan APK berhasil dikompilasi, bukan membuktikan input overlay pasti berfungsi di FNF/Redfinger.
