package com.studyguard.browser

import android.annotation.SuppressLint
import android.os.Bundle
import android.view.View
import android.view.WindowManager
import android.view.inputmethod.EditorInfo
import android.webkit.CookieManager
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.PopupMenu
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate

class MainActivity : AppCompatActivity() {
    private lateinit var webView: WebView
    private lateinit var statusText: TextView
    private lateinit var progressBar: ProgressBar
    private lateinit var pinButton: Button
    private lateinit var homePanel: LinearLayout
    private lateinit var searchInput: EditText
    private var pinned = false

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        webView = findViewById(R.id.webView)
        statusText = findViewById(R.id.statusText)
        progressBar = findViewById(R.id.progressBar)
        pinButton = findViewById(R.id.pinButton)
        homePanel = findViewById(R.id.homePanel)
        searchInput = findViewById(R.id.searchInput)

        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

        CookieManager.getInstance().apply {
            setAcceptCookie(true)
            setAcceptThirdPartyCookies(webView, true)
        }

        webView.settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            databaseEnabled = true
            loadsImagesAutomatically = true
            javaScriptCanOpenWindowsAutomatically = false
            setSupportMultipleWindows(false)
            allowFileAccess = false
            allowContentAccess = false
            mixedContentMode = android.webkit.WebSettings.MIXED_CONTENT_NEVER_ALLOW
            safeBrowsingEnabled = true
        }

        webView.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(
                view: WebView?,
                request: WebResourceRequest?
            ): Boolean = false

            override fun onPageFinished(view: WebView?, url: String?) {
                super.onPageFinished(view, url)
                statusText.text = url ?: "Страница загружена"
                homePanel.visibility = View.GONE
                webView.visibility = View.VISIBLE
                CookieManager.getInstance().flush()
            }

            override fun onReceivedError(
                view: WebView?, request: WebResourceRequest?, error: android.webkit.WebResourceError?
            ) {
                super.onReceivedError(view, request, error)
                if (request?.isForMainFrame == true) {
                    statusText.text = "Не удалось загрузить страницу. Проверь интернет и обнови её."
                }
            }
        }

        webView.webChromeClient = object : WebChromeClient() {
            override fun onProgressChanged(view: WebView?, newProgress: Int) {
                progressBar.progress = newProgress
                progressBar.visibility = if (newProgress in 1..99) View.VISIBLE else View.GONE
            }

            override fun onReceivedTitle(view: WebView?, title: String?) {
                if (!title.isNullOrBlank()) statusText.text = title
            }
        }

        findViewById<Button>(R.id.vseosvitaButton).setOnClickListener {
            openPage("https://vseosvita.ua/")
        }
        findViewById<Button>(R.id.naurokButton).setOnClickListener {
            openPage("https://naurok.com.ua/")
        }
        findViewById<Button>(R.id.searchButton).setOnClickListener { performSearch() }
        searchInput.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_GO || actionId == EditorInfo.IME_ACTION_SEARCH) {
                performSearch()
                true
            } else false
        }

        findViewById<Button>(R.id.tabCounterButton).setOnClickListener {
            showHome()
        }

        pinButton.setOnClickListener { showFirefoxMenu(it) }

        if (savedInstanceState != null && webView.restoreState(savedInstanceState) != null) {
            homePanel.visibility = View.GONE
            webView.visibility = View.VISIBLE
        } else {
            showHome()
        }
        enterImmersiveMode()
    }

    private fun showFirefoxMenu(anchor: View) {
        val popup = PopupMenu(this, anchor)
        popup.menu.add(0, 1, 0, "На главную")
        popup.menu.add(0, 2, 1, "Обновить страницу")
        popup.menu.add(0, 3, 2, if (pinned) "Открепить экран" else "Закрепить экран")
        popup.menu.add(0, 4, 3, "Светлая тема")
        popup.menu.add(0, 5, 4, "Тёмная тема")
        popup.menu.add(0, 6, 5, "Системная тема")

        popup.setOnMenuItemClickListener { item ->
            when (item.itemId) {
                1 -> showHome()
                2 -> if (webView.visibility == View.VISIBLE) webView.reload()
                3 -> togglePin()
                4 -> AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
                5 -> AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
                6 -> AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM)
            }
            true
        }
        popup.show()
    }

    private fun openPage(url: String) {
        homePanel.visibility = View.GONE
        webView.visibility = View.VISIBLE
        searchInput.setText(url)
        webView.loadUrl(url)
    }

    private fun performSearch() {
        val query = searchInput.text.toString().trim()
        if (query.isEmpty()) return
        val looksLikeUrl = query.contains(".") && !query.contains(" ")
        val url = if (looksLikeUrl) {
            if (query.startsWith("http://") || query.startsWith("https://")) query else "https://$query"
        } else {
            "https://www.google.com/search?q=" + java.net.URLEncoder.encode(query, "UTF-8")
        }
        openPage(url)
    }

    private fun showHome() {
        webView.stopLoading()
        webView.visibility = View.GONE
        homePanel.visibility = View.VISIBLE
        statusText.visibility = View.GONE
        searchInput.setText("")
    }

    private fun togglePin() {
        try {
            if (!pinned) {
                startLockTask()
                pinned = true
                Toast.makeText(this, "Режим закрепления запущен. Выход контролирует Android.", Toast.LENGTH_LONG).show()
            } else {
                stopLockTask()
                pinned = false
            }
        } catch (e: Exception) {
            Toast.makeText(this, "Не удалось включить закрепление на этом устройстве.", Toast.LENGTH_LONG).show()
        }
    }

    private fun enterImmersiveMode() {
        @Suppress("DEPRECATION")
        window.decorView.systemUiVisibility = (
            View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                or View.SYSTEM_UI_FLAG_FULLSCREEN
                or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                or View.SYSTEM_UI_FLAG_LAYOUT_STABLE
            )
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) {
            enterImmersiveMode()
        } else if (::statusText.isInitialized) {
            statusText.text = "Окно потеряло фокус. Если это было случайно, вернись в StudyGuard."
        }
    }

    @Deprecated("Deprecated in Android")
    override fun onBackPressed() {
        if (webView.visibility == View.VISIBLE && webView.canGoBack()) webView.goBack()
        else if (webView.visibility == View.VISIBLE) showHome()
        else Toast.makeText(this, "Выбери платформу или введи запрос.", Toast.LENGTH_SHORT).show()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        webView.saveState(outState)
        super.onSaveInstanceState(outState)
    }

    override fun onDestroy() {
        CookieManager.getInstance().flush()
        webView.destroy()
        super.onDestroy()
    }
}
