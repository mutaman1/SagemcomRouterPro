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

    private fun box(bg: String, stroke: String = "#1E293B"): GradientDrawable {
        val d = GradientDrawable()
        d.setColor(Color.parseColor(bg))
        d.cornerRadius = 20f
        d.setStroke(2, Color.parseColor(stroke))
        return d
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences("router_prefs", Context.MODE_PRIVATE)

        val root = LinearLayout(this)
        root.orientation = LinearLayout.VERTICAL
        root.setBackgroundColor(Color.parseColor("#060913"))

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
        tvStatus.text = "غير متصل بالراوتر"
        tvStatus.setTextColor(Color.parseColor("#38BDF8"))
        tvStatus.textSize = 13f

        header.addView(tvTitle)
        header.addView(tvStatus)
        root.addView(header)

        val tabBar = LinearLayout(this)
        tabBar.orientation = LinearLayout.HORIZONTAL
        tabBar.setBackgroundColor(Color.parseColor("#0F172A"))
        tabBar.setPadding(16, 0, 16, 16)

        fun tab(t: String): Button {
            val b = Button(this)
            b.text = t
            b.setTextColor(Color.WHITE)
            b.textSize = 11f
            b.isAllCaps = false
            b.background = box("#1E293B")
            val lp = LinearLayout.LayoutParams(0, 96, 1f)
            lp.setMargins(5, 0, 5, 0)
            b.layoutParams = lp
            return b
        }

        val t1 = tab("الإشارة")
        val t2 = tab("الترددات")
        val t3 = tab("الأجهزة")
        val t4 = tab("الأدوات")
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

        val loginCard = LinearLayout(this)
        loginCard.orientation = LinearLayout.VERTICAL
        loginCard.background = box("#0F172A")
        loginCard.setPadding(28, 24, 28, 24)
        val loginLp = LinearLayout.LayoutParams(-1, -2)
        loginLp.setMargins(0, 0, 0, 18)
        loginCard.layoutParams = loginLp

        fun inp(h: String, v: String, pass: Boolean): EditText {
            val et = EditText(this)
            et.hint = h
            et.setText(v)
            et.setTextColor(Color.WHITE)
            et.setHintTextColor(Color.parseColor("#64748B"))
            et.background = box("#1E293B", "#334155")
            et.setPadding(24, 18, 24, 18)
            val lp = LinearLayout.LayoutParams(-1, -2)
            lp.setMargins(0, 0, 0, 12)
            et.layoutParams = lp
            if (pass) et.inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
            return et
        }

        val etIp = inp("IP الراوتر", prefs.getString("ip", "192.168.1.1") ?: "192.168.1.1", false)
        val etUser = inp("اسم المستخدم", prefs.getString("user", "admin") ?: "admin", false)
        val etPass = inp("كلمة المرور", prefs.getString("pass", "") ?: "", true)

        val btnConnect = Button(this)
        btnConnect.text = "اتصال وتحديث البيانات"
        btnConnect.setTextColor(Color.WHITE)
        btnConnect.background = box("#059669", "#10B981")

        loginCard.addView(etIp)
        loginCard.addView(etUser)
        loginCard.addView(etPass)
        loginCard.addView(btnConnect)
        body.addView(loginCard)

        val p1 = LinearLayout(this)
        p1.orientation = LinearLayout.VERTICAL
        val p2 = LinearLayout(this)
        p2.orientation = LinearLayout.VERTICAL
        p2.visibility = View.GONE
        val p3 = LinearLayout(this)
        p3.orientation = LinearLayout.VERTICAL
        p3.visibility = View.GONE
        val p4 = LinearLayout(this)
        p4.orientation = LinearLayout.VERTICAL
        p4.visibility = View.GONE

        val tvQuality = TextView(this)
        tvQuality.text = "جودة الإشارة: بانتظار الاتصال"
        tvQuality.setTextColor(Color.WHITE)
        tvQuality.background = box("#0F172A")
        tvQuality.setPadding(24, 20, 24, 20)
        p1.addView(tvQuality)

        fun card(title: String): Pair<LinearLayout, TextView> {
            val b = LinearLayout(this)
            b.orientation = LinearLayout.VERTICAL
            b.background = box("#0F172A")
            b.setPadding(24, 20, 24, 20)
            val lp = LinearLayout.LayoutParams(0, -2, 1f)
            lp.setMargins(6, 6, 6, 6)
            b.layoutParams = lp

            val lbl = TextView(this)
            lbl.text = title
            lbl.setTextColor(Color.parseColor("#94A3B8"))
            lbl.textSize = 11f

            val valTv = TextView(this)
            valTv.text = "-"
            valTv.setTextColor(Color.WHITE)
            valTv.textSize = 17f
            valTv.setTypeface(null, Typeface.BOLD)

            b.addView(lbl)
            b.addView(valTv)
            return Pair(b, valTv)
        }

        fun row(v1: View, v2: View) {
            val r = LinearLayout(this)
            r.orientation = LinearLayout.HORIZONTAL
            r.addView(v1)
            r.addView(v2)
            p1.addView(r)
        }

        val cRsrp = card("RSRP القوة")
        val cSinr = card("SINR النقاء")
        row(cRsrp.first, cSinr.first)

        val cRsrq = card("RSRQ الجودة")
        val cRssi = card("RSSI")
        row(cRsrq.first, cRssi.first)

        val cBand = card("التردد EARFCN")
        val cBw = card("عرض النطاق BW")
        row(cBand.first, cBw.first)

        val cPci = card("PCI القطاع")
        val cGci = card("GCI الخلية")
        row(cPci.first, cGci.first)

        val bandCard = LinearLayout(this)
        bandCard.orientation = LinearLayout.VERTICAL
        bandCard.background = box("#0F172A")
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

        val btnP5G = Button(this)
        btnP5G.text = "دمج 5G السريع (B3+B7+n78)"
        btnP5G.setTextColor(Color.WHITE)
        btnP5G.background = box("#1E293B", "#334155")
        btnP5G.setOnClickListener {
            checks.values.forEach { it.isChecked = false }
            checks["B3"]?.isChecked = true
            checks["B7"]?.isChecked = true
            checks["n78"]?.isChecked = true
        }

        val btnP4G = Button(this)
        btnP4G.text = "دمج 4G+ السريع (B1+B3+B7)"
        btnP4G.setTextColor(Color.WHITE)
        btnP4G.background = box("#1E293B", "#334155")
        btnP4G.setOnClickListener {
            checks.values.forEach { it.isChecked = false }
            checks["B1"]?.isChecked = true
            checks["B3"]?.isChecked = true
            checks["B7"]?.isChecked = true
        }

        val btnApply = Button(this)
        btnApply.text = "فك قفل الترددات وتطبيق الاختيار"
        btnApply.setTextColor(Color.WHITE)
        btnApply.background = box("#0284C7", "#38BDF8")

        bandCard.addView(btnP5G)
        bandCard.addView(btnP4G)
        bandCard.addView(btnApply)
        p2.addView(bandCard)

        val btnDev = Button(this)
        btnDev.text = "تحديث قائمة الأجهزة"
        btnDev.setTextColor(Color.WHITE)
        btnDev.background = box("#0284C7", "#38BDF8")

        val btnWifi = Button(this)
        btnWifi.text = "فتح إعدادات الواي فاي"
        btnWifi.setTextColor(Color.WHITE)
        btnWifi.background = box("#4F46E5", "#6366F1")

        val tvDev = TextView(this)
        tvDev.text = "اضغط على تحديث لعرض الأجهزة..."
        tvDev.setTextColor(Color.WHITE)
        tvDev.background = box("#0F172A")
        tvDev.setPadding(24, 24, 24, 24)

        p3.addView(btnDev)
        p3.addView(btnWifi)
        p3.addView(tvDev)

        val tvSpeed = TextView(this)
        tvSpeed.text = "0.00 Mbps | Ping: - ms"
        tvSpeed.setTextColor(Color.parseColor("#10B981"))
        tvSpeed.textSize = 18f
        tvSpeed.gravity = Gravity.CENTER
        tvSpeed.background = box("#0F172A")
        tvSpeed.setPadding(24, 28, 24, 28)

        val btnSpeed = Button(this)
        btnSpeed.text = "فحص سرعة الإنترنت والبنج"
        btnSpeed.setTextColor(Color.WHITE)
        btnSpeed.background = box("#059669", "#10B981")

        val btnSms = Button(this)
        btnSms.text = "قراءة رسائل الشريحة SMS"
        btnSms.setTextColor(Color.WHITE)
        btnSms.background = box("#0284C7", "#38BDF8")
val tvSms = TextView(this)
        tvSms.text = "الرسائل الواردة ستظهر هنا..."
        tvSms.setTextColor(Color.WHITE)
                tvSms.setPadding(24, 24, 24, 24)

                val btnReboot = Button(this)
        btnReboot.text = "Reboot Router"
        btnReboot.setTextColor(Color.WHITE)
        btnReboot.background = styleBox("#DC2626", "#EF4444")
