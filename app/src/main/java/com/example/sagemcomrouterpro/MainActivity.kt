package com.example.sagemcomrouterpro

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {
    private val bg = Color.rgb(5, 12, 28)
    private val panel = Color.rgb(13, 27, 53)
    private val cyan = Color.rgb(0, 204, 255)
    private val muted = Color.rgb(151, 174, 207)

    private fun shape(color: Int, stroke: Int = Color.rgb(31, 67, 111), radius: Float = 22f): GradientDrawable =
        GradientDrawable().apply { setColor(color); cornerRadius = radius; setStroke(1, stroke) }

    private fun text(value: String, size: Float, color: Int = Color.WHITE, bold: Boolean = false): TextView =
        TextView(this).apply {
            text = value; textSize = size; setTextColor(color)
            if (bold) setTypeface(typeface, Typeface.BOLD)
            textDirection = View.TEXT_DIRECTION_RTL
        }

    private fun card(): LinearLayout = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL; background = shape(panel); setPadding(20, 18, 20, 18)
        layoutParams = LinearLayout.LayoutParams(-1, -2).apply { setMargins(0, 0, 0, 14) }
    }

    private fun action(title: String, color: Int = Color.rgb(10, 104, 190)): Button = Button(this).apply {
        text = title; textSize = 13f; isAllCaps = false; setTextColor(Color.WHITE)
        background = shape(color, cyan, 16f)
        layoutParams = LinearLayout.LayoutParams(-1, -2).apply { setMargins(0, 8, 0, 8) }
    }

    private fun metric(title: String): Pair<LinearLayout, TextView> {
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; background = shape(Color.rgb(8, 20, 42)); setPadding(14, 14, 14, 14)
            layoutParams = LinearLayout.LayoutParams(0, -2, 1f).apply { setMargins(5, 5, 5, 5) }
        }
        box.addView(text(title, 11f, muted))
        val value = text("—", 20f, cyan, true)
        box.addView(value)
        return box to value
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.rgb(4, 10, 23)
        window.navigationBarColor = Color.rgb(4, 10, 23)
        val ui = AppUi(this)
        val prefs = getSharedPreferences("router_prefs", Context.MODE_PRIVATE)

        val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setBackgroundColor(bg) }
        val scroll = ScrollView(this)
        val body = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(18, 14, 18, 28) }
        scroll.addView(body)
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))

        val header = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; background = shape(Color.rgb(8, 23, 49), Color.rgb(0, 142, 220), 0f)
            setPadding(22, 24, 22, 22)
        }
        header.addView(text("SAGEMCOM  •  ROUTER PRO", 12f, cyan, true))
        val title = text("لوحة التحكم الذكية", 23f, Color.WHITE, true)
        title.setPadding(0, 7, 0, 5); header.addView(title)
        val tvStatus = text("● بانتظار الاتصال بالراوتر", 13f, Color.rgb(255, 195, 70))
        header.addView(tvStatus)
        body.addView(header)

        val login = card()
        login.addView(text("الاتصال بالراوتر", 17f, Color.WHITE, true))
        val etIp = ui.input("عنوان IP الراوتر", prefs.getString("ip", "192.168.1.1") ?: "192.168.1.1", false)
        val etUser = ui.input("اسم المستخدم", prefs.getString("user", "admin") ?: "admin", false)
        val etPass = ui.input("كلمة المرور", prefs.getString("pass", "") ?: "", true)
        val btnConnect = action("اتصال وبدء المراقبة", Color.rgb(0, 105, 175))
        login.addView(etIp); login.addView(etUser); login.addView(etPass); login.addView(btnConnect)
        body.addView(login)

        val nav = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; setPadding(0, 4, 0, 12) }
        val pages = (0..3).map { LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; visibility = if (it == 0) View.VISIBLE else View.GONE } }
        val names = listOf("الإشارة", "الترددات", "الأجهزة", "الأدوات")
        val tabs = names.map { name -> Button(this).apply {
            text = name; textSize = 11f; isAllCaps = false; setTextColor(Color.WHITE); background = shape(Color.rgb(17, 40, 76))
            layoutParams = LinearLayout.LayoutParams(0, 52, 1f).apply { setMargins(3, 0, 3, 0) }
        } }
        tabs.forEach { nav.addView(it) }; body.addView(nav)

        val p1 = pages[0]
        val quality = card(); quality.addView(text("مؤشرات الشبكة الخلوية", 16f, Color.WHITE, true))
        val cRsrp = metric("قوة الإشارة RSRP"); val cSinr = metric("نقاء الإشارة SINR")
        val cRsrq = metric("جودة الإشارة RSRQ"); val cRssi = metric("RSSI")
        val cBand = metric("القناة EARFCN"); val cBw = metric("عرض النطاق")
        val cPci = metric("PCI"); val cGci = metric("GCI")
        fun metricRow(a: Pair<LinearLayout, TextView>, b: Pair<LinearLayout, TextView>) = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; addView(a.first); addView(b.first) }
        quality.addView(metricRow(cRsrp, cSinr)); quality.addView(metricRow(cRsrq, cRssi)); quality.addView(metricRow(cBand, cBw)); quality.addView(metricRow(cPci, cGci))
        p1.addView(quality)

        val p2 = pages[1]
        val bandCard = card(); bandCard.addView(text("إدارة النطاقات والترددات", 17f, Color.WHITE, true))
        bandCard.addView(text("حدد النطاقات التي يدعمها الراوتر ومشغل الشبكة.", 12f, muted))
        val bands = listOf("B1", "B3", "B7", "B8", "B20", "B28", "B38", "B40", "B41", "n78")
        val checks = linkedMapOf<String, CheckBox>()
        bands.chunked(2).forEach { group ->
            val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
            group.forEach { band ->
                val cb = CheckBox(this).apply { text = band; textSize = 13f; setTextColor(Color.WHITE); buttonTintList = android.content.res.ColorStateList.valueOf(cyan); layoutParams = LinearLayout.LayoutParams(0, -2, 1f) }
                checks[band] = cb; row.addView(cb)
            }
            bandCard.addView(row)
        }
        val preset5 = action("إعداد مسبق 5G", Color.rgb(28, 62, 115))
        val preset4 = action("إعداد مسبق 4G+", Color.rgb(28, 62, 115))
        val apply = action("تطبيق اختيار الترددات", Color.rgb(0, 105, 175))
        preset5.setOnClickListener { checks.values.forEach { it.isChecked = false }; listOf("B3", "B7", "n78").forEach { checks[it]?.isChecked = true } }
        preset4.setOnClickListener { checks.values.forEach { it.isChecked = false }; listOf("B1", "B3", "B7").forEach { checks[it]?.isChecked = true } }
        bandCard.addView(preset5); bandCard.addView(preset4); bandCard.addView(apply); p2.addView(bandCard)

        val p3 = pages[2]
        val devCard = card(); devCard.addView(text("الأجهزة المتصلة", 17f, Color.WHITE, true))
        val devInfo = text("اضغط تحديث لقراءة الأجهزة من الراوتر.", 13f, muted); devCard.addView(devInfo)
        val btnDev = action("تحديث قائمة الأجهزة")
        val btnWifi = action("فتح إعدادات Wi-Fi", Color.rgb(58, 65, 155))
        devCard.addView(btnDev); devCard.addView(btnWifi); p3.addView(devCard)

        val p4 = pages[3]
        val tools = card(); tools.addView(text("أدوات الشبكة", 17f, Color.WHITE, true))
        val speed = text("سرعة الاختبار: —     Ping: —", 15f, cyan, true)
        val btnSpeed = action("اختبار السرعة وزمن الاستجابة", Color.rgb(0, 110, 105))
        val btnSms = action("قراءة رسائل SIM", Color.rgb(28, 62, 115))
        val sms = text("ستظهر الرسائل هنا.", 12f, muted)
        val btnReboot = action("فتح صفحة إعادة تشغيل الراوتر", Color.rgb(145, 35, 48))
        tools.addView(speed); tools.addView(btnSpeed); tools.addView(btnSms); tools.addView(sms); tools.addView(btnReboot); p4.addView(tools)

        pages.forEach { body.addView(it) }
        val webToggle = action("إظهار / إخفاء صفحة الراوتر", Color.rgb(28, 42, 69))
        val webBox = FrameLayout(this).apply { background = shape(Color.BLACK); visibility = View.GONE; layoutParams = LinearLayout.LayoutParams(-1, 850) }
        body.addView(webToggle); body.addView(webBox)
        setContentView(root)

        fun showPage(index: Int) {
            pages.forEachIndexed { i, page -> page.visibility = if (i == index) View.VISIBLE else View.GONE }
            tabs.forEachIndexed { i, tab -> tab.background = shape(if (i == index) Color.rgb(0, 105, 175) else Color.rgb(17, 40, 76), if (i == index) cyan else Color.rgb(31, 67, 111)) }
        }
        tabs.forEachIndexed { i, tab -> tab.setOnClickListener { showPage(i) } }
        showPage(0)

        val bot = RouterBot(this,
            onSignal = { j -> runOnUiThread {
                val rsrp = j.optString("RSRP", "-"); val sinr = j.optString("SINR", "-")
                cRsrp.second.text = "$rsrp dBm"; cSinr.second.text = "$sinr dB"
                cRsrq.second.text = "${j.optString("RSRQ", "-")} dB"; cRssi.second.text = "${j.optString("RSSI", "-")} dBm"
                cBand.second.text = j.optString("Connection Info", "-")
                cBw.second.text = "${j.optString("Bandwidth Dl", "-")} / ${j.optString("Bandwidth Ul", "-")} MHz"
                cPci.second.text = j.optString("PCI", "-"); cGci.second.text = j.optString("GCI", "-")
                tvStatus.text = "● ${j.optString("Service Provider", "متصل")}"; tvStatus.setTextColor(Color.rgb(40, 220, 145))
                login.visibility = View.GONE
            } },
            onTextResult = { value, isDevices -> runOnUiThread { if (isDevices) devInfo.text = value else sms.text = value } },
            onStatus = { msg, ok -> runOnUiThread { tvStatus.text = "● $msg"; tvStatus.setTextColor(if (ok) Color.rgb(40, 220, 145) else Color.rgb(255, 195, 70)) } }
        )
        webBox.addView(bot.web)
        btnConnect.setOnClickListener {
            val ip = etIp.text.toString().trim(); val user = etUser.text.toString().trim(); val pass = etPass.text.toString().trim()
            prefs.edit().putString("ip", ip).putString("user", user).putString("pass", pass).apply()
            bot.start(ip, user, pass)
        }
        apply.setOnClickListener { bot.setBands(checks.filterValues { it.isChecked }.keys.toList()); webBox.visibility = View.VISIBLE }
        btnDev.setOnClickListener { bot.loadDevices(etIp.text.toString().trim(), true) }
        btnWifi.setOnClickListener { bot.openUrl("http://${etIp.text.toString().trim()}/#/wifi"); webBox.visibility = View.VISIBLE }
        btnSms.setOnClickListener { bot.loadSms(etIp.text.toString().trim()) }
        btnReboot.setOnClickListener { bot.openUrl("http://${etIp.text.toString().trim()}/#/mybox/maintenance"); webBox.visibility = View.VISIBLE }
        webToggle.setOnClickListener { webBox.visibility = if (webBox.visibility == View.VISIBLE) View.GONE else View.VISIBLE }
        btnSpeed.setOnClickListener { speed.text = "جارٍ الاختبار..."; bot.runSpeedAndPing { s, p -> speed.text = "السرعة: $s     Ping: $p" } }
    }
}
