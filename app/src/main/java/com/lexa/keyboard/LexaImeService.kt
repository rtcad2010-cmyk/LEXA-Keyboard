package com.lexa.keyboard

import android.inputmethodservice.InputMethodService
import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.*
import android.graphics.Color

class LexaImeService : InputMethodService() {
    private val handler = Handler(Looper.getMainLooper())
    private var running = false
    private var cursor = 0
    private var content = ""
    private var speed = 300
    private lateinit var status: TextView

    override fun onCreateInputView(): View {
        val prefs = getSharedPreferences("lexa", MODE_PRIVATE)
        content = prefs.getString("text", "") ?: ""
        speed = prefs.getInt("speed", 300).coerceIn(200, 500)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(10, 8, 10, 8)
            setBackgroundColor(Color.rgb(16, 21, 43))
        }
        val brand = TextView(this).apply {
            text = "LEXA | ليكسا     •     معلمك الأفضل"
            textSize = 16f
            setTextColor(Color.rgb(205, 190, 255))
            setPadding(6, 4, 6, 8)
        }
        root.addView(brand)
        status = TextView(this).apply {
            text = if (content.isBlank()) "افتح تطبيق LEXA والصق النص ثم احفظه" else "النص جاهز • السرعة $speed حرف/ثانية"
            textSize = 13f
            setTextColor(Color.WHITE)
            setPadding(6, 4, 6, 8)
        }
        root.addView(status)
        val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        val start = Button(this).apply { text = "ابدأ الكتابة"; setOnClickListener { beginTyping() } }
        val stop = Button(this).apply { text = "إيقاف"; setOnClickListener { stopTyping() } }
        val reload = Button(this).apply {
            text = "تحديث النص"
            setOnClickListener {
                stopTyping()
                content = getSharedPreferences("lexa", MODE_PRIVATE).getString("text", "") ?: ""
                speed = getSharedPreferences("lexa", MODE_PRIVATE).getInt("speed", 300).coerceIn(200, 500)
                cursor = 0
                status.text = "تم تحديث النص • $speed حرف/ثانية"
            }
        }
        row.addView(start, LinearLayout.LayoutParams(0, -2, 1f))
        row.addView(stop, LinearLayout.LayoutParams(0, -2, 1f))
        row.addView(reload, LinearLayout.LayoutParams(0, -2, 1f))
        root.addView(row)
        val footer = TextView(this).apply {
            text = "© LEXA — جميع الحقوق محفوظة"
            textSize = 10f
            setTextColor(Color.LTGRAY)
            setPadding(6, 5, 6, 2)
        }
        root.addView(footer)
        return root
    }

    private fun beginTyping() {
        if (running) return
        if (content.isBlank()) {
            status.text = "ماكو نص محفوظ. افتح تطبيق LEXA أولاً."
            return
        }
        if (currentInputConnection == null) {
            status.text = "اضغط داخل خانة الكتابة أولاً."
            return
        }
        if (cursor >= content.length) cursor = 0
        running = true
        status.text = "جاري إدخال النص... تگدر توقف بأي لحظة"
        typeChunk()
    }

    private fun typeChunk() {
        if (!running) return
        val ic = currentInputConnection
        if (ic == null || cursor >= content.length) {
            stopTyping()
            status.text = "اكتملت الكتابة. إنت اضغط إرسال."
            return
        }
        val charsPerTick = (speed / 25).coerceAtLeast(1)
        val end = (cursor + charsPerTick).coerceAtMost(content.length)
        ic.commitText(content.substring(cursor, end), 1)
        cursor = end
        handler.postDelayed({ typeChunk() }, 40L)
    }

    private fun stopTyping() {
        running = false
        handler.removeCallbacksAndMessages(null)
        if (::status.isInitialized) status.text = "تم الإيقاف • موضع النص: $cursor/${content.length}"
    }

    override fun onFinishInput() {
        stopTyping()
        super.onFinishInput()
    }

    override fun onDestroy() {
        stopTyping()
        super.onDestroy()
    }
}