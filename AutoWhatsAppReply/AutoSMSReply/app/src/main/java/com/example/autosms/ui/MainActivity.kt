package com.example.autosms.ui

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.example.autosms.R

class MainActivity : AppCompatActivity() {

    private val PERMISSIONS_REQUEST = 100

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val prefs = getSharedPreferences("autosms_prefs", Context.MODE_PRIVATE)

        val etMessage = findViewById<EditText>(R.id.etMessage)
        val toggleSwitch = findViewById<Switch>(R.id.toggleSwitch)
        val btnSave = findViewById<Button>(R.id.btnSave)
        val tvStatus = findViewById<TextView>(R.id.tvStatus)

        etMessage.setText(prefs.getString("message", ""))
        toggleSwitch.isChecked = prefs.getBoolean("enabled", false)
        updateStatus(tvStatus, toggleSwitch.isChecked)

        btnSave.setOnClickListener {
            val message = etMessage.text.toString().trim()
            if (message.isEmpty()) {
                Toast.makeText(this, "אנא הכנס הודעה", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            prefs.edit()
                .putString("message", message)
                .putBoolean("enabled", toggleSwitch.isChecked)
                .apply()
            updateStatus(tvStatus, toggleSwitch.isChecked)
            Toast.makeText(this, "ההגדרות נשמרו ✓", Toast.LENGTH_SHORT).show()
        }

        toggleSwitch.setOnCheckedChangeListener { _, isChecked ->
            updateStatus(tvStatus, isChecked)
        }

        requestPermissions()
    }

    private fun updateStatus(tv: TextView, enabled: Boolean) {
        tv.text = if (enabled) "✅ פעיל — WhatsApp ייפתח אוטומטית" else "⛔ כבוי"
        tv.setTextColor(
            if (enabled) ContextCompat.getColor(this, android.R.color.holo_green_dark)
            else ContextCompat.getColor(this, android.R.color.holo_red_dark)
        )
    }

    private fun requestPermissions() {
        val needed = mutableListOf<String>()

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_PHONE_STATE)
            != PackageManager.PERMISSION_GRANTED)
            needed.add(Manifest.permission.READ_PHONE_STATE)

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_CALL_LOG)
            != PackageManager.PERMISSION_GRANTED)
            needed.add(Manifest.permission.READ_CALL_LOG)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED)
                needed.add(Manifest.permission.POST_NOTIFICATIONS)
        }

        if (needed.isNotEmpty())
            ActivityCompat.requestPermissions(this, needed.toTypedArray(), PERMISSIONS_REQUEST)
    }
}
