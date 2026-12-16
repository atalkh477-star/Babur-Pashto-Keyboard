package com.babur.keyboard

import android.inputmethodservice.InputMethodService
import android.graphics.Color
import android.graphics.Typeface
import android.view.Gravity
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class BaburInputMethodService : InputMethodService() {
    private var english = false
    private var shift = false
    private lateinit var root: LinearLayout
    private lateinit var suggestions: LinearLayout
    private val pashtoRows = listOf("ض ص ث ق ف غ ع ه خ ح ج چ", "ش س ی ب ل ا ت ن م ک ګ", "ظ ط ز ر ړ د و ۍ پ")
    private val englishRows = listOf("q w e r t y u i o p", "a s d f g h j k l", "z x c v b n m")

    override fun onCreateInputView(): View {
        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(4, 6, 4, 8)
            setBackgroundColor(Color.rgb(235, 242, 235))
        }
        suggestions = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }
        root.addView(suggestions, LinearLayout.LayoutParams(-1, dp(42)))
        renderKeys()
        return root
    }

    override fun onStartInputView(info: EditorInfo?, restarting: Boolean) {
        super.onStartInputView(info, restarting)
        refreshSuggestions()
    }

    private fun renderKeys() {
        while (root.childCount > 1) root.removeViewAt(1)
        val rows = if (english) englishRows else pashtoRows
        rows.forEach { row ->
            val line = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER }
            row.split(" ").forEach { key -> line.addView(keyButton(if (shift) key.uppercase() else key), weight = 1f) }
            root.addView(line, LinearLayout.LayoutParams(-1, dp(49)))
        }
        val controls = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        controls.addView(keyButton("⇧") { shift = !shift; renderKeys() }, weight = 1f)
        controls.addView(keyButton("?123") { }, weight = 1f)
        controls.addView(keyButton(if (english) "EN" else "پښتو") { english = !english; renderKeys() }, weight = 1f)
        controls.addView(keyButton("،") { commit("،") }, weight = 1f)
        controls.addView(keyButton("فاصله") { commit(" ") }, weight = 3f)
        controls.addView(keyButton("⌫") { currentInputConnection?.deleteSurroundingText(1, 0); refreshSuggestions() }, weight = 1f)
        controls.addView(keyButton("↵") { currentInputConnection?.sendKeyEvent(android.view.KeyEvent(android.view.KeyEvent.ACTION_DOWN, android.view.KeyEvent.KEYCODE_ENTER)); currentInputConnection?.sendKeyEvent(android.view.KeyEvent(android.view.KeyEvent.ACTION_UP, android.view.KeyEvent.KEYCODE_ENTER)) }, weight = 1f)
        root.addView(controls, LinearLayout.LayoutParams(-1, dp(48)))
    }

    private fun keyButton(label: String, action: (() -> Unit)? = null): Button {
        return Button(this).apply {
            text = label
            textSize = 17f
            isAllCaps = false
            setTextColor(Color.rgb(25, 55, 35))
            setTypeface(typeface, Typeface.BOLD)
            setPadding(0, 0, 0, 0)
            minWidth = 0
            minimumWidth = 0
            minimumHeight = 0
            setOnClickListener { action?.invoke() ?: commit(label) }
            layoutParams = LinearLayout.LayoutParams(0, dp(46), 1f).apply { setMargins(2, 2, 2, 2) }
        }
    }

    private fun LinearLayout.addView(view: View, weight: Float) {
        addView(view, LinearLayout.LayoutParams(0, dp(46), weight).apply { setMargins(2, 2, 2, 2) })
    }

    private fun commit(value: String) {
        currentInputConnection?.commitText(value, 1)
        if (shift) { shift = false; renderKeys() }
        refreshSuggestions()
    }

    private fun refreshSuggestions() {
        if (!::suggestions.isInitialized) return
        suggestions.removeAllViews()
        val before = currentInputConnection?.getTextBeforeCursor(40, 0)?.toString().orEmpty()
        val token = before.takeLastWhile { it.isLetter() }
        val words = if (token.isBlank()) listOf("سلام", "مننه", "الحمد لله")
            else (if (english) listOf("hello", "help", "how") else listOf("سلام", "ستړی", "ستاسو", "مننه"))
                .filter { it.startsWith(token, ignoreCase = true) && it != token }.take(3)
        words.forEach { word ->
            val item = TextView(this).apply {
                text = word
                textSize = 17f
                gravity = Gravity.CENTER
                setTextColor(Color.rgb(25, 65, 40))
                setPadding(dp(10), 0, dp(10), 0)
                setOnClickListener {
                    val n = token.length
                    if (n > 0) currentInputConnection?.deleteSurroundingText(n, 0)
                    currentInputConnection?.commitText("$word ", 1)
                    refreshSuggestions()
                }
            }
            suggestions.addView(item, LinearLayout.LayoutParams(0, -1, 1f))
        }
    }

    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()
}
