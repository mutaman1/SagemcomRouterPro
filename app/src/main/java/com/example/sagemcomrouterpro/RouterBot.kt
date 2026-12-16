package com.example.sagemcomrouterpro

import android.annotation.SuppressLint
import android.content.Context
import android.os.Handler
import android.os.Looper
import android.webkit.WebView
import android.webkit.WebViewClient
import org.json.JSONArray
import org.json.JSONObject
import org.json.JSONTokener
import java.net.InetSocketAddress
import java.net.Socket
import java.net.URL

class RouterBot(
    context: Context,
    val onSignal: (JSONObject) -> Unit,
    val onTextResult: (String, Boolean) -> Unit,
    val onStatus: (String, Boolean) -> Unit
) {
    private val handler = Handler(Looper.getMainLooper())
    private var logged = false
    private var polling = false

    @SuppressLint("SetJavaScriptEnabled")
    val web = WebView(context).apply {
        settings.javaScriptEnabled = true
        settings.domStorageEnabled = true
        webViewClient = object : WebViewClient() {
            override fun onPageFinished(v: WebView?, u: String?) {
                if (!logged) onStatus("جاهز لتسجيل الدخول...", false)
            }
        }
    }

    private fun parseJs(raw: String?): String {
        if (raw == null || raw == "null") return ""
        return JSONTokener(raw).nextValue().toString()
    }

    fun start(ip: String, user: String, pass: String) {
        onStatus("جاري الاتصال بالراوتر...", false)
        web.loadUrl("http://$ip/#/")
        handler.postDelayed({
            val js = """
                (function(){
                    var inp = document.querySelectorAll('input');
                    var u = null, p = null;
                    for(var i=0;i<inp.length;i++){
                        if(inp[i].type==='text') u=inp[i];
                        if(inp[i].type==='password') p=inp[i];
                    }
                    if(u && p){
                        u.value='$user'; u.dispatchEvent(new Event('input',{bubbles:true}));
                        p.value='$pass'; p.dispatchEvent(new Event('input',{bubbles:true}));
                        var b = document.querySelector('button[type="submit"], button.btn-primary');
                        if(b) b.click();
                    }
                })();
            """.trimIndent()
            web.evaluateJavascript(js) {
                logged = true
                onStatus("تم الدخول، جاري سحب البيانات...", true)
                handler.postDelayed({
                    loadDevices(ip, false)
                    handler.postDelayed({ loadSignal(ip) }, 1500)
                }, 2500)
            }
        }, 2000)
    }

    fun loadDevices(ip: String, openPage: Boolean) {
        if (openPage) {
            polling = false
            web.loadUrl("http://$ip/#/")
        }
        handler.postDelayed({
            val js = """
                (function(){
                    var out = [];
                    var lines = document.body.innerText.split('\n').map(function(s){return s.trim();}).filter(Boolean);
                    for(var i=0;i<lines.length;i++){
                        if(lines[i].indexOf('MAC:')===0){
                            var n = i>0 ? lines[i-1] : 'جهاز متصل';
                            var m = lines[i].replace('MAC:','').trim();
                            var p = (i+1<lines.length && lines[i+1].indexOf('IP:')===0) ? lines[i+1].replace('IP:','').trim() : '-';
                            out.push('📱 ' + n + '\n    IP: ' + p + '   |   MAC: ' + m);
                        }
                    }
                    return out.length ? out.join('\n\n') : 'لا توجد أجهزة ظاهرة حالياً';
                })();
            """.trimIndent()
            web.evaluateJavascript(js) { res ->
                onTextResult(parseJs(res), true)
                onStatus("تم تحديث قائمة الأجهزة", true)
            }
        }, if (openPage) 2000 else 100)
    }

    fun loadSignal(ip: String) {
        web.loadUrl("http://$ip/#/internetConnectivity/mobileConfiguration")
        web.evaluateJavascript("""
            (function(){
                var el = document.querySelectorAll('*');
                for(var i=0;i<el.length;i++){
                    if(el[i].innerText && el[i].innerText.trim()==='Mobile Configuration'){ el[i].click(); break; }
                }
            })();
        """.trimIndent(), null)
        if (polling) return
        polling = true
        val task = object : Runnable {
            override fun run() {
                if (!polling) return
                val js = """
                    (function(){
                        var d = {};
                        var r = document.querySelectorAll('tr');
                        for(var i=0;i<r.length;i++){
                            var c = r[i].querySelectorAll('td,th');
                            if(c.length>=2) d[c[0].innerText.trim()] = c[1].innerText.trim();
                        }
                        return JSON.stringify(d);
                    })();
                """.trimIndent()
                web.evaluateJavascript(js) { raw ->
                    try { onSignal(JSONObject(parseJs(raw))) } catch (_: Exception) {}
                }
                handler.postDelayed(this, 3000)
            }
        }
        handler.post(task)
    }

    fun setBands(bands: List<String>) {
        val arr = JSONArray(bands).toString()
        val js = """
            (function(){
                document.querySelectorAll('[style*="none"],.hidden,.ng-hide').forEach(function(e){e.style.display='block';e.classList.remove('hidden','ng-hide');});
                document.querySelectorAll('[disabled]').forEach(function(e){e.removeAttribute('disabled');});
                var t = $arr;
                document.querySelectorAll('label,span,td').forEach(function(l){
                    var tx = l.innerText ? l.innerText.trim() : '';
                    if(t.indexOf(tx)!==-1){
                        var cb = l.querySelector('input[type="checkbox"]') || l.previousElementSibling;
                        if(cb && cb.type==='checkbox' && !cb.checked) cb.click();
                    }
                });
            })();
        """.trimIndent()
        web.evaluateJavascript(js, null)
        onStatus("تم فك القفل وتحديد: ${bands.joinToString(" + ")}", true)
    }

    fun loadSms(ip: String) {
        polling = false
        web.loadUrl("http://$ip/#/sms")
        handler.postDelayed({
            val js = """
                (function(){
                    var r = document.querySelectorAll('tr'), m = [];
                    for(var i=1;i<r.length;i++) m.push('✉️ ' + r[i].innerText.replace(/\n/g,' | '));
                    return m.length ? m.join('\n\n') : document.body.innerText.substring(0,500);
                })();
            """.trimIndent()
            web.evaluateJavascript(js) { res -> onTextResult(parseJs(res), false) }
        }, 2500)
    }

    fun openUrl(url: String) {
        polling = false
        web.loadUrl(url)
    }

    fun runSpeedAndPing(onResult: (String, String) -> Unit) {
        Thread {
            var pingText = "-"
            var speedText = "0.00 Mbps"
            try {
                val pStart = System.currentTimeMillis()
                Socket().use { s -> s.connect(InetSocketAddress("1.1.1.1", 53), 3000) }
                pingText = "${System.currentTimeMillis() - pStart} ms"
            } catch (_: Exception) { pingText = "غير متاح" }

            try {
                val start = System.currentTimeMillis()
                val conn = URL("https://cloudflare.com").openConnection()
                conn.connectTimeout = 8000
                conn.readTimeout = 8000
                val stream = conn.getInputStream()
                val buf = ByteArray(8192)
                var total = 0L
                while (true) {
                    val read = stream.read(buf)
                    if (read == -1) break
                    total += read
                }
                stream.close()
                val sec = (System.currentTimeMillis() - start) / 1000.0
                val mbps = if (sec > 0) (total * 8.0 / 1_000_000.0) / sec else 0.0
                speedText = String.format("%.2f Mbps", mbps)
            } catch (_: Exception) { speedText = "تعذر القياس" }

            handler.post { onResult(speedText, pingText) }
        }.start()
    }
}
