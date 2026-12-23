package com.syt.afawiya

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat

class MainActivity : AppCompatActivity() {

    private var listening = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 96, 48, 48)
        }

        val title = TextView(this).apply {
            text = "تطبيق العفوية"
            textSize = 26f
        }

        val status = TextView(this).apply {
            text = "الحالة: متوقف"
            textSize = 18f
            setPadding(0, 32, 0, 32)
        }

        val toggleBtn = Button(this).apply {
            text = "تشغيل الاستماع"
        }

        val testBtn = Button(this).apply {
            text = "تجربة واجهة الاتصال"
        }

        toggleBtn.setOnClickListener {
            if (!listening) {
                checkPermissions()
                startService(Intent(this, VoiceService::class.java))
                listening = true
                toggleBtn.text = "إيقاف الاستماع"
                status.text = "الحالة: يستمع لكلمة (العفوية)"
            } else {
                stopService(Intent(this, VoiceService::class.java))
                listening = false
                toggleBtn.text = "تشغيل الاستماع"
                status.text = "الحالة: متوقف"
            }
        }

        testBtn.setOnClickListener {
            startActivity(Intent(this, FakeCallActivity::class.java))
        }

        layout.addView(title)
        layout.addView(status)
        layout.addView(toggleBtn)
        layout.addView(testBtn)

        setContentView(layout)

        requestOverlayPermission()
    }

    private fun checkPermissions() {
        val perms = mutableListOf<String>()
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO)
            != PackageManager.PERMISSION_GRANTED) perms.add(Manifest.permission.RECORD_AUDIO)
        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
            != PackageManager.PERMISSION_GRANTED) perms.add(Manifest.permission.POST_NOTIFICATIONS)
        if (perms.isNotEmpty()) {
            ActivityCompat.requestPermissions(this, perms.toTypedArray(), 100)
        }
    }

    private fun requestOverlayPermission() {
        if (!Settings.canDrawOverlays(this)) {
            val intent = Intent(
                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:$packageName")
            )
            startActivity(intent)
        }
    }
}
