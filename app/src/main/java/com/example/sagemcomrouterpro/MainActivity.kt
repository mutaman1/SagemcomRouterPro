package com.example.sagemcomrouterpro

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.text.InputType
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences("router_prefs", Context.MODE_PRIVATE)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#0F172A"))
        }

        val tvStatus = TextView(this).apply {
            text = "Sagemcom 5866T Pro - غير متصل"
            setTextColor(Color.parseColor("#38BDF8"))
            setBackgroundColor(Color.parseColor("#1E293B"))
            setPadding(32, 32, 32, 24)
            textSize = 16f
            setTypeface(null, Typeface.BOLD)
        }
        root.addView(tvStatus)

        val tabBar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setBackgroundColor(Color.parseColor("#1E293B"))
            setPadding(16, 0, 16, 16)
        }
        fun tabBtn(t: String) = Button(this).apply {
            text = t; setTextColor(Color.WHITE); textSize = 12f
            layoutParams = LinearLayout.LayoutParams(0, 100, 1f).apply { setMargins(6, 0, 6, 0) }
        }
        val bTab1 = tabBtn("الإشارة والتردد")
        val bTab2 = tabBtn("الأجهزة والواي فاي")
        val bTab3 = tabBtn("الرسائل والأدوات")
        tabBar.addView(bTab1); tabBar.addView(bTab2); tabBar.addView(bTab3)
        root.addView(tabBar)

        val scroll = ScrollView(this)
        val body = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(28, 20, 28, 40) }
        scroll.addView(body); root.addView(scroll)

        val p1 = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        val p2 = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; visibility = View.GONE }
        val p3 = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; visibility = View.GONE }

        fun input(h: String, v: String, pass: Boolean = false) = EditText(this).apply {
            hint = h; setText(v); setTextColor(Color.WHITE); setHintTextColor(Color.GRAY)
            if (pass) inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
        }
        val etIp = input("IP الراوتر", prefs.getString("ip", "192.168.1.1") ?: "192.168.1.1")
        val etUser = input("المستخدم", prefs.getString("user", "admin") ?: "admin")
        val etPass = input("كلمة المرور", prefs.getString("pass", "") ?: "", true)
        val btnGo = Button(this).apply { text = "اتصال وتحديث"; setBackgroundColor(Color.parseColor("#10B981")); setTextColor(Color.WHITE) }
        p1.addView(etIp); p1.addView(etUser); p1.addView(etPass); p1.addView(btnGo)

        val tvSignalInfo = TextView(this).apply {
            text = "قراءات الإشارة ستظهر هنا..."
            setTextColor(Color.WHITE); setBackgroundColor(Color.parseColor("#1E293B"))
            setPadding(28, 28, 28, 28); textSize = 15f
        }
        p1.addView(tvSignalInfo)

        val bands = listOf("B1", "B3", "B7", "B8", "B20", "B28", "B38", "B40", "B41", "n78")
        val checks = mutableMapOf<String, CheckBox>()
        val row1 = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        val row2 = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        bands.forEachIndexed { i, b ->
            val cb = CheckBox(this).apply { text = b; setTextColor(Color.WHITE); textSize = 11f; layoutParams = LinearLayout.LayoutParams(0, -2, 1f) }
            checks[b] = cb
            if (i < 5) row1.addView(cb) else row2.addView(cb)
        }
        val btnBands = Button(this).apply { text = "فك القفل وتطبيق الترددات"; setBackgroundColor(Color.parseColor("#0284C7")); setTextColor(Color.WHITE) }
        p1.addView(row1); p1.addView(row2); p1.addView(btnBands)

        val btnDev = Button(this).apply { text = "تحديث الأجهزة المتصلة"; setBackgroundColor(Color.parseColor("#0284C7")); setTextColor(Color.WHITE) }
        val btnWifi = Button(this).apply { text = "إعدادات الواي فاي"; setBackgroundColor(Color.parseColor("#4F46E5")); setTextColor(Color.WHITE) }
        val tvDev = TextView(this).apply { text = "الأجهزة ستظهر هنا..."; setTextColor(Color.WHITE); setBackgroundColor(Color.parseColor("#1E293B")); setPadding(24, 24, 24, 24) }
        p2.addView(btnDev); p2.addView(btnWifi); p2.addView(tvDev)

        val btnSms = Button(this).apply { text = "قراءة الرسائل (SMS)"; setBackgroundColor(Color.parseColor("#0284C7")); setTextColor(Color.WHITE) }
        val tvSms = TextView(this).apply { text = "الرسائل ستظهر هنا..."; setTextColor(Color.WHITE); setBackgroundColor(Color.parseColor("#1E293B")); setPadding(24, 24, 24, 24) }
        val btnReboot = Button(this).apply { text = "إعادة تشغيل الراوتر"; setBackgroundColor(Color.parseColor("#DC2626")); setTextColor(Color.WHITE) }
        p3.addView(btnSms); p3.addView(tvSms); p3.addView(btnReboot)

        body.addView(p1); body.addView(p2); body.addView(p3)

        val btnWeb = Button(this).apply { text = "إظهار / إخفاء متصفح الراوتر"; setBackgroundColor(Color.parseColor("#334155")); setTextColor(Color.WHITE) }
        val webBox = FrameLayout(this).apply { layoutParams = LinearLayout.LayoutParams(-1, 1000); visibility = View.GONE }
        body.addView(btnWeb); body.addView(webBox)
        setContentView(root)

        fun showTab(i: Int) {
            p1.visibility = if (i == 0) View.VISIBLE else View.GONE
            p2.visibility = if (i == 1) View.VISIBLE else View.GONE
            p3.visibility = if (i == 2) View.VISIBLE else View.GONE
        }
        bTab1.setOnClickListener { showTab(0) }
        bTab2.setOnClickListener { showTab(1) }
        bTab3.setOnClickListener { showTab(2) }

        val bot = RouterBot(
            context = this,
            onSignal = { j ->
                runOnUiThread {
                    val earfcn = j.optString("Connection Info", "-")
                    tvSignalInfo.text = """
                        المزود: ${j.optString("Service Provider", "-")}
                        RSRP: ${j.optString("RSRP", "-")} dBm  |  SINR: ${j.optString("SINR", "-")} dB
                        RSRQ: ${j.optString("RSRQ", "-")} dB   |  RSSI: ${j.optString("RSSI", "-")} dBm
                        التردد (EARFCN): $earfcn
                        عرض النطاق: ${j.optString("Bandwidth Dl", "-")} / ${j.optString("Bandwidth Ul", "-")} MHz
                        PCI: ${j.optString("PCI", "-")}  |  GCI: ${j.optString("GCI", "-")}
                    """.trimIndent()
                }
            },
            onTextResult = { txt, isDev -> runOnUiThread { if (isDev) tvDev.text = txt else tvSms.text = txt } },
            onStatus = { msg -> runOnUiThread { tvStatus.text = "Sagemcom 5866T - $msg" } }
        )
        webBox.addView(bot.web)

        btnGo.setOnClickListener {
            val ip = etIp.text.toString().trim()
            val u = etUser.text.toString().trim()
            val p = etPass.text.toString().trim()
            prefs.edit().putString("ip", ip).putString("user", u).putString("pass", p).apply()
            bot.start(ip, u, p)
        }
        btnBands.setOnClickListener {
            bot.setBands(checks.filter { it.value.isChecked }.keys.toList())
            webBox.visibility = View.VISIBLE
        }
        btnDev.setOnClickListener { bot.loadDevices(etIp.text.toString().trim(), true) }
        btnWifi.setOnClickListener { bot.openUrl("http://${etIp.text.toString().trim()}/#/wifi"); webBox.visibility = View.VISIBLE }
        btnSms.setOnClickListener { bot.loadSms(etIp.text.toString().trim()) }
        btnReboot.setOnClickListener { bot.openUrl("http://${etIp.text.toString().trim()}/#/mybox/maintenance"); webBox.visibility = View.VISIBLE }
        btnWeb.setOnClickListener { webBox.visibility = if (webBox.visibility == View.VISIBLE) View.GONE else View.VISIBLE }
    }
}
