package com.example.hexime

import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.inputmethodservice.InputMethodService
import android.util.TypedValue
import android.view.Gravity
import android.view.KeyEvent
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.Button
import android.widget.LinearLayout

class HexIME : InputMethodService() {

    private val buf = StringBuilder()
    private var five = false          // 「5」を押した後、次の1文字だけ5桁入力になる
    private var fiveButton: Button? = null

    private val normalColor = Color.parseColor("#37474F")
    private val actionColor = Color.parseColor("#263238")
    private val activeColor = Color.parseColor("#F57C00")

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()

    private fun bg(color: Int) = GradientDrawable().apply {
        setColor(color)
        cornerRadius = dp(8).toFloat()
    }

    private fun makeKey(label: String, color: Int, onClick: (Button) -> Unit): Button =
        Button(this).apply {
            text = label
            setTextColor(Color.WHITE)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 22f)
            typeface = Typeface.MONOSPACE
            isAllCaps = false
            background = bg(color)
            stateListAnimator = null
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 1f)
                .apply { setMargins(dp(2), dp(2), dp(2), dp(2)) }
            setOnClickListener { onClick(this) }
        }

    override fun onCreateInputView(): View {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#121212"))
            setPadding(dp(4), dp(4), dp(4), dp(4))
        }

        // 右端の列: 「5」, Space, Backspace, Enter
        val rightKeys = listOf(
            makeKey("5", normalColor) { toggleFive() }.also { fiveButton = it },
            makeKey("␣", actionColor) { onSpace() },
            makeKey("⌫", actionColor) { onBackspace() },
            makeKey("⏎", actionColor) { onEnter() },
        )

        for (row in 0 until 4) {
            val rowLayout = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, dp(58)
                )
            }
            for (col in 0 until 4) {
                val digit = "0123456789ABCDEF"[row * 4 + col]
                rowLayout.addView(makeKey(digit.toString(), normalColor) { onHex(digit) })
            }
            rowLayout.addView(rightKeys[row])
            root.addView(rowLayout)
        }
        refreshFiveButton()
        return root
    }

    override fun onStartInput(attribute: EditorInfo?, restarting: Boolean) {
        super.onStartInput(attribute, restarting)
        buf.setLength(0)
        five = false
        refreshFiveButton()
    }

    private fun refreshFiveButton() {
        fiveButton?.background = bg(if (five) activeColor else normalColor)
    }

    private fun toggleFive() {
        five = !five
        refreshFiveButton()
    }

    private fun onHex(c: Char) {
        val ic = currentInputConnection ?: return
        buf.append(c)
        val need = if (five) 5 else 4
        if (buf.length < need) {
            ic.setComposingText(buf.toString(), 1)
            return
        }
        val cp = buf.toString().toInt(16)
        buf.setLength(0)
        five = false           // 「5」は次の1文字だけ有効
        refreshFiveButton()
        val valid = cp in 0..0x10FFFF && cp !in 0xD800..0xDFFF
        if (valid) {
            ic.commitText(String(Character.toChars(cp)), 1)
        } else {
            ic.setComposingText("", 1)   // 不正なコードポイントは破棄
        }
    }

    private fun clearComposing() {
        if (buf.isNotEmpty()) {
            currentInputConnection?.setComposingText("", 1)
            buf.setLength(0)
        }
    }

    private fun onSpace() {
        clearComposing()
        currentInputConnection?.commitText(" ", 1)
    }

    private fun onBackspace() {
        val ic = currentInputConnection ?: return
        if (buf.isNotEmpty()) {
            buf.deleteCharAt(buf.length - 1)
            ic.setComposingText(buf.toString(), 1)
        } else {
            sendDownUpKeyEvents(KeyEvent.KEYCODE_DEL)
        }
    }

    private fun onEnter() {
        clearComposing()
        val ic = currentInputConnection ?: return
        val info = currentInputEditorInfo
        val action = info?.imeOptions?.and(EditorInfo.IME_MASK_ACTION) ?: EditorInfo.IME_ACTION_NONE
        val noEnterAction = info?.imeOptions?.and(EditorInfo.IME_FLAG_NO_ENTER_ACTION) != 0
        if (!noEnterAction && action != EditorInfo.IME_ACTION_NONE && action != EditorInfo.IME_ACTION_UNSPECIFIED) {
            ic.performEditorAction(action)
        } else {
            sendDownUpKeyEvents(KeyEvent.KEYCODE_ENTER)
        }
    }
}
