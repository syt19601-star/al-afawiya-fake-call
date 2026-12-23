package com.syt.afawiya

import android.media.AudioManager
import android.media.MediaPlayer
import android.media.RingtoneManager
import android.os.Build
import android.os.Bundle
import android.os.VibrationEffect
import android.os.Vibrator
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class FakeCallActivity : AppCompatActivity() {

    private var player: MediaPlayer? = null
    private var vibrator: Vibrator? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setBackgroundColor(0xFF0B1F3A.toInt())
            setPadding(48, 48, 48, 48)
        }

        val title = TextView(this).apply {
            text = "مكالمة واردة"
            textSize = 20f
            setTextColor(0xFFFFFFFF.toInt())
        }

        val caller = TextView(this).apply {
            text = "العفوية"
            textSize = 34f
            setTextColor(0xFFFFFFFF.toInt())
            setPadding(0, 32, 0, 80)
        }

        val answerBtn = Button(this).apply {
            text = "رد"
        }

        val declineBtn = Button(this).apply {
            text = "رفض"
        }

        answerBtn.setOnClickListener { finishCall() }
        declineBtn.setOnClickListener { finishCall() }

        layout.addView(title)
        layout.addView(caller)
        layout.addView(answerBtn)
        layout.addView(declineBtn)

        setContentView(layout)

        startRingtone()
        startVibration()
    }

    private fun startRingtone() {
        try {
            val uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE)
            player = MediaPlayer().apply {
                setDataSource(this@FakeCallActivity, uri)
                setAudioStreamType(AudioManager.STREAM_RING)
                isLooping = true
                prepare()
                start()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun startVibration() {
        vibrator = getSystemService(Vibrator::class.java)
        if (Build.VERSION.SDK_INT >= 26) {
            vibrator?.vibrate(VibrationEffect.createWaveform(longArrayOf(0, 1000, 1000), 0))
        } else {
            @Suppress("DEPRECATION")
            vibrator?.vibrate(longArrayOf(0, 1000, 1000), 0)
        }
    }

    private fun finishCall() {
        try { player?.stop(); player?.release() } catch (_: Exception) {}
        vibrator?.cancel()
        finish()
    }

    override fun onDestroy() {
        finishCall()
        super.onDestroy()
    }
}
