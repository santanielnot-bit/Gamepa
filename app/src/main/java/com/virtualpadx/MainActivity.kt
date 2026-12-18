package com.virtualpadx

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {
    private val prefs by lazy { getSharedPreferences("pad", MODE_PRIVATE) }
    private lateinit var status: TextView
    private lateinit var yField: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(24, 24, 24, 24) }
        root.addView(TextView(this).apply { text = "VirtualPad X · Prototype 0.1"; textSize = 23f })
        root.addView(TextView(this).apply { text = "Prototipe awal: empat tombol mengirim simulasi tap ke empat jalur FNF. Overlay dan Accessibility harus diaktifkan."; textSize = 15f })
        status = TextView(this).apply { textSize = 14f; setPadding(0, 16, 0, 16) }
        root.addView(status)
        root.addView(Button(this).apply { text = "1. Izinkan tampil di atas aplikasi"; setOnClickListener { if (!Settings.canDrawOverlays(this@MainActivity)) startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName"))) } })
        root.addView(Button(this).apply { text = "2. Aktifkan VirtualPad X Accessibility"; setOnClickListener { startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) } })
        root.addView(TextView(this).apply { text = "Posisi vertikal target nada FNF (persen tinggi layar, default 82%)"; setPadding(0, 18, 0, 4) })
        yField = EditText(this).apply { inputType = android.text.InputType.TYPE_CLASS_NUMBER; setText((prefs.getInt("tap_y", 82)).toString()); hint = "82" }
        root.addView(yField)
        root.addView(Button(this).apply { text = "Simpan posisi target"; setOnClickListener {
            val v = yField.text.toString().toIntOrNull()?.coerceIn(5, 95) ?: 82
            prefs.edit().putInt("tap_y", v).apply(); Toast.makeText(this@MainActivity, "Posisi disimpan: $v%", Toast.LENGTH_SHORT).show()
        } })
        root.addView(Button(this).apply { text = "Mulai / tampilkan tombol"; setOnClickListener {
            if (!Settings.canDrawOverlays(this@MainActivity)) { Toast.makeText(this@MainActivity, "Aktifkan izin overlay dahulu", Toast.LENGTH_LONG).show(); return@setOnClickListener }
            startService(Intent(this@MainActivity, OverlayService::class.java)); finish()
        } })
        root.addView(Button(this).apply { text = "Hentikan tombol"; setOnClickListener { stopService(Intent(this@MainActivity, OverlayService::class.java)) } })
        root.addView(TextView(this).apply { text = "Catatan: Accessibility dispatchGesture mengirim sentuhan sintetis, bukan tombol gamepad/keyboard native. Game yang menolak sentuhan sintetis mungkin tetap tidak merespons. Prototipe ini belum mendukung multi-touch bersamaan."; setPadding(0, 18, 0, 0) })
        setContentView(root)
    }

    override fun onResume() {
        super.onResume()
        if (::status.isInitialized) status.text = "Overlay: ${Settings.canDrawOverlays(this)} · Accessibility: ${PadAccessibilityService.instance != null}"
    }
}
