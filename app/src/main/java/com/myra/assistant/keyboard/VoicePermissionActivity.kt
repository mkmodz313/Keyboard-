package com.myra.assistant.keyboard

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast

/**
 * Invisible helper (added): a keyboard cannot show the microphone permission dialog itself,
 * so this transparent screen asks for it once and closes again.
 */
class VoicePermissionActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) {
            done(true)
            return
        }
        requestPermissions(arrayOf(Manifest.permission.RECORD_AUDIO), 77)
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        val ok = grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED
        if (!ok && !shouldShowRequestPermissionRationale(Manifest.permission.RECORD_AUDIO)) {
            // blocked for good: send the user to the app's permission page
            try {
                Toast.makeText(this, "Settings > Permissions > Microphone ko Allow karein", Toast.LENGTH_LONG).show()
                val i = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:$packageName"))
                i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                startActivity(i)
            } catch (e: Throwable) {
            }
        }
        done(ok)
    }

    private fun done(ok: Boolean) {
        try {
            KbVoice.permissionListener?.invoke(ok)
        } catch (e: Throwable) {
        }
        finish()
    }
}
