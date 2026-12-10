package com.keynova.keyboard

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.provider.Settings
import android.view.inputmethod.InputMethodManager
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {
    private lateinit var status: TextView
    private val audioRequest = 41

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(28, 48, 28, 28)
            setBackgroundColor(0xFFF2F4FA.toInt())
        }
        root.addView(TextView(this).apply {
            text = "KeyNova Keyboard"; textSize = 28f; setTextColor(0xFF22283A.toInt())
        })
        root.addView(TextView(this).apply {
            text = "Soft 3D • Hindi + English • Emoji • Fonts • Clipboard • Voice"
            textSize = 15f; setPadding(0, 12, 0, 20); setTextColor(0xFF60677A.toInt())
        })
        status = TextView(this).apply { textSize = 14f; setTextColor(0xFF344054.toInt()); setPadding(0, 0, 0, 18) }
        root.addView(status)
        root.addView(Button(this).apply {
            text = "1. Enable KeyNova Keyboard"
            setOnClickListener { startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS)) }
        })
        root.addView(Button(this).apply {
            text = "2. Select KeyNova Keyboard"
            setOnClickListener { (getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager).showInputMethodPicker() }
        })
        root.addView(Button(this).apply {
            text = "3. Allow microphone for voice typing"
            setOnClickListener { requestMicrophone() }
        })
        root.addView(TextView(this).apply {
            text = "Setup: Enable KeyNova in Android Keyboard settings, select it in the keyboard picker, then allow microphone only if you want voice typing. Android requires these steps; the app cannot enable an input method silently.\n\nPrivacy: text typed with a keyboard can include sensitive information. KeyNova does not send typed text to a server. Voice recognition may be handled by the speech service selected on your phone."
            textSize = 13f; setPadding(0, 20, 0, 0); setTextColor(0xFF60677A.toInt())
        })
        setContentView(root)
        refreshStatus()
    }

    override fun onResume() { super.onResume(); if (::status.isInitialized) refreshStatus() }

    private fun refreshStatus() {
        val enabled = Settings.Secure.getString(contentResolver, Settings.Secure.ENABLED_INPUT_METHODS).orEmpty()
        val selected = Settings.Secure.getString(contentResolver, Settings.Secure.DEFAULT_INPUT_METHOD).orEmpty()
        val component = "$packageName/.KeyNovaImeService"
        status.text = "Keyboard enabled: ${if (enabled.contains(packageName)) "Yes" else "No"}\nCurrently selected: ${if (selected.contains(packageName)) "KeyNova" else "Another keyboard"}\nMicrophone: ${if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) "Allowed" else "Not allowed"}"
    }

    private fun requestMicrophone() {
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) {
            Toast.makeText(this, "Microphone permission is already allowed.", Toast.LENGTH_SHORT).show()
        } else requestPermissions(arrayOf(Manifest.permission.RECORD_AUDIO), audioRequest)
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == audioRequest) {
            Toast.makeText(this, if (grantResults.firstOrNull() == PackageManager.PERMISSION_GRANTED) "Microphone allowed." else "Microphone permission denied.", Toast.LENGTH_SHORT).show()
            refreshStatus()
        }
    }
}