package com.example.sagemcomrouterpro

import android.content.Context
import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val ui = AppUi(this)
        val prefs = getSharedPreferences("router_prefs", Context.MODE_PRIVATE)

        val root = LinearLayout(this)
        root.orientation = LinearLayout.VERTICAL
        root.setBackgroundColor(Color.parseColor("#060913"))

        val header = LinearLayout(this)
        header.orientation = LinearLayout.VERTICAL
        header.setBackgroundColor(Color.parseColor("#0F172A"))
        header.setPadding(36, 40, 36, 20)
        val tvTitle = ui.label("Sagemcom F@st 5866T 5G Pro", "#FFFFFF", 20f, true)
        val tvStatus = ui.label("Status: Disconnected", "#38BDF8", 13f, false)
        header.addView(tvTitle)
        header.addView(tvStatus)
        root.addView(header)

        val tabBar = LinearLayout(this)
        tabBar.orientation = LinearLayout.HORIZONTAL
        tabBar.setBackgroundColor(Color.parseColor("#0F172A"))
        tabBar.setPadding(16, 0, 16, 16)
        val t1 = ui.tabBtn("Signal")
        val t2 = ui.tabBtn("Bands")
        val t3 = ui.tabBtn("Devices")
        val t4 = ui.tabBtn("Tools")
        tabBar.addView(t1); tabBar.addView(t2); tabBar.addView(t3); tabBar.addView(t4)
        root.addView(tabBar)

        val scroll = ScrollView(this)
        val body = LinearLayout(this)
        body.orientation = LinearLayout.VERTICAL
        body.setPadding(28, 20, 28, 44)
        scroll.addView(body)
        root.addView(scroll)

        val loginCard = LinearLayout(this)
        loginCard.orientation = LinearLayout.VERTICAL
        loginCard.background = ui.box("#0F172A")
        loginCard.setPadding(28, 24, 28, 24)
        val etIp = ui.input("Router IP", prefs.getString("ip", "192.168.1.1") ?: "192.168.1.1", false)
        val etUser = ui.input("Username", prefs.getString("user", "admin") ?: "admin", false)
        val etPass = ui.input("Password", prefs.getString("pass", "") ?: "", true)
        val btnConnect = ui.btn("Connect & Monitor", "#059669", "#10B981")
        loginCard.addView(etIp); loginCard.addView(etUser); loginCard.addView(etPass); loginCard.addView(btnConnect)
        body.addView(loginCard)

        val p1 = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        val p2 = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; visibility = View.GONE }
        val p3 = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; visibility = View.GONE }
        val p4 = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; visibility = View.GONE }

        val tvQuality = ui.cardBox("Signal Quality: Waiting...")
        val cRsrp = ui.metric("RSRP Power"); val cSinr = ui.metric("SINR Quality")
        val cRsrq = ui.metric("RSRQ"); val cRssi = ui.metric("RSSI")
        val cBand = ui.metric("Band EARFCN"); val cBw = ui.metric("Bandwidth")
        val cPci = ui.metric("PCI Cell"); val cGci = ui.metric("GCI ID")
        p1.addView(tvQuality)
        p1.addView(ui.rowOf(cRsrp.first, cSinr.first))
        p1.addView(ui.rowOf(cRsrq.first, cRssi.first))
        p1.addView(ui.rowOf(cBand.first, cBw.first))
        p1.addView(ui.rowOf(cPci.first, cGci.first))

        val bandCard = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; background = ui.box("#0F172A"); setPadding(24, 24, 24, 24) }
        val bands = listOf("B1", "B3", "B7", "B8", "B20", "B28", "B38", "B40", "B41", "n78")
        val checks = mutableMapOf<String, CheckBox>()
        val rowB1 = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        val rowB2 = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        for (i in bands.indices) {
            val cb = CheckBox(this).apply { text = bands[i]; setTextColor(Color.WHITE); textSize = 12f; layoutParams = LinearLayout.LayoutParams(0, -2, 1f) }
            checks[bands[i]] = cb
            if (i < 5) rowB1.addView(cb) else rowB2.addView(cb)
        }
        val btnP5G = ui.btn("Preset 5G (B3 + B7 + n78)", "#1E293B")
        btnP5G.setOnClickListener { checks.values.forEach { it.isChecked = false }; listOf("B3", "B7", "n78").forEach { checks[it]?.isChecked = true } }
        val btnP4G = ui.btn("Preset 4G+ (B1 + B3 + B7)", "#1E293B")
        btnP4G.setOnClickListener { checks.values.forEach { it.isChecked = false }; listOf("B1", "B3", "B7").forEach { checks[it]?.isChecked = true } }
        val btnApply = ui.btn("Unlock & Apply Bands", "#0284C7", "#38BDF8")
        bandCard.addView(rowB1); bandCard.addView(rowB2); bandCard.addView(btnP5G); bandCard.addView(btnP4G); bandCard.addView(btnApply)
        p2.addView(bandCard)

        val btnDev = ui.btn("Refresh Connected Devices", "#0284C7", "#38BDF8")
        val btnWifi = ui.btn("Open Wi-Fi Settings", "#4F46E5", "#6366F1")
        val tvDev = ui.cardBox("Press Refresh to load devices...")
        p3.addView(btnDev); p3.addView(btnWifi); p3.addView(tvDev)

        val tvSpeed = ui.cardBox("0.00 Mbps | Ping: - ms").apply { gravity = Gravity.CENTER; textSize = 18f }
        val btnSpeed = ui.btn("Run Speed & Ping Test", "#059669", "#10B981")
        val btnSms = ui.btn("Read SIM SMS Inbox", "#0284C7", "#38BDF8")
        val tvSms = ui.cardBox("SMS messages will appear here...")
        val btnReboot = ui.btn("Reboot Router", "#DC2626", "#EF4444")
        p4.addView(tvSpeed); p4.addView(btnSpeed); p4.addView(btnSms); p4.addView(tvSms); p4.addView(btnReboot)

        body.addView(p1); body.addView(p2); body.addView(p3); body.addView(p4)

        val btnWeb = ui.btn("Show / Hide Router Web Page", "#1E293B")
        val webBox = FrameLayout(this).apply { layoutParams = LinearLayout.LayoutParams(-1, 1000); visibility = View.GONE }
        body.addView(btnWeb); body.addView(webBox)
        setContentView(root)

        fun show(idx: Int) {
            p1.visibility = if (idx == 0) View.VISIBLE else View.GONE
            p2.visibility = if (idx == 1) View.VISIBLE else View.GONE
            p3.visibility = if (idx == 2) View.VISIBLE else View.GONE
            p4.visibility = if (idx == 3) View.VISIBLE else View.GONE
            t1.background = ui.box(if (idx == 0) "#0284C7" else "#1E293B")
            t2.background = ui.box(if (idx == 1) "#0284C7" else "#1E293B")
            t3.background = ui.box(if (idx == 2) "#0284C7" else "#1E293B")
            t4.background = ui.box(if (idx == 3) "#0284C7" else "#1E293B")
        }
        show(0)
        t1.setOnClickListener { show(0) }; t2.setOnClickListener { show(1) }; t3.setOnClickListener { show(2) }; t4.setOnClickListener { show(3) }

        val bot = RouterBot(
            context = this,
            onSignal = { j ->
                runOnUiThread {
                    val rsrp = j.optString("RSRP", "-"); val sinr = j.optString("SINR", "-")
                    val earfcn = j.optString("Connection Info", "-"); val prov = j.optString("Service Provider", "-")
                    cRsrp.second.text = "$rsrp dBm"; cRsrp.second.setTextColor(if ((rsrp.toIntOrNull() ?: -120) >= -95) Color.GREEN else Color.YELLOW)
                    cSinr.second.text = "$sinr dB"; cSinr.second.setTextColor(if ((sinr.toIntOrNull() ?: 0) >= 10) Color.GREEN else Color.YELLOW)
                    cRsrq.second.text = "${j.optString("RSRQ", "-")} dB"; cRssi.second.text = "${j.optString("RSSI", "-")} dBm"
                    cBand.second.text = earfcn; cBw.second.text = "${j.optString("Bandwidth Dl", "-")} / ${j.optString("Bandwidth Ul", "-")} MHz"
                    cPci.second.text = j.optString("PCI", "-"); cGci.second.text = j.optString("GCI", "-")
                    tvQuality.text = "Network: $prov | Signal Active"; tvStatus.text = "Connected ($prov)"; loginCard.visibility = View.GONE
                }
            },
            onTextResult = { txt, isDev -> runOnUiThread { if (isDev) tvDev.text = txt else tvSms.text = txt } },
            onStatus = { msg, ok -> runOnUiThread { tvStatus.text = msg; tvStatus.setTextColor(Color.parseColor(if (ok) "#10B981" else "#38BDF8")) } }
        )
        webBox.addView(bot.web)

        btnConnect.setOnClickListener {
            val ip = etIp.text.toString().trim(); val u = etUser.text.toString().trim(); val p = etPass.text.toString().trim()
            prefs.edit().putString("ip", ip).putString("user", u).putString("pass", p).apply(); bot.start(ip, u, p)
        }
        btnApply.setOnClickListener { bot.setBands(checks.filter { it.value.isChecked }.keys.toList()); webBox.visibility = View.VISIBLE }
        btnDev.setOnClickListener { bot.loadDevices(etIp.text.toString().trim(), true) }
        btnWifi.setOnClickListener { bot.openUrl("http://${etIp.text.toString().trim()}/#/wifi"); webBox.visibility = View.VISIBLE }
        btnSms.setOnClickListener { bot.loadSms(etIp.text.toString().trim()) }
        btnReboot.setOnClickListener { bot.openUrl("http://${etIp.text.toString().trim()}/#/mybox/maintenance"); webBox.visibility = View.VISIBLE }
        btnWeb.setOnClickListener { webBox.visibility = if (webBox.visibility == View.VISIBLE) View.GONE else View.VISIBLE }
        btnSpeed.setOnClickListener { tvSpeed.text = "Testing..."; bot.runSpeedAndPing { spd, png -> tvSpeed.text = "$spd | Ping: $png" } }
    }
}
