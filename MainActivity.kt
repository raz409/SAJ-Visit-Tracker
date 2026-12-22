package com.saj.visittracker

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.widget.*
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import org.json.JSONArray
import org.json.JSONObject

class MainActivity : Activity() {
    private val requestCode = 41
    private lateinit var status: TextView
    private lateinit var autoButton: Button
    private val prefs by lazy { getSharedPreferences("settings", MODE_PRIVATE) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(36, 48, 36, 36)
        }
        layout.addView(TextView(this).apply {
            text = "SAJ Visit Tracker"
            textSize = 26f
        })
        layout.addView(TextView(this).apply {
            text = "Choose how you want to record your visits."
            textSize = 15f
            setPadding(0, 8, 0, 20)
        })
        status = TextView(this).apply {
            textSize = 16f
            setPadding(0, 12, 0, 20)
        }
        layout.addView(status)

        autoButton = Button(this)
        autoButton.setOnClickListener { toggleAutomaticMode() }
        layout.addView(autoButton)

        layout.addView(TextView(this).apply {
            text = "MANUAL TRACKING"
            textSize = 13f
            setPadding(0, 24, 0, 4)
        })
        layout.addView(Button(this).apply {
            text = "Start Manual Tracking"
            setOnClickListener { startTracking("Manual tracking started.") }
        })
        layout.addView(Button(this).apply {
            text = "Stop Tracking"
            setOnClickListener {
                stopService(Intent(this@MainActivity, TrackingService::class.java))
                status.text = "Tracking stopped."
            }
        })
        layout.addView(Button(this).apply {
            text = "Export JSON"
            setOnClickListener { exportJson() }
        })
        layout.addView(TextView(this).apply {
            text = "Automatic mode keeps GPS tracking on every day until you turn it off. Android may require background location permission and unrestricted battery use. Tracking is shown by a persistent notification."
            textSize = 13f
            setPadding(0, 20, 0, 0)
        })
        setContentView(layout)
        refreshMode()
        requestPermissionsIfNeeded()
    }

    private fun refreshMode() {
        val enabled = prefs.getBoolean("automatic_tracking", false)
        autoButton.text = if (enabled) "Turn OFF Automatic Tracking" else "Turn ON Automatic Tracking"
        status.text = if (enabled) "Automatic mode is ON. GPS tracking runs continuously each day." else "Automatic mode is OFF. Use manual Start/Stop when needed."
    }

    private fun toggleAutomaticMode() {
        val enable = !prefs.getBoolean("automatic_tracking", false)
        prefs.edit().putBoolean("automatic_tracking", enable).apply()
        if (enable) {
            startTracking("Automatic tracking enabled.")
        } else {
            stopService(Intent(this, TrackingService::class.java))
            status.text = "Automatic tracking disabled."
        }
        refreshMode()
    }

    private fun startTracking(message: String) {
        val granted = ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
            ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        if (!granted) {
            requestPermissionsIfNeeded()
            status.text = "Grant location permission, then press Start again."
            return
        }
        try {
            ContextCompat.startForegroundService(this, Intent(this, TrackingService::class.java))
            status.text = message
        } catch (e: Exception) {
            status.text = "Could not start tracking: ${e.message}"
        }
    }

    private fun requestPermissionsIfNeeded() {
        val permissions = mutableListOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
        if (Build.VERSION.SDK_INT >= 33) permissions.add(Manifest.permission.POST_NOTIFICATIONS)
        ActivityCompat.requestPermissions(this, permissions.toTypedArray(), requestCode)
    }

    private fun exportJson() {
        val points = VisitDb(this).all()
        val arr = JSONArray()
        points.forEach { p ->
            arr.put(JSONObject().put("timestamp", p.time).put("latitude", p.lat).put("longitude", p.lon).put("accuracy", p.accuracy))
        }
        pendingJson = arr.toString(2)
        val intent = Intent(Intent.ACTION_CREATE_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "application/json"
            putExtra(Intent.EXTRA_TITLE, "saj_visit_history.json")
        }
        startActivityForResult(intent, 52)
    }

    private var pendingJson: String = ""

    @Deprecated("Use Activity Result APIs in production")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 52 && resultCode == RESULT_OK) {
            data?.data?.let { uri: Uri ->
                contentResolver.openOutputStream(uri)?.use { it.write(pendingJson.toByteArray()) }
                status.text = "JSON export completed."
            }
        }
    }
}
