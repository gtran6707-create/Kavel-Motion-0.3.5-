package com.kavelmotion.editor.ui

import android.content.Context
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.switchmaterial.SwitchMaterial
import com.kavelmotion.editor.R

class SettingsActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)

        val prefs = getSharedPreferences("kavel_motion_prefs", Context.MODE_PRIVATE)
        val swProMode = findViewById<SwitchMaterial>(R.id.swProMode)
        val swAutoSave = findViewById<SwitchMaterial>(R.id.swAutoSave)
        val swBeatSnap = findViewById<SwitchMaterial>(R.id.swBeatSnap)
        val swFlashGuard = findViewById<SwitchMaterial>(R.id.swFlashGuard)
        val btnSave = findViewById<Button>(R.id.btnSaveSettings)

        swProMode.isChecked = prefs.getBoolean("pro_mode", true)
        swAutoSave.isChecked = prefs.getBoolean("auto_save", true)
        swBeatSnap.isChecked = prefs.getBoolean("beat_snap", true)
        swFlashGuard.isChecked = prefs.getBoolean("flash_guard", false)

        btnSave.setOnClickListener {
            prefs.edit()
                .putBoolean("pro_mode", swProMode.isChecked)
                .putBoolean("auto_save", swAutoSave.isChecked)
                .putBoolean("beat_snap", swBeatSnap.isChecked)
                .putBoolean("flash_guard", swFlashGuard.isChecked)
                .apply()
            Toast.makeText(this, "Đã lưu cài đặt Kavel Motion 0.3.5", Toast.LENGTH_SHORT).show()
            finish()
        }
    }
}
