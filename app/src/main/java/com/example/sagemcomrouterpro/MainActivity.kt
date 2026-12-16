package com.example.sagemcomrouterpro

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.text.InputType
import android.view.Gravity
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private fun boxBg(fill: String, radius: Float = 26f, stroke: String = "#1E293B") =
        GradientDrawable().apply {
            setColor(Color.parseColor(fill))
            cornerRadius = radius
            setStroke(2, Color.parseColor(stroke))
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences("router_prefs", Context.MODE_PRIVATE)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#060913"))
        }

        // 1. الشريط العلوي
        val header = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#0F172A"))
            setPadding(36, 40, 36, 20)
        }
        val topRow = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        val tvTitle = TextView(this).apply {
            text = "Sagemcom F@st 5866T"
            setTextColor(Color.WHITE); textSize = 20f; setTypeface(null, Typeface.BOLD)
            layoutParams = LinearLayout.LayoutParams(0, -2, 1f)
        }
        val btnToggleLogin = Button(this).apply {
            text = "بيانات الدخول ▾"; setTextColor(Color.parseColor("#38BDF8")); textSize = 11f; isAllCaps = false
            background = boxBg("#1E293B", 16f, "#334155")
            layoutParams = LinearLayout.LayoutParams(-2, 84)
        }
        topRow.addView(tvTitle); topRow.addView(btnToggleLogin)

        val tvStatus = TextView(this).apply {
            text = "● غير متصل بالراوتر"
            setTextColor(Color.parseColor("#94A3B8")); textSize = 12f
            setPadding(0, 6, 0, 0)
        }
        header.addView(topRow); header.addView(tvStatus)
        root.addView(header)

        // 2. شريط التبويبات الأربعة
        val tabBar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setBackgroundColor(Color.parseColor("#0F172A"))
            setPadding(18, 0, 18, 20)
        }
        fun makeTab(t: String) = Button(this).apply {
            text = t; setTextColor(Color.WHITE); textSize = 11f; isAllCaps = false
            background = boxBg("#1E293B", 18f)
            layoutParams = LinearLayout.LayoutParams(0, 96, 1f).apply { setMargins(5, 0, 5, 0) }
        }
        val t1 = makeTab("📡 الإشارة")
        val t2 = makeTab("🎛️ الترددات")
        val t3 = makeTab("📱 الأجهزة")
        val t4 = makeTab("⚡ الأدوات")
        tabBar.addView(t1); tabBar.addView(t2); tabBar.addView(t3); tabBar.addView(t4)
        root.addView(tabBar)

        val scroll = ScrollView(this)
        val body = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(28, 20, 28, 44) }
        scroll.addView(body); root.addView(scroll)

        // بطاقة تسجيل الدخول (قابلة للطي)
        val loginCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = boxBg("#0F172A", 24f, "#1E293B")
            setPadding(28, 24, 28, 24)
            layoutParams = LinearLayout.LayoutParams(-1, -2).apply { setMargins(0, 0, 0, 20) }
        }
        fun inputField(h: String, v: String, isPass: Boolean = false) = EditText(this).apply {
            hint = h; setText(v); setTextColor(Color.WHITE); setHintTextColor(Color.parseColor("#64748B"))
            background = boxBg("#1E293B", 16f, "#334155"); setPadding(24, 18, 24, 18); textSize = 14f
            layoutParams = LinearLayout.LayoutParams(-1, -2).apply { setMargins(0, 0, 0, 12) }
            if (isPass) inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
        }
        val etIp = inputField("IP الراوتر", prefs.getString("ip", "192.168.1.1") ?: "192.168.1.1")
        val etUser = inputField("اسم المستخدم", prefs.getString("user", "admin") ?: "admin")
        val etPass = inputField("كلمة مرور الراوتر", prefs.getString("pass", "") ?: "", true)
        val btnConnect = Button(this).apply {
            text = "اتصال وتحديث البيانات"; setTextColor(Color.WHITE); textSize = 14f; setTypeface(null, Typeface.BOLD)
            background = boxBg("#059669", 18f, "#10B981")
        }
        loginCard.addView(etIp); loginCard.addView(etUser); loginCard.addView(etPass); loginCard.addView(btnConnect)
        body.addView(loginCard)

        btnToggleLogin.setOnClickListener {
            loginCard.visibility = if (loginCard.visibility == View.VISIBLE) View.GONE else View.VISIBLE
        }

        val page1 = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        val page2 = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; visibility = View.GONE }
        val page3 = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; visibility = View.GONE }
        val page4 = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; visibility = View.GONE }

        // --- صفحة 1: الإشارة ---
        val qualityCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = boxBg("#0F172A", 24f, "#1E293B")
            setPadding(28, 24, 28, 24)
            layoutParams = LinearLayout.LayoutParams(-1, -2).apply { setMargins(0, 0, 0, 14) }
        }
        val tvQualityTitle = TextView(this).apply {
            text = "جودة الإشارة العامة: بانتظار القراءة"; setTextColor(Color.WHITE); textSize = 14f; setTypeface(null, Typeface.BOLD)
        }
        val barSignal = ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal).apply {
            max = 100; progress = 0
            layoutParams = LinearLayout.LayoutParams(-1, 24).apply { setMargins(0, 14, 0, 0) }
        }
        qualityCard.addView(tvQualityTitle); qualityCard.addView(barSignal)
        page1.addView(qualityCard)

        fun metricBox(label: String): Pair<LinearLayout, TextView> {
            val b = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                background = boxBg("#0F172A", 22f, "#1E293B")
                setPadding(24, 20, 24, 20)
                layoutParams = LinearLayout.LayoutParams(0, -2, 1f).apply { setMargins(6, 6, 6, 6) }
            }
            val l = TextView(this).apply { text = label; setTextColor(Color.parseColor("#94A3B8")); textSize = 11f }
            val v = TextView(this).apply { text = "-"; setTextColor(Color.WHITE); textSize = 17f; setTypeface(null, Typeface.BOLD) }
            b.addView(l); b.addView(v)
            return Pair(b, v)
        }
        fun addPair(v1: View, v2: View) {
            val r = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
            r.addView(v1); r.addView(v2); page1.addView(r)
        }

        val (bRsrp, tvRsrp) = metricBox("RSRP (قوة الإشارة)")
        val (bSinr, tvSinr) = metricBox("SINR (نقاء الإشارة)")
        addPair(bRsrp, bSinr)

        val (bRsrq, tvRsrq) = metricBox("RSRQ (الجودة)")
        val (bRssi, tvRssi) = metricBox("RSSI")
        addPair(bRsrq, bRssi)

        val (bBand, tvBand) = metricBox("التردد (EARFCN)")
        val (bBw, tvBw) = metricBox("عرض النطاق (BW)")
        addPair(bBand, bBw)

        val (bPci, tvPci) = metricBox("PCI (القطاع)")
        val (bGci, tvGci) = metricBox("GCI (الخلية)")
        addPair(bPci, bGci)

        // --- صفحة 2: الترددات ---
        val bandCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = boxBg("#0F172A", 24f, "#1E293B")
            setPadding(28, 28, 28, 28)
        }
        bandCard.addView(TextView(this).apply {
            text = "اختيار وتثبيت ترددات 4G / 5G"; setTextColor(Color.WHITE); textSize = 16f; setTypeface(null, Typeface.BOLD)
        })

        val bands = listOf("B1", "B3", "B7", "B8", "B20", "B28", "B38", "B40", "B41", "n78")
        val checks = mutableMapOf<String, CheckBox>()
        val r1 = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; setPadding(0, 18, 0, 8) }
        val r2 = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; setPadding(0, 0, 0, 18) }
        bands.forEachIndexed { i, b ->
            val cb = CheckBox(this).apply {
                text = b; setTextColor(Color.WHITE); textSize = 12f
                layoutParams = LinearLayout.LayoutParams(0, -2, 1f)
            }
            checks[b] = cb
            if (i < 5) r1.addView(cb) else r2.addView(cb)
        }
        bandCard.addView(r1); bandCard.addView(r2)

        bandCard.addView(TextView(this).apply {
            text = "بروفايلات دمج سريعة:"; setTextColor(Color.parseColor("#94A3B8")); textSize = 12f; setPadding(0, 0, 0, 8)
        })
                fun makePreset(title: String, list: List<String>): Button = Button(this).apply {
            text = title
            setTextColor(Color.WHITE)
            textSize = 11f
            isAllCaps = false
            background = boxBg("#1E293B", 16f, "#334155")
            layoutParams = LinearLayout.LayoutParams(0, 88, 1f).apply { setMargins(5, 0, 5, 0) }
            setOnClickListener {
                checks.values.forEach { it.isChecked = false }
                list.forEach { checks[it]?.isChecked = true }
            }
        }
        val bP1: Button = makePreset("دمج 5G", listOf("B3", "B7", "n78"))
        val bP2: Button = makePreset("دمج 4G+", listOf("B1", "B3", "B7"))
        val bP3: Button = makePreset("تغطية بعيدة", listOf("B8", "B20"))
        val bP4: Button = makePreset("تلقائي Auto", bands)
                val pRow1 = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; setPadding(0, 0, 0, 10) }
        val pRow2 = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; setPadding(0, 0, 0, 18) }

        fun makePreset(title: String, list: List<String>): Button = Button(this).apply {
            text = title
            setTextColor(Color.WHITE)
            textSize = 11f
            isAllCaps = false
            background = boxBg("#1E293B", 16f, "#334155")
            layoutParams = LinearLayout.LayoutParams(0, 88, 1f).apply { setMargins(5, 0, 5, 0) }
            setOnClickListener {
                checks.values.forEach { it.isChecked = false }
                list.forEach { checks[it]?.isChecked = true }
            }
        }
        val bP1: Button = makePreset("دمج 5G", listOf("B3", "B7", "n78"))
        val bP2: Button = makePreset("دمج 4G+", listOf("B1", "B3", "B7"))
        val bP3: Button = makePreset("تغطية بعيدة", listOf("B8", "B20"))
        val bP4: Button = makePreset("تلقائي Auto", bands)
        pRow1.addView(bP1)
        pRow1.addView(bP2)
        pRow2.addView(bP3)
        pRow2.addView(bP4)
        bandCard.addView(pRow1)
        bandCard.addView(pRow2)
