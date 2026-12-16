package com.babur.keyboard

import android.app.AlertDialog
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.inputmethodservice.InputMethodService
import android.view.Gravity
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.HorizontalScrollView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

class BaburInputMethodService : InputMethodService() {
    private enum class Page { LETTERS, NUMBERS, SYMBOLS }
    private var page = Page.LETTERS
    private var english = false
    private var shifted = false
    private lateinit var root: LinearLayout
    private lateinit var suggestionBar: LinearLayout
    private lateinit var keyArea: LinearLayout

    private val pashtoRows = listOf(
        listOf("ض","ص","ث","ق","ف","غ","ع","ه","خ","ح","ج","چ"),
        listOf("ش","س","ی","ب","ل","ا","ت","ن","م","ک","ګ"),
        listOf("ظ","ط","ز","ر","ړ","د","و","پ","ټ","ډ"),
        listOf("ځ","څ","ژ","ږ","ښ","ڼ","ې","ۍ","ئ","ء")
    )
    private val englishRows = listOf(
        listOf("q","w","e","r","t","y","u","i","o","p"),
        listOf("a","s","d","f","g","h","j","k","l"),
        listOf("z","x","c","v","b","n","m")
    )
    private val numberRows = listOf(
        listOf("1","2","3","4","5","6","7","8","9","0"),
        listOf("@","#","$","%","&","-","+","(",")","/"),
        listOf("*","\"","'",":",";","!","?"),
        listOf("=","_","\\","[","]","{","}")
    )
    private val symbolRows = listOf(
        listOf("~","`","|","•","√","π","÷","×","¶","∆"),
        listOf("£","¢","€","¥","^","°","=","{","}"),
        listOf("%","©","®","™","✓","[","]","<",">"),
        listOf("،","؛","؟","۔","…","ء","ـ")
    )
    private val phrases = listOf("بسم الله الرحمن الرحيم","السلام علیکم","وعلیکم السلام","الحمد لله","سبحان الله","ان شاء الله","ما شاء الله","استغفرالله","الله اکبر")

