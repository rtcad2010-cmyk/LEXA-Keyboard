package com.lexa.keyboard

import android.app.Activity
import android.os.Bundle
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.view.Gravity
import android.view.inputmethod.InputMethodManager
import android.widget.*

class MainActivity : Activity() {
    private val prefs by lazy { getSharedPreferences("lexa", Context.MODE_PRIVATE) }
    private lateinit var textBox: EditText
    private lateinit var speedLabel: TextView
    private lateinit var countLabel: TextView
    private var speed = 300

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        speed = prefs.getInt("speed", 300).coerceIn(200, 500)

        val page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(18, 18, 18, 18)
            setBackgroundColor(Color.rgb(12, 14, 23))
        }
        val scroll = ScrollView(this)
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(2, 4, 2, 18)
        }
        fun label(value: String, size: Float, color: Int = Color.WHITE, bold: Boolean = false) =
            TextView(this).apply {
                text = value
                textSize = size
                setTextColor(color)
                if (bold) typeface = Typeface.DEFAULT_BOLD
                setPadding(4, 7, 4, 7)
            }
        fun button(value: String, action: () -> Unit) {
            val b = Button(this).apply {
                text = value
                isAllCaps = false
                setTextColor(Color.WHITE)
                setBackgroundColor(Color.rgb(74, 56, 119))
                setOnClickListener { action() }
            }
            content.addView(b, LinearLayout.LayoutParams(-1, -2).apply { setMargins(0, 5, 0, 5) })
        }

        content.addView(label("LEXA | ليكسا", 30f, Color.rgb(195, 174, 255), true).apply { gravity = Gravity.CENTER })
        content.addView(label("معلمك الأفضل", 18f, Color.WHITE, true).apply { gravity = Gravity.CENTER })
        content.addView(label("© جميع الحقوق محفوظة لـ LEXA", 11f, Color.LTGRAY).apply { gravity = Gravity.CENTER })
        content.addView(label("لوحة التحكم", 20f, Color.WHITE, true))

        val actions = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        val enable = Button(this).apply {
            text = "تفعيل الكيبورد ⚡"
            isAllCaps = false
            setOnClickListener { startActivity(Intent("android.settings.INPUT_METHOD_SETTINGS")) }
        }
        val choose = Button(this).apply {
            text = "اختيار الكيبورد ✓"
            isAllCaps = false
            setOnClickListener { (getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager).showInputMethodPicker() }
        }
        actions.addView(enable, LinearLayout.LayoutParams(0, -2, 1f))
        actions.addView(choose, LinearLayout.LayoutParams(0, -2, 1f))
        content.addView(actions)

        content.addView(label("النص الذي تريد أن يكتبه LEXA", 16f, Color.WHITE, true))
        textBox = EditText(this).apply {
            hint = "اكتب أو الصق النص هنا…"
            setText(prefs.getString("text", ""))
            textSize = 17f
            minLines = 8
            maxLines = 16
            gravity = Gravity.TOP or Gravity.RIGHT
            setPadding(12, 12, 12, 12)
            setTextColor(Color.WHITE)
            setHintTextColor(Color.GRAY)
            setBackgroundColor(Color.rgb(35, 36, 44))
        }
        content.addView(textBox, LinearLayout.LayoutParams(-1, -2))
        countLabel = label("", 12f, Color.rgb(170, 160, 205))
        content.addView(countLabel)
        textBox.addTextChangedListener(object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) { updateCount() }
            override fun afterTextChanged(s: android.text.Editable?) {}
        })
        updateCount()

        content.addView(label("سرعة الكتابة: $speed حرف/ثانية", 16f, Color.WHITE, true).also { speedLabel = it })
        val speedBar = SeekBar(this).apply {
            max = 300
            progress = speed - 200
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                    speed = 200 + progress
                    speedLabel.text = "سرعة الكتابة: $speed حرف/ثانية"
                }
                override fun onStartTrackingTouch(seekBar: SeekBar?) {}
                override fun onStopTrackingTouch(seekBar: SeekBar?) { prefs.edit().putInt("speed", speed).apply() }
            })
        }
        content.addView(speedBar)
        content.addView(label("طريقة التشغيل", 16f, Color.WHITE, true))
        content.addView(label("افتح أي تطبيق، اختر كيبورد LEXA، اضغط زر :: في الكيبورد وسيبدأ بكتابة النص المحفوظ. الإرسال يبقى بإيدك.", 14f, Color.LTGRAY))
        button("💾 حفظ النص والإعدادات") {
            prefs.edit().putString("text", textBox.text.toString()).putInt("speed", speed).apply()
            Toast.makeText(this, "تم حفظ النص والإعدادات", Toast.LENGTH_SHORT).show()
        }
        button("مسح النص") {
            textBox.setText("")
            prefs.edit().putString("text", "").apply()
        }
        button("اختيار كيبورد LEXA") {
            (getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager).showInputMethodPicker()
        }
        content.addView(label("LEXA | ليكسا", 16f, Color.rgb(195, 174, 255), true).apply { gravity = Gravity.CENTER })
        content.addView(label("معلمك الأفضل  •  © جميع الحقوق محفوظة", 10f, Color.GRAY).apply { gravity = Gravity.CENTER })

        scroll.addView(content)
        page.addView(scroll, LinearLayout.LayoutParams(-1, -1))
        setContentView(page)
    }

    private fun updateCount() {
        if (!::countLabel.isInitialized || !::textBox.isInitialized) return
        val words = textBox.text.toString().trim().split(Regex("\\s+")).count { it.isNotBlank() }
        val chars = textBox.text.length
        countLabel.text = "عدد الكلمات: $words  •  عدد الأحرف: $chars"
    }
}
