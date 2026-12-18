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
    @Volatile private var loginBlockedUntilMs: Long = 0L
    @Volatile private var loginConfirmed: Boolean = false
    private var loginTimeoutRunnable: Runnable? = null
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
            addJavascriptInterface(RouterBridge(), "RouterApp")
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
                        if (response.statusCode == 429) {
                            RouterBridge().onLoginBlocked()
                        } else {
                            webView.evaluateJavascript(
                                "window.setConnectionStatus && window.setConnectionStatus('رد الراوتر برمز HTTP ${response.statusCode}')",
                                null
                            )
                        }
                    }
                }

                override fun onPageFinished(view: WebView, url: String) {
                    super.onPageFinished(view, url)
                    if (android.net.Uri.parse(url).host != routerHost) return
                    installApiResponseMonitor(view)
                    monitorApiResponsesDuringStartup(view, 0)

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

                    // The router loads its login form asynchronously from /views/login.html.
                    // Wait for that view to be inserted before inspecting or submitting credentials.
                    if (!loginCheckInProgress) {
                        loginCheckInProgress = true
                        waitForLoginForm()
                    }
                }
            }
        }
        root.addView(routerWebView)
        setContentView(root)
    }

    private fun installApiResponseMonitor(view: WebView) {
        view.evaluateJavascript(
            """
            (function() {
              if (window.__routerApiMonitorInstalled) return;
              window.__routerApiMonitorInstalled = true;
              function report(url, status) {
                try {
                  var path = new URL(url, location.href).pathname;
                  if (path.indexOf('/api/v1/') === 0) {
                    if (window.RouterApp && window.RouterApp.onRouterApiResponse) {
                      window.RouterApp.onRouterApiResponse(path, Number(status) || 0);
                    }
                  }
                } catch (e) {}
              }
              var originalOpen = XMLHttpRequest.prototype.open;
              XMLHttpRequest.prototype.open = function(method, url) {
                this.__routerApiUrl = url;
                return originalOpen.apply(this, arguments);
              };
              var originalSend = XMLHttpRequest.prototype.send;
              XMLHttpRequest.prototype.send = function() {
                this.addEventListener('loadend', function() {
                  if (this.__routerApiUrl) report(this.__routerApiUrl, this.status);
                });
                return originalSend.apply(this, arguments);
              };
              if (window.fetch) {
                var originalFetch = window.fetch;
                window.fetch = function() {
                  var requestUrl = arguments[0] && arguments[0].url ? arguments[0].url : arguments[0];
                  return originalFetch.apply(this, arguments).then(function(response) {
                    report(requestUrl, response.status);
                    return response;
                  });
                };
              }
            })();
            """.trimIndent(),
            null
        )
    }

    private fun monitorApiResponsesDuringStartup(view: WebView, attempt: Int) {
        if (attempt >= 20 || view.url?.startsWith("http://$routerHost") != true) return
        view.postDelayed({
            if (view.url?.startsWith("http://$routerHost") == true) {
                installApiResponseMonitor(view)
                monitorApiResponsesDuringStartup(view, attempt + 1)
            }
        }, 250)
    }

    private fun waitForLoginForm(attempt: Int = 0) {
        routerWebView.evaluateJavascript(
            """
            (function() {
              var body = (document.body && document.body.innerText) || '';
              if (/too many requests|for security reason/i.test(body)) return 'blocked';
              return document.querySelector('input[type=password]') ? 'ready' : 'waiting';
            })();
            """.trimIndent()
        ) { result ->
            when (result) {
                "\"blocked\"" -> {
                    loginCheckInProgress = false
                    RouterBridge().onLoginBlocked()
                }
                "\"ready\"" -> {
                    loginCheckInProgress = false
                    submitRouterLogin()
                }
                else -> {
                    if (attempt < 40 && !routerPassword.isEmpty() && !loginSubmissionTriggered) {
                        routerWebView.postDelayed({ waitForLoginForm(attempt + 1) }, 300)
                    } else {
                        setConnectionFailure("لم تظهر صفحة تسجيل الدخول بعد تحميل واجهة الراوتر. أعد المحاولة لاحقاً.")
                    }
                }
            }
        }
    }

    private fun submitRouterLogin() {
        if (loginSubmissionTriggered || routerPassword.isEmpty()) return
        loginSubmissionTriggered = true
        val user = JSONObject.quote(routerUsername)
        val pass = JSONObject.quote(routerPassword)
        val submitScript = """
            (function() {
              var p = document.querySelector('input[type=password]');
              if (!p) return 'missing_password';
              var form = p.form;
              var u = form
                ? form.querySelector('input:not([type=password]):not([type=hidden])')
                : document.querySelector('input:not([type=password]):not([type=hidden])');
              if (u) {
                u.value = $user;
                u.dispatchEvent(new Event('input', {bubbles:true}));
                u.dispatchEvent(new Event('change', {bubbles:true}));
              }
              p.value = $pass;
              p.dispatchEvent(new Event('input', {bubbles:true}));
              p.dispatchEvent(new Event('change', {bubbles:true}));
              if (form) {
                var submit = form.querySelector('button[type=submit],input[type=submit],button:not([type])');
                if (submit) submit.click();
                else if (form.requestSubmit) form.requestSubmit();
                else form.submit();
                return 'submitted';
              }
              var button = document.querySelector('button[type=submit],input[type=submit]');
              if (button) { button.click(); return 'submitted'; }
              return 'no_submit_control';
            })();
        """.trimIndent()
        routerWebView.evaluateJavascript(submitScript) { result ->
            if (result == "\"missing_password\"" || result == "\"no_submit_control\"") {
                setConnectionFailure("ظهرت صفحة الدخول لكن تعذر تحديد زر تسجيل الدخول. لم نكرر إرسال البيانات.")
            } else {
                startLoginConfirmationTimeout()
            }
        }
    }

    private fun startLoginConfirmationTimeout() {
        loginTimeoutRunnable?.let { routerWebView.removeCallbacks(it) }
        val timeout = Runnable {
            if (!loginConfirmed && android.os.SystemClock.elapsedRealtime() >= loginBlockedUntilMs) {
                routerPassword = ""
                loginCheckInProgress = false
                loginSubmissionTriggered = false
                routerConnectionStarted = false
                webView.evaluateJavascript(
                    "window.setConnectionStatus && window.setConnectionStatus('انتهت مهلة الاتصال: لم يؤكد الراوتر نجاح تسجيل الدخول. لم نكرر الطلب.')",
                    null
                )
            }
        }
        loginTimeoutRunnable = timeout
        routerWebView.postDelayed(timeout, 20000)
    }

    private fun setConnectionFailure(message: String) {
        routerPassword = ""
        loginCheckInProgress = false
        loginSubmissionTriggered = false
        routerConnectionStarted = false
        loginConfirmed = false
        loginTimeoutRunnable?.let { if (::routerWebView.isInitialized) routerWebView.removeCallbacks(it) }
        loginTimeoutRunnable = null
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
        fun onRouterApiResponse(path: String, status: Int) {
            runOnUiThread {
                if (path == "/api/v1/login" && status in 200..299) {
                    webView.evaluateJavascript(
                        "window.setConnectionStatus && window.setConnectionStatus('تم إرسال طلب الدخول؛ جارٍ التحقق من الحساب')",
                        null
                    )
                }
                if (status == 429) {
                    onLoginBlocked()
                    return@runOnUiThread
                }
                if (path == "/api/v1/get_user" && status in 200..299) {
                    loginConfirmed = true
                    loginTimeoutRunnable?.let { routerWebView.removeCallbacks(it) }
                    loginTimeoutRunnable = null
                    routerPassword = ""
                    loginCheckInProgress = false
                    loginSubmissionTriggered = false
                    routerConnectionStarted = true
                    webView.evaluateJavascript(
                        "window.setConnectionStatus && window.setConnectionStatus('متصل بالراوتر')",
                        null
                    )
                    Toast.makeText(this@MainActivity, "تم الاتصال بالراوتر بنجاح", Toast.LENGTH_SHORT).show()
                } else if ((path == "/api/v1/login" || path == "/api/v1/login-params" || path == "/api/v1/get_user") && status in 400..599) {
                    setConnectionFailure("رفض الراوتر طلب الاتصال (HTTP $status). أوقفنا المحاولة التلقائية.")
                }
            }
        }

        @JavascriptInterface
        fun onLoginBlocked() {
            runOnUiThread {
                routerPassword = ""
                loginCheckInProgress = false
                loginSubmissionTriggered = false
                routerConnectionStarted = false
                loginBlockedUntilMs = android.os.SystemClock.elapsedRealtime() + 60000
                loginTimeoutRunnable?.let { routerWebView.removeCallbacks(it) }
                loginTimeoutRunnable = null
                webView.evaluateJavascript(
                    "window.setConnectionStatus && window.setConnectionStatus('حظر مؤقت (HTTP 429)؛ انتظر دقيقة قبل إعادة المحاولة')",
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
                if (android.os.SystemClock.elapsedRealtime() < loginBlockedUntilMs) {
                    Toast.makeText(this@MainActivity, "الراوتر فرض حظراً مؤقتاً. انتظر دقيقة قبل إعادة المحاولة.", Toast.LENGTH_LONG).show()
                    return@runOnUiThread
                }
                if (routerConnectionStarted || loginCheckInProgress || loginSubmissionTriggered) {
                    Toast.makeText(this@MainActivity, "محاولة الاتصال السابقة ما زالت قائمة. لن نرسل طلب تسجيل دخول مكرراً.", Toast.LENGTH_LONG).show()
                    return@runOnUiThread
                }
                routerConnectionStarted = true
                loginConfirmed = false
                loginTimeoutRunnable?.let { routerWebView.removeCallbacks(it) }
                loginTimeoutRunnable = null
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
                loginConfirmed = false
                loginTimeoutRunnable?.let { routerWebView.removeCallbacks(it) }
                loginTimeoutRunnable = null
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
        loginTimeoutRunnable?.let { if (::routerWebView.isInitialized) routerWebView.removeCallbacks(it) }
        if (::routerWebView.isInitialized) routerWebView.destroy()
        if (::webView.isInitialized) webView.destroy()
        super.onDestroy()
    }
}