    override fun onCreateInputView(): View {
        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(5), dp(4), dp(5), dp(3))
            background = rounded(Color.rgb(226, 235, 228), 14)
        }
        suggestionBar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        root.addView(suggestionBar, LinearLayout.LayoutParams(-1, dp(38)))
        addPhraseStrip()
        keyArea = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        root.addView(keyArea, LinearLayout.LayoutParams(-1, 0, 1f))
        addControlRow()
        addFooter()
        renderKeys()
        return root
    }

    override fun onStartInputView(info: EditorInfo?, restarting: Boolean) {
        super.onStartInputView(info, restarting)
        refreshSuggestions()
    }

    private fun addPhraseStrip() {
        val scroll = HorizontalScrollView(this).apply { isHorizontalScrollBarEnabled = false }
        val strip = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        phrases.forEach { phrase ->
            val chip = TextView(this).apply {
                text = phrase
                textSize = 13f
                gravity = Gravity.CENTER
                setTextColor(Color.rgb(24, 83, 48))
                setPadding(dp(10), dp(5), dp(10), dp(5))
                background = rounded(Color.WHITE, 18)
                setOnClickListener { commit(phrase + " ") }
            }
            strip.addView(chip, LinearLayout.LayoutParams(-2, dp(30)).apply { setMargins(dp(3), 0, dp(3), 0) })
        }
        scroll.addView(strip)
        root.addView(scroll, LinearLayout.LayoutParams(-1, dp(35)))
    }

    private fun addControlRow() {
        val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER }
        row.addView(actionKey("⇧", 1f) { shifted = !shifted; renderKeys() })
        row.addView(actionKey(if (page == Page.LETTERS) "?123" else "ABC", 1.25f) {
            page = if (page == Page.LETTERS) Page.NUMBERS else Page.LETTERS
            renderKeys()
        })
        row.addView(actionKey("=\\<", 1f) {
            page = if (page == Page.SYMBOLS) Page.NUMBERS else Page.SYMBOLS
            renderKeys()
        })
        row.addView(actionKey(if (english) "EN" else "پښتو", 1.35f) { english = !english; page = Page.LETTERS; renderKeys(); refreshSuggestions() })
        row.addView(actionKey("،", 0.85f) { commit(if (english) "," else "،") })
        row.addView(actionKey("فاصله", 2.6f) { commit(" ") })
        row.addView(actionKey("⌫", 1f) { deletePrevious(); refreshSuggestions() })
        row.addView(actionKey("↵", 0.9f) { sendEnter() })
        root.addView(row, LinearLayout.LayoutParams(-1, dp(49)))
    }

    private fun addFooter() {
        val footer = TextView(this).apply {
            text = "ترتیب کوونکی: محمد ایوب شینواری  •  معلومات"
            textSize = 10f
            gravity = Gravity.CENTER
            setTextColor(Color.rgb(75, 93, 79))
            setPadding(0, dp(2), 0, 0)
            setOnClickListener {
                AlertDialog.Builder(this@BaburInputMethodService)
                    .setTitle("د بابر پښتو کیبورډ")
                    .setMessage("ترتیب کوونکی: محمد ایوب شینواری\nایمیل: atalkh477@gmail.com\nواټساپ: د شمېرې له ترلاسه کېدو وروسته به ورزیات شي")
                    .setPositiveButton("سمه ده", null)
                    .show()
            }
        }
        root.addView(footer, LinearLayout.LayoutParams(-1, dp(20)))
    }

    private fun renderKeys() {
        if (!::keyArea.isInitialized) return
        keyArea.removeAllViews()
        val rows = when (page) {
            Page.LETTERS -> if (english) englishRows else pashtoRows
            Page.NUMBERS -> numberRows
            Page.SYMBOLS -> symbolRows
        }
        rows.forEach { keys ->
            val line = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER
            }
            keys.forEach { key ->
                val label = if (shifted && key.length == 1) key.uppercase() else key
                line.addView(keyView(label) { commit(label) }, LinearLayout.LayoutParams(0, 0, 1f).apply {
                    height = 0
                    setMargins(dp(2), dp(2), dp(2), dp(2))
                })
            }
            keyArea.addView(line, LinearLayout.LayoutParams(-1, 0, 1f))
        }
    }

    private fun keyView(label: String, action: () -> Unit): TextView =
        TextView(this).apply {
            text = label
            textSize = if (label.length > 1) 15f else 20f
            gravity = Gravity.CENTER
            setTextColor(Color.rgb(31, 48, 36))
            typeface = Typeface.DEFAULT_BOLD
            background = rounded(Color.WHITE, 7)
            elevation = dp(1).toFloat()
            isClickable = true
            isFocusable = true
            setOnClickListener { action() }
        }

    private fun actionKey(label: String, weight: Float, action: () -> Unit): TextView =
        TextView(this).apply {
            text = label
            textSize = 14f
            gravity = Gravity.CENTER
            setTextColor(Color.rgb(255, 255, 255))
            typeface = Typeface.DEFAULT_BOLD
            background = rounded(Color.rgb(42, 105, 65), 8)
            isClickable = true
            setOnClickListener { action() }
            layoutParams = LinearLayout.LayoutParams(0, dp(43), weight).apply { setMargins(dp(2), dp(2), dp(2), dp(2)) }
        }

    private fun refreshSuggestions() {
        if (!::suggestionBar.isInitialized) return
        suggestionBar.removeAllViews()
        val before = currentInputConnection?.getTextBeforeCursor(64, 0)?.toString().orEmpty()
        val token = before.takeLastWhile { it.isLetter() }
        val candidates = if (token.isBlank()) {
            if (english) listOf("Hello", "Thank you", "Please") else listOf("سلام", "مننه", "الحمد لله")
        } else {
            val dictionary = if (english) listOf("hello","help","how","have","happy","home","good","thanks")
                else listOf("سلام","سلامونه","ستړی","ستاسو","مننه","مهرباني","الله","کتاب","پښتو","افغانستان","الحمد")
            dictionary.filter { it.startsWith(token, ignoreCase = true) && it != token }.distinct().take(3)
        }
        candidates.forEach { word ->
            val item = TextView(this).apply {
                text = word
                textSize = 15f
                gravity = Gravity.CENTER
                setTextColor(Color.rgb(27, 82, 48))
                setPadding(dp(8), 0, dp(8), 0)
                setOnClickListener {
                    if (token.isNotEmpty()) currentInputConnection?.deleteSurroundingTextInCodePoints(token.codePointCount(0, token.length), 0)
                    currentInputConnection?.commitText("$word ", 1)
                    refreshSuggestions()
                }
            }
            suggestionBar.addView(item, LinearLayout.LayoutParams(0, -1, 1f))
        }
    }

    private fun commit(value: String) {
        currentInputConnection?.commitText(value, 1)
        if (shifted && page == Page.LETTERS) { shifted = false; renderKeys() }
        refreshSuggestions()
    }

    private fun deletePrevious() {
        val connection = currentInputConnection ?: return
        val selected = connection.getSelectedText(0)
        if (!selected.isNullOrEmpty()) connection.commitText("", 1)
        else connection.deleteSurroundingTextInCodePoints(1, 0)
    }

    private fun sendEnter() {
        val connection = currentInputConnection ?: return
        val action = currentInputEditorInfo?.imeOptions?.and(EditorInfo.IME_MASK_ACTION) ?: EditorInfo.IME_ACTION_NONE
        if (action != EditorInfo.IME_ACTION_NONE && action != EditorInfo.IME_ACTION_UNSPECIFIED) connection.performEditorAction(action)
        else connection.commitText("\n", 1)
    }

    private fun rounded(color: Int, radius: Int) = GradientDrawable().apply {
        setColor(color)
        cornerRadius = dp(radius).toFloat()
    }

    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()
}
