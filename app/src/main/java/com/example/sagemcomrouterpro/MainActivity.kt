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

    private fun styleBox(bgColor: String, strokeColor: String = "#1E293B"): GradientDrawable {
        val d = GradientDrawable()
        d.setColor(Color.parseColor(bgColor))
        d.cornerRadius = 22f
        d.setStroke(2, Color.parseColor(strokeColor))
        return d
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences("router_prefs", Context.MODE_PRIVATE)

        val root = LinearLayout(this)
        root.orientation = LinearLayout.VERTICAL
        root.setBackgroundColor(Color.parseColor("#060913"))

        // الشريط العلوي
        val header = LinearLayout(this)
        header.orientation = LinearLayout.VERTICAL
        header.setBackgroundColor(Color.parseColor("#0F172A"))
        header.setPadding(36, 40, 36, 20)

        val tvTitle = TextView(this)
        tvTitle.text = "Sagemcom F@st 5866T 5G"
        tvTitle.setTextColor(Color.WHITE)
        tvTitle.textSize = 20f
        tvTitle.setTypeface(null, Typeface.BOLD)

        val tvStatus = TextView(this)
        tvStatus.text = "● غير متصل بالراوتر"
        tvStatus.setTextColor(Color.parseColor("#38BDF8"))
        tvStatus.textSize = 13f

        header.addView(tvTitle)
        header.addView(tvStatus)
        root.addView(header)

        // التبويبات
        val tabBar = LinearLayout(this)
        tabBar.orientation = LinearLayout.HORIZONTAL
        tabBar.setBackgroundColor(Color.parseColor("#0F172A"))
        tabBar.setPadding(16, 0, 16, 16)

        fun createTab(title: String): Button {
            val b = Button(this)
            b.text = title
            b.setTextColor(Color.WHITE)
            b.textSize = 11f
            b.isAllCaps = false
            b.background = styleBox("#1E293B")
            val lp = LinearLayout.LayoutParams(0, 96, 1f)
            lp.setMargins(5, 0, 5, 0)
            b.layoutParams = lp
            return b
        }

        val t1 = createTab("📡 الإشارة")
        val t2 = createTab("🎛️ الترددات")
        val t3 = createTab("📱 الأجهزة")
        val t4 = createTab("⚡ الأدوات")
        tabBar.addView(t1)
        tabBar.addView(t2)
        tabBar.addView(t3)
        tabBar.addView(t4)
        root.addView(tabBar)

        val scroll = ScrollView(this)
        val body = LinearLayout(this)
        body.orientation = LinearLayout.VERTICAL
        body.setPadding(28, 20, 28, 44)
        scroll.addView(body)
        root.addView(scroll)

        // بطاقة تسجيل الدخول
        val loginCard = LinearLayout(this)
        loginCard.orientation = LinearLayout.VERTICAL
        loginCard.background = styleBox("#0F172A")
        loginCard.setPadding(28, 24, 28, 24)
        val loginLp = LinearLayout.LayoutParams(-1, -2)
        loginLp.setMargins(0, 0, 0, 18)
        loginCard.layoutParams = loginLp

        fun createInput(hintText: String, defVal: String, isPass: Boolean): EditText {
            val et = EditText(this)
            et.hint = hintText
            et.setText(defVal)
            et.setTextColor(Color.WHITE)
            et.setHintTextColor(Color.parseColor("#64748B"))
            et.background = styleBox("#1E293B", "#334155")
            et.setPadding(24, 18, 24, 18)
            val lp = LinearLayout.LayoutParams(-1, -2)
            lp.setMargins(0, 0, 0, 12)
            et.layoutParams = lp
            if (isPass) {
                et.inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
            }
            return et
        }

        val etIp = createInput("IP الراوتر", prefs.getString("ip", "192.168.1.1") ?: "192.168.1.1", false)
        val etUser = createInput("اسم المستخدم", prefs.getString("user", "admin") ?: "admin", false)
        val etPass = createInput("كلمة المرور", prefs.getString("pass", "") ?: "", true)

        val btnConnect = Button(this)
        btnConnect.text = "اتصال وتحديث البيانات"
        btnConnect.setTextColor(Color.WHITE)
        btnConnect.background = styleBox("#059669", "#10B981")

        loginCard.addView(etIp)
        loginCard.addView(etUser)
        loginCard.addView(etPass)
        loginCard.addView(btnConnect)
        body.addView(loginCard)

        val page1 = LinearLayout(this)
        page1.orientation = LinearLayout.VERTICAL
        val page2 = LinearLayout(this)
        page2.orientation = LinearLayout.VERTICAL
        page2.visibility = View.GONE
        val page3 = LinearLayout(this)
        page3.orientation = LinearLayout.VERTICAL
        page3.visibility = View.GONE
        val page4 = LinearLayout(this)
        page4.orientation = LinearLayout.VERTICAL
        page4.visibility = View.GONE

        // --- صفحة 1: الإشارة ---
        val tvQuality = TextView(this)
        tvQuality.text = "جودة الإشارة: بانتظار الاتصال"
        tvQuality.setTextColor(Color.WHITE)
        tvQuality.background = styleBox("#0F172A")
        tvQuality.setPadding(24, 20, 24, 20)
        page1.addView(tvQuality)

        fun createCard(title: String): Pair<LinearLayout, TextView> {
            val box = LinearLayout(this)
            box.orientation = LinearLayout.VERTICAL
            box.background = styleBox("#0F172A")
            box.setPadding(24, 20, 24, 20)
            val lp = LinearLayout.LayoutParams(0, -2, 1f)
            lp.setMargins(6, 6, 6, 6)
            box.layoutParams = lp

            val lbl = TextView(this)
            lbl.text = title
            lbl.setTextColor(Color.parseColor("#94A3B8"))
            lbl.textSize = 11f

            val valTv = TextView(this)
            valTv.text = "-"
            valTv.setTextColor(Color.WHITE)
            valTv.textSize = 17f
            valTv.setTypeface(null, Typeface.BOLD)

            box.addView(lbl)
            box.addView(valTv)
            return Pair(box, valTv)
        }

        fun addTwoCards(v1: View, v2: View) {
            val row = LinearLayout(this)
            row.orientation = LinearLayout.HORIZONTAL
            row.addView(v1)
            row.addView(v2)
            page1.addView(row)
        }

        val cRsrp = createCard("RSRP القوة")
        val cSinr = createCard("SINR النقاء")
        addTwoCards(cRsrp.first, cSinr.first)

        val cRsrq = createCard("RSRQ الجودة")
        val cRssi = createCard("RSSI")
        addTwoCards(cRsrq.first, cRssi.first)

        val cBand = createCard("التردد (EARFCN)")
        val cBw = createCard("عرض النطاق (BW)")
        addTwoCards(cBand.first, cBw.first)

        val cPci = createCard("PCI القطاع")
        val cGci = createCard("GCI الخلية")
        addTwoCards(cPci.first, cGci.first)

        // --- صفحة 2: الترددات ---
        val bandCard = LinearLayout(this)
        bandCard.orientation = LinearLayout.VERTICAL
        bandCard.background = styleBox("#0F172A")
        bandCard.setPadding(24, 24, 24, 24)

        val bands = listOf("B1", "B3", "B7", "B8", "B20", "B28", "B38", "B40", "B41", "n78")
        val checks = mutableMapOf<String, CheckBox>()
        val rowB1 = LinearLayout(this)
        rowB1.orientation = LinearLayout.HORIZONTAL
        val rowB2 = LinearLayout(this)
        rowB2.orientation = LinearLayout.HORIZONTAL

        for (i in bands.indices) {
            val bName = bands[i]
            val cb = CheckBox(this)
            cb.text = bName
            cb.setTextColor(Color.WHITE)
            cb.textSize = 12f
            cb.layoutParams = LinearLayout.LayoutParams(0, -2, 1f)
            checks[bName] = cb
            if (i < 5) rowB1.addView(cb) else rowB2.addView(cb)
        }
        bandCard.addView(rowB1)
        bandCard.addView(rowB2)

        val btnPreset5G = Button(this)
        btnPreset5G.text = "دمج 5G السريع (B3 + B7 + n78)"
        btnPreset5G.setTextColor(Color.WHITE)
        btnPreset5G.background = styleBox("#1E293B", "#334155")
        btnPreset5G.setOnClickListener {
            checks.values.forEach { it.isChecked = false }
            checks["B3"]?.isChecked = true
            checks["B7"]?.isChecked = true
            checks["n78"]?.isChecked = true
        }

        val btnPreset4G = Button(this)
        btnPreset4G.text = "دمج 4G+ السريع (B1 + B3 + B7)"
        btnPreset4G.setTextColor(Color.WHITE)
        btnPreset4G.background = styleBox("#1E293B", "#334155")
        btnPreset4G.setOnClickListener {
            checks.values.forEach { it.isChecked = false }
            checks["B1"]?.isChecked = true
            checks["B3"]?.isChecked = true
            checks["B7"]?.isChecked = true
        }

        val btnApplyBands = Button(this)
        btnApplyBands.text = "فك قفل الترددات وتطبيق الاختيار"
        btnApplyBands.setTextColor(Color.WHITE)
        btnApplyBands.background = styleBox("#0284C7", "#38BDF8")

        bandCard.addView(btnPreset5G)
        bandCard.addView(btnPreset4G)
        bandCard.addView(btnApplyBands)
        page2.addView(bandCard)

               // --- صفحة 3: الأجهزة ---
        val btnDev = Button(this)
        btnDev.text = "🔄 تحديث قائمة الأجهزة المتصلة"
        btnDev.setTextColor(Color.WHITE)
        btnDev.background = styleBox("#0284C7", "#38BDF8")

        val btnWifi = Button(this)
        btnWifi.text = "📶 فتح إعدادات الواي فاي"
        btnWifi.setTextColor(Color.WHITE)
        btnWifi.background = styleBox("#4F46E5", "#6366F1")

        val tvDev = TextView(this)
        tvDev.text = "اضغط على تحديث لعرض الأجهزة المتصلة..."
        tvDev.setTextColor(Color.WHITE)
        tvDev.background = styleBox("#0F172A")
        tvDev.setPadding(24, 24, 24, 24)

        page3.addView(btnDev)
        page3.addView(btnWifi)
         page3.addView(tvDev)

        val tvSpeed = TextView(this)

