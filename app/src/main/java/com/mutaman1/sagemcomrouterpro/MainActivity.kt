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
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import org.json.JSONObject
import org.json.JSONArray
import java.util.LinkedHashSet

class MainActivity : Activity() {
    private lateinit var webView: WebView
    private lateinit var routerWebView: WebView
    private val dashboardUrl = "file:///android_asset/index.html"
    private val routerHost = "192.168.1.1"
    @Volatile private var routerUsername: String = "admin"
    @Volatile private var routerPassword: String = ""
    @Volatile private var loginCheckInProgress: Boolean = false
    @Volatile private var loginSubmissionTriggered: Boolean = false
    @Volatile private var routerConnectionStarted: Boolean = false
    private val observedRouterRequests = java.util.Collections.synchronizedSet(LinkedHashSet<String>())

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.rgb(9, 15, 31)
        window.navigationBarColor = Color.rgb(9, 15, 31)
        window.decorView.systemUiVisibility = 0

        val root = FrameLayout(this)

        // The visible WebView always hosts the app dashboard.
        webView = WebView(this).apply {
            layoutParams = FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            setBackgroundColor(Color.rgb(9, 15, 31))
            isClickable = true
            isFocusable = true
            isFocusableInTouchMode = true
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.loadsImagesAutomatically = true
            webChromeClient = WebChromeClient()
            webViewClient = WebViewClient()
            addJavascriptInterface(RouterBridge(), "RouterApp")
            loadUrl(dashboardUrl)
        }
        root.addView(webView)
        webView.requestFocus()

