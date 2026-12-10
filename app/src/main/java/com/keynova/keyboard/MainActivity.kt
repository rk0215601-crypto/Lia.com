package com.keynova.keyboard

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.view.inputmethod.InputMethodManager
import android.content.Context
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(28, 48, 28, 28)
            setBackgroundColor(0xFFF2F4FA.toInt())
        }
        root.addView(TextView(this).apply {
            text = "KeyNova Keyboard"
            textSize = 28f
            setTextColor(0xFF22283A.toInt())
        })
        root.addView(TextView(this).apply {
            text = "Soft 3D keyboard • Emoji • Fonts • Clipboard • Voice typing"
            textSize = 15f
            setPadding(0, 12, 0, 24)
            setTextColor(0xFF60677A.toInt())
        })
        root.addView(Button(this).apply {
            text = "1. Enable KeyNova"
            setOnClickListener { startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS)) }
        })
        root.addView(Button(this).apply {
            text = "2. Choose KeyNova Keyboard"
            setOnClickListener {
                (getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager).showInputMethodPicker()
            }
        })
        root.addView(TextView(this).apply {
            text = "After enabling it, open any text box and select KeyNova from the keyboard picker."
            textSize = 14f
            setPadding(0, 20, 0, 0)
            setTextColor(0xFF60677A.toInt())
        })
        setContentView(root)
    }
}
