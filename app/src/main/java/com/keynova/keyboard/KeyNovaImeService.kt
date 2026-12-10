package com.keynova.keyboard

import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.inputmethodservice.InputMethodService
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.view.Gravity
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.Button
import android.widget.LinearLayout
import android.widget.PopupMenu
import android.widget.TextView
import android.widget.Toast
import java.util.Locale

class KeyNovaImeService : InputMethodService() {
    private var upper = false
    private var symbols = false
    private var hindi = false
    private var fontStyle = 0
    private var speechRecognizer: SpeechRecognizer? = null
    private lateinit var board: LinearLayout

    override fun onCreateInputView(): View {
        board = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(8), dp(8), dp(8), dp(10))
            background = rounded(0xFFF0F2F8.toInt(), 20)
        }
        renderKeyboard()
        return board
    }

    override fun onStartInput(attribute: EditorInfo?, restarting: Boolean) {
        super.onStartInput(attribute, restarting)
        symbols = false
    }

    override fun onDestroy() {
        speechRecognizer?.destroy()
        speechRecognizer = null
        super.onDestroy()
    }

    private fun renderKeyboard() {
        board.removeAllViews()
        val toolbar = LinearLayout(this).apply { gravity = Gravity.CENTER; orientation = LinearLayout.HORIZONTAL }
        toolbar.addView(tool("😊", "Emoji") { showEmojiPanel() })
        toolbar.addView(tool("Aa", "Font") { showFontMenu(it) })
        toolbar.addView(tool("🎙", "Voice") { startVoiceTyping() })
        toolbar.addView(tool("▤", "Clipboard") { showClipboard() })
        toolbar.addView(tool("⋮", "More") { showMore(it) })
        board.addView(toolbar)

        val rows = when {
            symbols -> listOf("1234567890", "@#$%&-+()", "*\"':;!?⌫")
            hindi -> listOf("ौैाीूाबदग", "े्िुपयरत", "⇧कसहनम⌫")
            else -> listOf("qwertyuiop", "asdfghjkl", "⇧zxcvbnm⌫")
        }
        rows.forEach { row ->
            val line = LinearLayout(this).apply { gravity = Gravity.CENTER; orientation = LinearLayout.HORIZONTAL }
            row.forEach { raw ->
                val label = when {
                    raw == '⌫' || raw == '⇧' -> raw.toString()
                    upper && raw.isLetter() && !hindi -> raw.uppercaseChar().toString()
                    else -> raw.toString()
                }
                line.addView(key(label) {
                    when (raw) {
                        '⌫' -> currentInputConnection?.deleteSurroundingText(1, 0)
                        '⇧' -> { upper = !upper; renderKeyboard() }
                        else -> insertText(label)
                    }
                }, weight(1f, 47))
            }
            board.addView(line)
        }

        val bottom = LinearLayout(this).apply { gravity = Gravity.CENTER }
        bottom.addView(key(if (symbols) "ABC" else "?123") { symbols = !symbols; renderKeyboard() }, weight(1f, 48))
        bottom.addView(key(",") { insertText(",") }, weight(.7f, 48))
        bottom.addView(key(if (hindi) "हिन्दी" else "English") { insertText(" ") }, weight(3.7f, 48))
        bottom.addView(key(".") { insertText(".") }, weight(.7f, 48))
        bottom.addView(key("↵") { currentInputConnection?.performEditorAction(currentInputEditorInfo?.imeOptions?.and(EditorInfo.IME_MASK_ACTION) ?: EditorInfo.IME_ACTION_NONE) ?: insertText("\n") }, weight(1f, 48))
        board.addView(bottom)
    }

    private fun tool(icon: String, label: String, action: (View) -> Unit) = TextView(this).apply {
        text = "$icon\n$label"; textSize = 11f; gravity = Gravity.CENTER
        setTextColor(0xFF424B61.toInt()); setPadding(dp(7), dp(4), dp(7), dp(8))
        setOnClickListener { action(it) }
    }

    private fun key(label: String, action: () -> Unit) = Button(this).apply {
        text = label; textSize = if (label.length > 2) 11f else 18f; isAllCaps = false
        setTextColor(0xFF283149.toInt())
        typeface = when (fontStyle) { 1 -> Typeface.DEFAULT_BOLD; 2 -> Typeface.create(Typeface.DEFAULT, Typeface.ITALIC); 3 -> Typeface.create("sans-serif-medium", Typeface.NORMAL); 4 -> Typeface.create("sans-serif-black", Typeface.NORMAL); else -> Typeface.DEFAULT }
        background = rounded(0xFFFAFBFF.toInt(), 10).apply { setStroke(dp(1), 0xFFE2E6F0.toInt()) }
        setPadding(0, 0, 0, 0); setOnClickListener { action() }
    }

    private fun showEmojiPanel() {
        val panel = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(12), dp(12), dp(12), dp(12)); background = rounded(0xFFFFFFFF.toInt(), 16) }
        panel.addView(TextView(this).apply { text = "Emoji"; textSize = 18f; setTextColor(0xFF252D40.toInt()) })
        listOf("😀 😃 😄 😁 😆 😅 😂 🙂 🙃 😉", "😍 🥰 😘 😎 🤔 🥳 😭 ❤️", "👍 👎 👏 🙏 🔥 ✨ 🎉 💯").forEach { row ->
            panel.addView(TextView(this).apply { text = row; textSize = 23f; setPadding(0, dp(8), 0, dp(8)); setOnClickListener { insertText(row.replace(" ", "")) } })
        }
        showPanel(panel)
    }

    private fun showClipboard() {
        val clip = (getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager).primaryClip
        val panel = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(14), dp(12), dp(14), dp(12)); background = rounded(0xFFFFFFFF.toInt(), 16) }
        panel.addView(TextView(this).apply { text = "Clipboard"; textSize = 18f; setTextColor(0xFF252D40.toInt()) })
        if (clip == null || clip.itemCount == 0) {
            panel.addView(TextView(this).apply { text = "Copied text will appear here. Android provides the current clipboard item."; setPadding(0, dp(12), 0, dp(12)); setTextColor(0xFF667085.toInt()) })
        } else {
            for (i in 0 until minOf(clip.itemCount, 5)) {
                val item = clip.getItemAt(i).coerceToText(this)?.toString().orEmpty()
                panel.addView(Button(this).apply { text = item.take(100); isAllCaps = false; setOnClickListener { insertText(item) } })
            }
        }
        showPanel(panel)
    }

    private fun showPanel(panel: View) {
        val dialog = android.app.Dialog(this)
        dialog.setContentView(panel)
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
        dialog.show()
        dialog.window?.setLayout((resources.displayMetrics.widthPixels * .94).toInt(), -2)
    }

    private fun showFontMenu(anchor: View) {
        PopupMenu(this, anchor).apply {
            listOf("Normal", "Bold", "Italic", "Medium", "Extra Bold").forEachIndexed { index, name ->
                menu.add(name).setOnMenuItemClickListener { fontStyle = index; renderKeyboard(); true }
            }
            show()
        }
    }

    private fun showMore(anchor: View) {
        PopupMenu(this, anchor).apply {
            menu.add(if (hindi) "Switch to English" else "Switch to Hindi").setOnMenuItemClickListener { hindi = !hindi; upper = false; renderKeyboard(); true }
            menu.add("Numbers & symbols").setOnMenuItemClickListener { symbols = !symbols; renderKeyboard(); true }
            menu.add("Keyboard settings").setOnMenuItemClickListener { Toast.makeText(this@KeyNovaImeService, "Open KeyNova app to manage keyboard setup.", Toast.LENGTH_SHORT).show(); true }
            show()
        }
    }

    private fun startVoiceTyping() {
        if (!SpeechRecognizer.isRecognitionAvailable(this)) {
            Toast.makeText(this, "Speech recognition is not available.", Toast.LENGTH_SHORT).show(); return
        }
        try {
            if (speechRecognizer == null) speechRecognizer = SpeechRecognizer.createSpeechRecognizer(this)
            speechRecognizer?.setRecognitionListener(object : RecognitionListener {
                override fun onReadyForSpeech(params: android.os.Bundle?) { Toast.makeText(this@KeyNovaImeService, "Listening…", Toast.LENGTH_SHORT).show() }
                override fun onResults(results: android.os.Bundle?) {
                    val text = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull()
                    if (!text.isNullOrBlank()) insertText(text)
                }
                override fun onError(error: Int) { Toast.makeText(this@KeyNovaImeService, "Voice typing stopped. Try again.", Toast.LENGTH_SHORT).show() }
                override fun onBeginningOfSpeech() {}
                override fun onRmsChanged(rmsdB: Float) {}
                override fun onBufferReceived(buffer: ByteArray?) {}
                override fun onEndOfSpeech() {}
                override fun onPartialResults(partialResults: android.os.Bundle?) {}
                override fun onEvent(eventType: Int, params: android.os.Bundle?) {}
            })
            val language = if (hindi) "hi-IN" else Locale.getDefault().toLanguageTag()
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, language)
                putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
            }
            speechRecognizer?.startListening(intent)
        } catch (_: SecurityException) {
            Toast.makeText(this, "Allow microphone permission in KeyNova app first.", Toast.LENGTH_LONG).show()
        } catch (_: Exception) {
            Toast.makeText(this, "Could not start voice typing.", Toast.LENGTH_SHORT).show()
        }
    }

    private fun insertText(value: String) { currentInputConnection?.commitText(value, 1) }
    private fun weight(w: Float, h: Int) = LinearLayout.LayoutParams(0, dp(h), w).apply { setMargins(dp(2), dp(3), dp(2), dp(3)) }
    private fun rounded(color: Int, radius: Int) = GradientDrawable().apply { setColor(color); cornerRadius = dp(radius).toFloat() }
    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()
}