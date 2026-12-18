# VirtualPad X — Prototype 0.1

Proyek Android native (Kotlin) untuk menguji overlay tombol mengambang di Redfinger Android 15.

## Fitur prototipe
- Empat tombol panah mengambang.
- Tombol dapat digeser untuk mengubah posisi overlay.
- Saat tombol diketuk, Accessibility Service mengirim satu simulasi tap ke jalur target FNF.
- Posisi vertikal target dapat diubah dalam persen tinggi layar (default 82%).
- Tombol silang menutup overlay.

## Batasan penting
Prototipe ini **belum merupakan gamepad virtual native**. `AccessibilityService.dispatchGesture()` mengirim gesture sentuhan sintetis, bukan `KEYCODE` keyboard atau event perangkat gamepad. Karena itu, game yang mengabaikan input sentuhan/simulasi sentuhan mungkin tetap tidak merespons. Prototipe ini juga belum mendukung multi-touch serentak, profil game tersimpan, analog, atau ABXY.

Jangan menganggap FNF sudah pasti bisa dimainkan sampai diuji di Redfinger. Hasil uji akan menentukan apakah perlu jalur input lain.

## Cara build
1. Buka folder proyek ini di Android Studio versi yang mendukung Android Gradle Plugin 8.7.3.
2. Pastikan Android SDK Platform 35 terpasang.
3. Tunggu Gradle Sync, lalu pilih **Build > Build APK(s)**.
4. APK debug akan berada di `app/build/outputs/apk/debug/app-debug.apk`.

## Cara uji di Redfinger
1. Pasang APK hasil build.
2. Buka VirtualPad X, izinkan **Display over other apps**.
3. Buka pengaturan Accessibility Android dan aktifkan **VirtualPad X**.
4. Kembali ke aplikasi dan tekan **Mulai / tampilkan tombol**.
5. Buka FNF, mulai lagu, lalu ketuk tombol overlay. Jika target terlalu tinggi/rendah, ubah nilai posisi vertikal di aplikasi.
6. Catat apakah nada bereaksi. Jika tidak, berarti jalur gesture ini tidak cukup dan kita harus mengembangkan input engine berbeda.

## Build environment
ZIP ini berisi source project. APK belum disertakan karena lingkungan pembuatan ini tidak memiliki Gradle maupun Android SDK yang dapat digunakan untuk mengompilasi dan menguji APK.
