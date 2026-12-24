package com.beniezsche.minicounter

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.beniezsche.minicounter.service.MiniCounterService


class MainActivity : AppCompatActivity() {

    private lateinit var buttonToggleService: Button

    companion object {
        private const val REQUEST_OVERLAY_PERMISSION = 12345
        private const val REQUEST_POST_NOTIFICATIONS = 12346
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (!Settings.canDrawOverlays(this)) {
                val intent = Intent(
                    Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:$packageName")
                )
                startActivityForResult(intent, REQUEST_OVERLAY_PERMISSION)
            }
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                ActivityCompat.requestPermissions(
                    this,
                    arrayOf(Manifest.permission.POST_NOTIFICATIONS),
                    REQUEST_POST_NOTIFICATIONS
                )
            }
        }

        buttonToggleService = findViewById(R.id.buttonToggleService)
        updateButtonText()
        setButtonState()
    }

    override fun onResume() {
        super.onResume()
        updateButtonText()
    }

    private fun updateButtonText() {
        buttonToggleService.text = if (MiniCounterService.isServiceRunning) {
            "Stop Mini Counter"
        } else {
            "Start Mini Counter"
        }
    }

    private fun setButtonState() {
        buttonToggleService.setOnClickListener {
            if (MiniCounterService.isServiceRunning) {
                toggleService(false)
                buttonToggleService.text = "Start Mini Counter"
            } else {
                toggleService(true)
                buttonToggleService.text = "Stop Mini Counter"
            }
        }
    }

    private fun toggleService(startService: Boolean) {
        val mcs = Intent(this, MiniCounterService::class.java)
        if (startService) {
            ContextCompat.startForegroundService(this, mcs)
        } else {
            stopService(mcs)
        }
    }

}
