package com.keynova.keyboard

import android.inputmethodservice.InputMethodService
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.speech.RecognizerIntent
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.view.inputmethod.InputConnection
import android.widget.Button
import android.widget.LinearLayout
import android.widget.PopupMenu
import android.widget.TextView
import android.widget.Toast
import java.util.Locale

class KeyNovaImeService : InputMethodService() {
    private var bold = false
    private var upper = false
    private var symbols = false
    private lateinit var board: LinearLayout

    override fun onCreateInputView(): View {
        board = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(8, 10, 8, 12)
            background = GradientDrawable().apply {
                setColor(0xFFF0F2F8.toInt())
                cornerRadius = dp(20).toFloat()
            }
        }
        renderKeyboard()
        return board
    }

    private fun renderKeyboard() {
        board.removeAllViews()
        val toolbar = LinearLayout(this).apply {
            gravity = Gravity.CENTER
            orientation = LinearLayout.HORIZONTAL
        }
        toolbar.addView(tool("😊", "Emoji") { insertText("😊") })
        toolbar.addView(tool("Aᴀ", "Font") {
            bold = !bold
            Toast.makeText(this, if (bold) "Bold key labels" else "Normal key labels", Toast.LENGTH_SHORT).show()
            renderKeyboard()
        })
        toolbar.addView(tool("🎙", "Voice") { launchVoiceInput() })
        toolbar.addView(tool("▤", "Clipboard") { showClipboard() })
        toolbar.addView(tool("⋮", "More") { showMore(it) })
        board.addView(toolbar)

        val rows = if (!symbols) listOf("qwertyuiop", "asdfghjkl", "⇧zxcvbnm⌫") else
            listOf("1234567890", "@#$%&-+()", "*\"':;!?⌫")
        rows.forEachIndexed { index, row ->
            val line = LinearLayout(this).apply {
                gravity = Gravity.CENTER
                orientation = LinearLayout.HORIZONTAL
            }
            row.forEach { raw ->
                val label = when {
                    raw == '⌫' -> "⌫"
                    raw == '⇧' -> "⇧"
                    upper && raw.isLetter() -> raw.uppercaseChar().toString()
                    else -> raw.toString()
                }
                line.addView(key(label) {
                    when (raw) {
                        '⌫' -> currentInputConnection?.deleteSurroundingText(1, 0)
                        '⇧' -> { upper = !upper; renderKeyboard() }
                        else -> insertText(label)
                    }
                }, LinearLayout.LayoutParams(0, dp(48), 1f).apply {
                    setMargins(dp(2), dp(4), dp(2), dp(4))
                })
            }
            board.addView(line)
        }

        val bottom = LinearLayout(this).apply { gravity = Gravity.CENTER }
        bottom.addView(key("?123") { symbols = !symbols; renderKeyboard() }, weight(1f))
        bottom.addView(key(",") { insertText(",") }, weight(.7f))
        bottom.addView(key("English") { insertText(" ") }, weight(4f))
        bottom.addView(key(".") { insertText(".") }, weight(.7f))
        bottom.addView(key("↵") { currentInputConnection?.sendKeyEvent(android.view.KeyEvent(android.view.KeyEvent.ACTION_DOWN, android.view.KeyEvent.KEYCODE_ENTER)) }, weight(1f))
        board.addView(bottom)
    }

    private fun tool(icon: String, label: String, action: (View) -> Unit) =
        TextView(this).apply {
            text = "$icon\n$label"
            textSize = 11f
            gravity = Gravity.CENTER
            setTextColor(0xFF424B61.toInt())
            setPadding(dp(7), dp(4), dp(7), dp(8))
            setOnClickListener { action(it) }
        }

    private fun key(label: String, action: () -> Unit) = Button(this).apply {
        text = label
        textSize = if (label.length > 2) 12f else 18f
        isAllCaps = false
        setTextColor(0xFF283149.toInt())
        typeface = if (bold) Typeface.DEFAULT_BOLD else Typeface.DEFAULT
        background = GradientDrawable().apply {
            setColor(0xFFFAFBFF.toInt())
            cornerRadius = dp(10).toFloat()
            setStroke(dp(1), 0xFFE2E6F0.toInt())
        }
        setPadding(0, 0, 0, 0)
        setOnClickListener { action() }
    }

    private fun showClipboard() {
        val clip = (getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager).primaryClip
        val panel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(12), dp(16), dp(12))
            background = GradientDrawable().apply {
                setColor(0xFFFFFFFF.toInt()); cornerRadius = dp(16).toFloat()
            }
        }
        panel.addView(TextView(this).apply {
            text = "Clipboard"
            textSize = 18f
            setTextColor(0xFF252D40.toInt())
        })
        if (clip == null || clip.itemCount == 0) {
            panel.addView(TextView(this).apply {
                text = "Your copied text will appear here."
                setPadding(0, dp(12), 0, dp(12))
                setTextColor(0xFF667085.toInt())
            })
        } else {
            for (i in 0 until minOf(clip.itemCount, 5)) {
                val item = clip.getItemAt(i).coerceToText(this)?.toString().orEmpty()
                panel.addView(Button(this).apply {
                    text = item.take(90)
                    isAllCaps = false
                    setOnClickListener { insertText(item) }
                })
            }
        }
        val dialog = android.app.Dialog(this)
        dialog.setContentView(panel)
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
        dialog.window?.setLayout((resources.displayMetrics.widthPixels * .94).toInt(), -2)
        dialog.show()
        dialog.window?.setLayout((resources.displayMetrics.widthPixels * .94).toInt(), -2)
    }

    private fun showMore(anchor: View) {
        PopupMenu(this, anchor).apply {
            menu.add("Settings").setOnMenuItemClickListener {
                Toast.makeText(this@KeyNovaImeService, "Open KeyNova app for setup", Toast.LENGTH_SHORT).show(); true
            }
            menu.add("Switch language").setOnMenuItemClickListener {
                Toast.makeText(this@KeyNovaImeService, "Hindi / English layouts coming next", Toast.LENGTH_SHORT).show(); true
            }
            menu.add("Symbols").setOnMenuItemClickListener {
                symbols = !symbols; renderKeyboard(); true
            }
            show()
        }
    }

    private fun launchVoiceInput() {
        try {
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault())
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            startActivity(intent)
        } catch (_: Exception) {
            Toast.makeText(this, "Voice typing app is not available on this device.", Toast.LENGTH_SHORT).show()
        }
    }

    private fun insertText(value: String) { currentInputConnection?.commitText(value, 1) }
    private fun weight(w: Float) = LinearLayout.LayoutParams(0, dp(48), w).apply {
        setMargins(dp(2), dp(4), dp(2), dp(4))
    }
    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()
}