        // Router login/session runs in a separate, nearly invisible WebView.
        // This prevents navigation to 192.168.1.1 from replacing the dashboard.
        routerWebView = WebView(this).apply {
            layoutParams = FrameLayout.LayoutParams(1, 1)
            visibility = View.INVISIBLE
            isClickable = false
            isFocusable = false
            isFocusableInTouchMode = false
            alpha = 0f
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.loadsImagesAutomatically = true
            settings.mixedContentMode = android.webkit.WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
            webChromeClient = WebChromeClient()
            webViewClient = object : WebViewClient() {
                override fun shouldInterceptRequest(view: WebView, request: WebResourceRequest): android.webkit.WebResourceResponse? {
                    if (request.url.host == routerHost) {
                        // Store method and path only; never collect query strings, headers, cookies, or bodies.
                        val path = request.url.encodedPath.orEmpty().ifBlank { "/" }
                        observedRouterRequests.add(request.method + " " + path.take(180))
                        if (observedRouterRequests.size > 100) {
                            synchronized(observedRouterRequests) {
                                while (observedRouterRequests.size > 100) observedRouterRequests.remove(observedRouterRequests.first())
                            }
                        }
                    }
                    return super.shouldInterceptRequest(view, request)
                }

                override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
                    val host = request.url.host
                    return host != routerHost
                }

                @Deprecated("Deprecated in Android")
                override fun shouldOverrideUrlLoading(view: WebView, url: String): Boolean {
                    return android.net.Uri.parse(url).host != routerHost
                }

                override fun onReceivedError(view: WebView, request: WebResourceRequest, error: android.webkit.WebResourceError) {
                    super.onReceivedError(view, request, error)
                    if (request.isForMainFrame && request.url.host == routerHost) {
                        setConnectionFailure("تعذر تحميل صفحة الراوتر: ${error.description}")
                    }
                }

                override fun onReceivedHttpError(view: WebView, request: WebResourceRequest, response: android.webkit.WebResourceResponse) {
                    super.onReceivedHttpError(view, request, response)
                    if (request.isForMainFrame && request.url.host == routerHost) {
                        webView.evaluateJavascript(
                            "window.setConnectionStatus && window.setConnectionStatus('رد الراوتر برمز HTTP ${response.statusCode}')",
                            null
                        )
                    }
                }

                override fun onPageFinished(view: WebView, url: String) {
                    super.onPageFinished(view, url)
                    if (android.net.Uri.parse(url).host != routerHost) return

                    // After the one allowed submission, inspect the result without ever resubmitting.
                    if (loginSubmissionTriggered) {
                        view.evaluateJavascript(
                            """
                            (function() {
                              var body = (document.body && document.body.innerText) || '';
                              if (/too many requests|for security reason/i.test(body)) return 'blocked';
                              if (document.querySelector('input[type=password]')) return 'login_form';
                              return 'loaded';
                            })();
                            """.trimIndent()
                        ) { result ->
                            when (result) {
                                "\"blocked\"" -> RouterBridge().onLoginBlocked()
                                "\"login_form\"" -> setConnectionFailure("الراوتر لم يقبل تسجيل الدخول أو ما زال يعرض صفحة الدخول. تحقق من بيانات الدخول ثم أعد المحاولة بعد التأكد من عدم وجود حظر مؤقت.")
                                "\"loaded\"" -> {
                                    routerPassword = ""
                                    webView.evaluateJavascript(
                                        "window.setConnectionStatus && window.setConnectionStatus('تم تحميل صفحة الراوتر؛ اضغط قراءة بيانات الراوتر')",
                                        null
                                    )
                                }
                            }
                        }
                        return
                    }
                    if (routerPassword.isEmpty() || loginCheckInProgress) return

                    // First inspect the page. Never submit again after a submission or a rate-limit warning.
                    loginCheckInProgress = true
                    view.evaluateJavascript(
                        """
                        (function() {
                          var body = (document.body && document.body.innerText) || '';
                          if (/too many requests|for security reason/i.test(body)) return 'blocked';
                          return document.querySelector('input[type=password]') ? 'ready' : 'no_form';
                        })();
                        """.trimIndent()
                    ) { result ->
                        loginCheckInProgress = false
                        when (result) {
                            "\"blocked\"" -> {
                                routerPassword = ""
                                webView.evaluateJavascript(
                                    "window.setConnectionStatus && window.setConnectionStatus('حظر مؤقت من الراوتر؛ أوقفنا المحاولة')",
                                    null
                                )
                            }
                            "\"no_form\"" -> {
                                routerPassword = ""
                                webView.evaluateJavascript(
                                    "window.setConnectionStatus && window.setConnectionStatus('تم فتح صفحة الراوتر لكن لم يظهر نموذج تسجيل الدخول؛ جرّب قراءة البيانات')",
                                    null
                                )
                            }
                            "\"ready\"" -> {
                                if (loginSubmissionTriggered || routerPassword.isEmpty()) return@evaluateJavascript
                                loginSubmissionTriggered = true
                                val user = JSONObject.quote(routerUsername)
                                val pass = JSONObject.quote(routerPassword)
                                val submitScript = """
                                    (function() {
                                      var u = document.querySelector('input:not([type=password]):not([type=hidden])');
                                      var p = document.querySelector('input[type=password]');
                                      if (!p) return;
                                      if (u) {
                                        u.value = $user;
                                        u.dispatchEvent(new Event('input', {bubbles:true}));
                                        u.dispatchEvent(new Event('change', {bubbles:true}));
                                      }
                                      p.value = $pass;
                                      p.dispatchEvent(new Event('input', {bubbles:true}));
                                      p.dispatchEvent(new Event('change', {bubbles:true}));
                                      var form = p.form || (u ? u.form : null);
                                      if (form) {
                                        var submit = form.querySelector('button[type=submit],input[type=submit],button:not([type])');
                                        if (submit) submit.click();
                                        else if (form.requestSubmit) form.requestSubmit();
                                        else form.submit();
                                      }
                                    })();
                                """.trimIndent()
                                view.evaluateJavascript(submitScript, null)
                            }
                        }
                    }
                }
            }
        }
        root.addView(routerWebView)
        setContentView(root)
    }

    private fun setConnectionFailure(message: String) {
        routerPassword = ""
        loginCheckInProgress = false
        loginSubmissionTriggered = false
        routerConnectionStarted = false
        runOnUiThread {
            webView.evaluateJavascript("window.setConnectionStatus && window.setConnectionStatus(" + JSONObject.quote(message) + ")", null)
        }
    }

    inner class RouterBridge {
        @JavascriptInterface
        fun getObservedRouterRequests(): String {
            val snapshot = synchronized(observedRouterRequests) { observedRouterRequests.toList() }
            return JSONArray(snapshot).toString()
        }

        @JavascriptInterface
        fun onLoginBlocked() {
            runOnUiThread {
                routerPassword = ""
                loginCheckInProgress = false
                loginSubmissionTriggered = false
                routerConnectionStarted = false
                webView.evaluateJavascript(
                    "window.setConnectionStatus && window.setConnectionStatus('حظر مؤقت من الراوتر؛ أوقفنا المحاولة')",
                    null
                )
                Toast.makeText(this@MainActivity, "الراوتر أوقف تسجيل الدخول مؤقتاً. لا تحاول مجدداً الآن.", Toast.LENGTH_LONG).show()
            }
        }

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
                if (routerConnectionStarted || loginCheckInProgress || loginSubmissionTriggered) {
                    Toast.makeText(this@MainActivity, "محاولة الاتصال السابقة ما زالت قائمة. لن نرسل طلب تسجيل دخول مكرراً.", Toast.LENGTH_LONG).show()
                    return@runOnUiThread
                }
                routerConnectionStarted = true
                synchronized(observedRouterRequests) { observedRouterRequests.clear() }
                routerUsername = username
                routerPassword = password
                loginCheckInProgress = false
                webView.evaluateJavascript("window.setConnectionStatus && window.setConnectionStatus('جارٍ الاتصال بالراوتر')", null)
                routerWebView.loadUrl("http://$routerHost/")
            }
        }

        @JavascriptInterface
        fun showDashboard() {
            runOnUiThread {
                routerPassword = ""
                loginCheckInProgress = false
                loginSubmissionTriggered = false
                routerConnectionStarted = false
                routerWebView.loadUrl("about:blank")
                webView.loadUrl(dashboardUrl)
            }
        }

        @JavascriptInterface
        fun readRouterInfo() {
            runOnUiThread {
                val currentUrl = routerWebView.url.orEmpty()
                if (!currentUrl.startsWith("http://$routerHost") && !currentUrl.startsWith("https://$routerHost")) {
                    Toast.makeText(this@MainActivity, "اتصل بالراوتر أولاً", Toast.LENGTH_SHORT).show()
                    return@runOnUiThread
                }
                routerWebView.evaluateJavascript("!!document.querySelector('input[type=password]')") { loginRequired ->
                    if (loginRequired == "true") {
                        webView.evaluateJavascript(
                            "window.setConnectionStatus && window.setConnectionStatus('تسجيل الدخول غير مؤكد؛ راجع بيانات الدخول أو رسالة الراوتر')",
                            null
                        )
                        Toast.makeText(this@MainActivity, "لم يكتمل تسجيل الدخول إلى الراوتر بعد.", Toast.LENGTH_SHORT).show()
                    } else {
                        routerWebView.evaluateJavascript("(document.body && document.body.innerText) || ''") { encodedText ->
                            webView.evaluateJavascript("window.receiveRouterText($encodedText)", null)
                        }
                    }
                }
            }
        }
    }

    @Deprecated("Deprecated in Android")
    override fun onBackPressed() {
        if (::webView.isInitialized && webView.url != dashboardUrl) {
            webView.loadUrl(dashboardUrl)
        } else {
            routerPassword = ""
            super.onBackPressed()
        }
    }

    override fun onDestroy() {
        routerPassword = ""
        if (::routerWebView.isInitialized) routerWebView.destroy()
        if (::webView.isInitialized) webView.destroy()
        super.onDestroy()
    }
}