package com.mutaman1.sagemcomrouterpro

import android.annotation.SuppressLint
import android.app.Activity
import android.os.Bundle
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import android.webkit.WebResourceRequest
import android.widget.Toast
import android.graphics.Color
import android.view.ViewGroup
import org.json.JSONObject

class MainActivity : Activity() {
    private lateinit var webView: WebView
    private val dashboardUrl = "file:///android_asset/index.html"
    private val routerHost = "192.168.1.1"
    @Volatile private var routerUsername: String = "admin"
    @Volatile private var routerPassword: String = ""

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.rgb(9, 15, 31)
        window.navigationBarColor = Color.rgb(9, 15, 31)
        window.decorView.systemUiVisibility = 0
        webView = WebView(this).apply {
            layoutParams = ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
            setBackgroundColor(Color.rgb(9, 15, 31))
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.loadsImagesAutomatically = true
            settings.mixedContentMode = android.webkit.WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
            webChromeClient = WebChromeClient()
            webViewClient = object : WebViewClient() {
                override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
                    return request.url.host != routerHost
                }
                @Deprecated("Deprecated in Android")
                override fun shouldOverrideUrlLoading(view: WebView, url: String): Boolean {
                    return android.net.Uri.parse(url).host != routerHost
                }
                override fun onPageFinished(view: WebView, url: String) {
                    super.onPageFinished(view, url)
                    if (android.net.Uri.parse(url).host == routerHost && routerPassword.isNotEmpty()) {
                        val user = JSONObject.quote(routerUsername)
                        val pass = JSONObject.quote(routerPassword)
                        val script = "(function(){var u=document.querySelector('input:not([type=password]):not([type=hidden])');var p=document.querySelector('input[type=password]');if(u){u.value=$user;u.dispatchEvent(new Event('input',{bubbles:true}));u.dispatchEvent(new Event('change',{bubbles:true}));}if(p){p.value=$pass;p.dispatchEvent(new Event('input',{bubbles:true}));p.dispatchEvent(new Event('change',{bubbles:true}));}})();"
                        view.evaluateJavascript(script, null)
                    }
                }
            }
            addJavascriptInterface(RouterBridge(), "RouterApp")
            loadUrl(dashboardUrl)
        }
        setContentView(webView)
    }

    inner class RouterBridge {
        @JavascriptInterface
        fun openRouter(address: String, username: String, password: String) {
            runOnUiThread {
                val clean = address.trim().removePrefix("http://").removePrefix("https://").trimEnd('/')
                if (clean != routerHost) {
                    Toast.makeText(this@MainActivity, "عنوان الراوتر المسموح حالياً هو 192.168.1.1", Toast.LENGTH_LONG).show()
                    return@runOnUiThread
                }
                if (username.isBlank() || password.isBlank()) {
                    Toast.makeText(this@MainActivity, "أدخل اسم المستخدم وكلمة المرور", Toast.LENGTH_SHORT).show()
                    return@runOnUiThread
                }
                routerUsername = username
                routerPassword = password
                webView.loadUrl("http://$routerHost/")
            }
        }
        @JavascriptInterface
        fun showDashboard() { runOnUiThread { webView.loadUrl(dashboardUrl) } }
        @JavascriptInterface
        fun readRouterInfo() {
            runOnUiThread {
                if (webView.url?.startsWith("http://$routerHost") != true && webView.url?.startsWith("https://$routerHost") != true) {
                    Toast.makeText(this@MainActivity, "سجّل الدخول إلى الراوتر أولاً", Toast.LENGTH_SHORT).show()
                    return@runOnUiThread
                }
                webView.evaluateJavascript("(document.body && document.body.innerText) || ''") { encodedText ->
                    webView.evaluateJavascript("window.receiveRouterText($encodedText)", null)
                }
            }
        }
    }

    @Deprecated("Deprecated in Android")
    override fun onBackPressed() {
        if (::webView.isInitialized && webView.url != dashboardUrl) {
            routerPassword = ""
            webView.loadUrl(dashboardUrl)
        } else super.onBackPressed()
    }
    override fun onDestroy() { routerPassword = ""; super.onDestroy() }
}