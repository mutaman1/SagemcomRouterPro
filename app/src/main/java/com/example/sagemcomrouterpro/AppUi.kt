package com.example.sagemcomrouterpro

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.text.InputType
import android.view.Gravity
import android.view.View
import android.widget.*

class AppUi(private val ctx: Context) {

    fun box(bg: String, stroke: String = "#1E293B"): GradientDrawable {
        val d = GradientDrawable()
        d.setColor(Color.parseColor(bg))
        d.cornerRadius = 20f
        d.setStroke(2, Color.parseColor(stroke))
        return d
    }

    fun btn(title: String, bg: String, stroke: String = "#334155"): Button {
        val b = Button(ctx)
        b.text = title
        b.setTextColor(Color.WHITE)
        b.textSize = 13f
        b.isAllCaps = false
        b.background = box(bg, stroke)
        val lp = LinearLayout.LayoutParams(-1, -2)
        lp.setMargins(0, 0, 0, 12)
        b.layoutParams = lp
        return b
    }

    fun tabBtn(title: String): Button {
        val b = Button(ctx)
        b.text = title
        b.setTextColor(Color.WHITE)
        b.textSize = 11f
        b.isAllCaps = false
        b.background = box("#1E293B")
        val lp = LinearLayout.LayoutParams(0, 96, 1f)
        lp.setMargins(5, 0, 5, 0)
        b.layoutParams = lp
        return b
    }

    fun input(hintText: String, value: String, isPass: Boolean): EditText {
        val et = EditText(ctx)
        et.hint = hintText
        et.setText(value)
        et.setTextColor(Color.WHITE)
        et.setHintTextColor(Color.parseColor("#64748B"))
        et.background = box("#1E293B", "#334155")
        et.setPadding(24, 18, 24, 18)
        val lp = LinearLayout.LayoutParams(-1, -2)
        lp.setMargins(0, 0, 0, 12)
        et.layoutParams = lp
        if (isPass) et.inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
        return et
    }

    fun label(textStr: String, colorHex: String = "#E2E8F0", size: Float = 14f, bold: Boolean = false): TextView {
        val tv = TextView(ctx)
        tv.text = textStr
        tv.setTextColor(Color.parseColor(colorHex))
        tv.textSize = size
        if (bold) tv.setTypeface(null, Typeface.BOLD)
        return tv
    }

    fun cardBox(textStr: String): TextView {
        val tv = label(textStr, "#E2E8F0", 14f, false)
        tv.background = box("#0F172A")
        tv.setPadding(24, 24, 24, 24)
        val lp = LinearLayout.LayoutParams(-1, -2)
        lp.setMargins(0, 0, 0, 14)
        tv.layoutParams = lp
        return tv
    }

    fun metric(title: String): Pair<LinearLayout, TextView> {
        val b = LinearLayout(ctx)
        b.orientation = LinearLayout.VERTICAL
        b.background = box("#0F172A")
        b.setPadding(24, 20, 24, 20)
        val lp = LinearLayout.LayoutParams(0, -2, 1f)
        lp.setMargins(6, 6, 6, 6)
        b.layoutParams = lp
        b.addView(label(title, "#94A3B8", 11f, false))
        val valTv = label("-", "#FFFFFF", 17f, true)
        b.addView(valTv)
        return Pair(b, valTv)
    }

    fun rowOf(v1: View, v2: View): LinearLayout {
        val r = LinearLayout(ctx)
        r.orientation = LinearLayout.HORIZONTAL
        r.addView(v1)
        r.addView(v2)
        return r
    }
}
