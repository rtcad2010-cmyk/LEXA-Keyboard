package com.lexa.keyboard

import android.app.Activity
import android.os.Bundle
import android.content.Context
import android.content.Intent
import android.view.inputmethod.InputMethodManager
import android.widget.*

class MainActivity : Activity() {
    private val prefs by lazy { getSharedPreferences("lexa", Context.MODE_PRIVATE) }
    private lateinit var textBox: EditText
    private lateinit var speedLabel: TextView
    private var speed = 300

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        speed = prefs.getInt("speed", 300).coerceIn(200, 500)

        val page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 28, 24, 24)
            setBackgroundColor(0xFF10152B.toInt())
        }
        fun label(value: String, size: Float, color: Int = 0xFFFFFFFF.toInt()) =
            TextView(this).apply { text = value; textSize = size; setTextColor(color) }

        page.addView(label("LEXA", 30f, 0xFFB9A5FF.toInt()))
        page.addView(label("ليكسا • معلمك الأفضل", 18f))
        page.addView(label("© جميع الحقوق محفوظة لـ LEXA", 12f, 0xFFB9A5FF.toInt()))

        textBox = EditText(this).apply {
            hint = "الصق النص هنا (حتى 4000 كلمة)"
            setText(prefs.getString("text", ""))
            textSize = 17f
            minLines = 7
            maxLines = 12
            gravity = android.view.Gravity.TOP
            setPadding(14, 14, 14, 14)
            setTextColor(0xFF10152B.toInt())
            setHintTextColor(0xFF777777.toInt())
            setBackgroundColor(0xFFFFFFFF.toInt())
        }
        page.addView(textBox, LinearLayout.LayoutParams(-1, 0, 1f))
        speedLabel = label("سرعة الكتابة: $speed حرف/ثانية", 16f)
        page.addView(speedLabel)

        val speedBar = SeekBar(this).apply {
            max = 300
            progress = speed - 200
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                    speed = 200 + progress
                    speedLabel.text = "سرعة الكتابة: $speed حرف/ثانية"
                }
                override fun onStartTrackingTouch(seekBar: SeekBar?) {}
                override fun onStopTrackingTouch(seekBar: SeekBar?) {
                    prefs.edit().putInt("speed", speed).apply()
                }
            })
        }
        page.addView(speedBar)

        fun actionButton(title: String, callback: () -> Unit) {
            val b = Button(this).apply { text = title; setOnClickListener { callback() } }
            page.addView(b, LinearLayout.LayoutParams(-1, -2))
        }
        actionButton("حفظ النص والإعدادات") {
            prefs.edit().putString("text", textBox.text.toString()).putInt("speed", speed).apply()
            Toast.makeText(this, "تم الحفظ", Toast.LENGTH_SHORT).show()
        }
        actionButton("تفعيل كيبورد LEXA") {
            startActivity(Intent("android.settings.INPUT_METHOD_SETTINGS"))
        }
        actionButton("اختيار كيبورد LEXA") {
            (getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager).showInputMethodPicker()
        }
        actionButton("فتح لوحة التجربة") {
            prefs.edit().putString("text", textBox.text.toString()).putInt("speed", speed).apply()
            (getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager).showInputMethodPicker()
            Toast.makeText(this, "اختار LEXA من قائمة لوحات المفاتيح", Toast.LENGTH_LONG).show()
        }
        setContentView(page)
    }
}