package com.lexa.keyboard

import android.inputmethodservice.InputMethodService
import android.os.Handler
import android.os.Looper
import android.view.View
import android.view.Gravity
import android.widget.*
import android.graphics.Color
import android.graphics.Typeface

class LexaImeService : InputMethodService() {
    private val handler = Handler(Looper.getMainLooper())
    private var running = false
    private var cursor = 0
    private var content = ""
    private var speed = 300
    private var english = false
    private var lastColonAt = 0L
    private lateinit var status: TextView

    override fun onStartInputView(info: android.view.inputmethod.EditorInfo?, restarting: Boolean) {
        super.onStartInputView(info, restarting)
        loadSavedText()
    }

    private fun loadSavedText() {
        val prefs = getSharedPreferences("lexa", MODE_PRIVATE)
        content = prefs.getString("text", "") ?: ""
        speed = prefs.getInt("speed", 300).coerceIn(200, 500)
        cursor = 0
    }

    override fun onCreateInputView(): View {
        loadSavedText()
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(5, 5, 5, 5)
            setBackgroundColor(Color.rgb(13, 15, 25))
        }
        val brand = TextView(this).apply {
            text = "LEXA | ليكسا  •  معلمك الأفضل"
            textSize = 14f
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            setTextColor(Color.rgb(194, 171, 255))
            setPadding(4, 3, 4, 3)
        }
        root.addView(brand)
        status = TextView(this).apply {
            text = "جاهز • اضغط :: لكتابة النص المحفوظ"
            textSize = 11f
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
            setPadding(3, 2, 3, 5)
        }
        root.addView(status)

        val rows = if (english) listOf(
            listOf("q","w","e","r","t","y","u","i","o","p"),
            listOf("a","s","d","f","g","h","j","k","l"),
            listOf("⇧","z","x","c","v","b","n","m","⌫"),
        ) else listOf(
            listOf("ض","ص","ث","ق","ف","غ","ع","ه","خ","ح"),
            listOf("ش","س","ي","ب","ل","ا","ت","ن","م"),
            listOf("ظ","ط","ذ","د","ز","ر","و","ة","ى"),
        )
        rows.forEach { keys ->
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER
            }
            keys.forEach { key -> addKey(row, key, 1f) }
            root.addView(row, LinearLayout.LayoutParams(-1, 48))
        }
        val bottom = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        addKey(bottom, "?123", 1.1f) { english = !english; setInputView(onCreateInputView()) }
        addKey(bottom, "🌐", 0.8f) { english = !english; setInputView(onCreateInputView()) }
        addKey(bottom, "::", 1.0f) { triggerTyping() }
        addKey(bottom, "إيقاف", 1.0f) { stopTyping() }
        addKey(bottom, "،", 0.8f) { currentInputConnection?.commitText("،", 1) }
        addKey(bottom, "مسافة", 2.5f) { currentInputConnection?.commitText(" ", 1) }
        addKey(bottom, "↵", 0.9f) { currentInputConnection?.commitText("\n", 1) }
        root.addView(bottom, LinearLayout.LayoutParams(-1, 48))

        val footer = TextView(this).apply {
            text = "© جميع الحقوق محفوظة لـ LEXA"
            textSize = 9f
            gravity = Gravity.CENTER
            setTextColor(Color.GRAY)
            setPadding(2, 3, 2, 0)
        }
        root.addView(footer)
        return root
    }

    private fun addKey(row: LinearLayout, label: String, weight: Float, action: (() -> Unit)? = null) {
        val button = Button(this).apply {
            text = label
            textSize = if (label.length > 2) 12f else 17f
            isAllCaps = false
            setTextColor(Color.WHITE)
            setBackgroundColor(if (label == "::") Color.rgb(95, 67, 160) else Color.rgb(39, 42, 54))
            setPadding(0, 0, 0, 0)
            setOnClickListener {
                when (label) {
                    "⌫" -> currentInputConnection?.deleteSurroundingText(1, 0)
                    "⇧" -> Unit
                    else -> if (action != null) action() else currentInputConnection?.commitText(label, 1)
                }
            }
        }
        val lp = LinearLayout.LayoutParams(0, -1, weight).apply {
            setMargins(2, 2, 2, 2)
        }
        row.addView(button, lp)
    }

    private fun stopTyping() {
        running = false
        handler.removeCallbacksAndMessages(null)
        if (::status.isInitialized) status.text = "توقفنا • الإرسال بإيدك"
    }

    private fun triggerTyping() {
        if (running) return
        loadSavedText()
        beginTyping()
    }

    private fun beginTyping() {
        if (content.isBlank()) {
            status.text = "ماكو نص محفوظ • افتح LEXA واحفظ نصك"
            return
        }
        if (currentInputConnection == null) {
            status.text = "اضغط داخل خانة الكتابة أولاً"
            return
        }
        cursor = 0
        running = true
        status.text = "LEXA يكتب الآن… اضغط إيقاف لإيقافه"
        typeChunk()
    }

    private fun typeChunk() {
        if (!running) return
        val ic = currentInputConnection
        if (ic == null || cursor >= content.length) {
            running = false
            status.text = "اكتملت الكتابة • الإرسال بإيدك"
            return
        }
        val charsPerTick = (speed / 25).coerceAtLeast(1)
        val end = (cursor + charsPerTick).coerceAtMost(content.length)
        ic.commitText(content.substring(cursor, end), 1)
        cursor = end
        handler.postDelayed({ typeChunk() }, 40L)
    }

    override fun onDestroy() {
        running = false
        handler.removeCallbacksAndMessages(null)
        super.onDestroy()
    }
}
