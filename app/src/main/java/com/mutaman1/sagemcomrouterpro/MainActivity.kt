package com.mutaman1.sagemcomrouterpro

import android.annotation.SuppressLint
import android.app.Activity
import android.os.Bundle
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import android.graphics.Color
import android.view.ViewGroup

class MainActivity : Activity() {
    private lateinit var webView: WebView
    private val dashboardUrl = "file:///android_asset/index.html"
    private val routerHost = "192.168.1.1"

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.rgb(9, 15, 31)
        window.navigationBarColor = Color.rgb(9, 15, 31)
        window.decorView.systemUiVisibility = 0

        webView = WebView(this).apply {
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            setBackgroundColor(Color.rgb(9, 15, 31))
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.loadsImagesAutomatically = true
            settings.mixedContentMode = android.webkit.WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
            webChromeClient = WebChromeClient()
            webViewClient = object : WebViewClient() {
                override fun shouldOverrideUrlLoading(view: WebView, url: String): Boolean {
                    val host = android.net.Uri.parse(url).host ?: return true
                    return host != routerHost
                }
            }
            addJavascriptInterface(RouterBridge(), "RouterApp")
            loadUrl(dashboardUrl)
        }
        setContentView(webView)
    }

    inner class RouterBridge {
        @JavascriptInterface
        fun openRouter(address: String) {
            runOnUiThread {
                val clean = address.trim().removePrefix("http://").removePrefix("https://").trimEnd('/')
                if (clean != routerHost && clean != "192.168.1.1") {
                    Toast.makeText(this@MainActivity, "حالياً الاتصال مضبوط على 192.168.1.1", Toast.LENGTH_LONG).show()
                    return@runOnUiThread
                }
                webView.loadUrl("http://$routerHost/")
            }
        }

        @JavascriptInterface
        fun showDashboard() {
            runOnUiThread { webView.loadUrl(dashboardUrl) }
        }

        @JavascriptInterface
        fun readRouterInfo() {
            runOnUiThread {
                if (webView.url?.startsWith("http://$routerHost") != true &&
                    webView.url?.startsWith("https://$routerHost") != true) {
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
            webView.loadUrl(dashboardUrl)
        } else {
            super.onBackPressed()
        }
    }
}
