package com.example.multibrowser

import android.annotation.SuppressLint
import android.os.Bundle
import android.view.inputmethod.EditorInfo
import android.webkit.CookieManager
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebStorage
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity

data class DevicePreset(val name: String, val userAgent: String)

class MainActivity : AppCompatActivity() {

    private lateinit var webView: WebView
    private lateinit var urlInput: EditText
    private lateinit var activeProfileText: TextView

    private val presets = listOf(
        DevicePreset(
            "Samsung Galaxy S24 Ultra",
            "Mozilla/5.0 (Linux; Android 14; SM-S928B) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.6778.140 Mobile Safari/537.36"
        ),
        DevicePreset(
            "Google Pixel 9",
            "Mozilla/5.0 (Linux; Android 15; Pixel 9) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.6778.142 Mobile Safari/537.36"
        ),
        DevicePreset(
            "Xiaomi 14",
            "Mozilla/5.0 (Linux; Android 14; 23127PN0CG) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/130.0.6723.112 Mobile Safari/537.36"
        ),
        DevicePreset(
            "OnePlus 12",
            "Mozilla/5.0 (Linux; Android 14; CPH2581) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/130.0.6723.98 Mobile Safari/537.36"
        ),
        DevicePreset(
            "Oppo Reno 12 Pro",
            "Mozilla/5.0 (Linux; Android 14; CPH2629) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/129.0.6668.92 Mobile Safari/537.36"
        ),
        DevicePreset(
            "Desktop Chrome (Windows)",
            "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36"
        )
    )

    private var currentPresetIndex = 0

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        webView = findViewById(R.id.webView)
        urlInput = findViewById(R.id.urlInput)
        activeProfileText = findViewById(R.id.activeProfileText)

        webView.settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            databaseEnabled = true
            useWideViewPort = true
            loadWithOverviewMode = true
            builtInZoomControls = true
            displayZoomControls = false
            cacheMode = WebSettings.LOAD_DEFAULT
        }

        webView.webChromeClient = WebChromeClient()
        webView.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(
                view: WebView?,
                request: WebResourceRequest?
            ): Boolean {
                return false
            }

            override fun onPageFinished(view: WebView?, url: String?) {
                super.onPageFinished(view, url)
                url?.let { urlInput.setText(it) }
            }
        }

        applyPreset(0, reload = false)
        loadUrl("https://www.google.com")

        findViewById<Button>(R.id.btnGo).setOnClickListener {
            loadUrl(urlInput.text.toString())
        }

        urlInput.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_GO) {
                loadUrl(urlInput.text.toString())
                true
            } else {
                false
            }
        }

        findViewById<Button>(R.id.btnProfiles).setOnClickListener { showProfilePicker() }
        findViewById<TextView>(R.id.btnClearData).setOnClickListener { clearSessionData() }
        findViewById<Button>(R.id.btnBack).setOnClickListener { if (webView.canGoBack()) webView.goBack() }
        findViewById<Button>(R.id.btnForward).setOnClickListener { if (webView.canGoForward()) webView.goForward() }
        findViewById<Button>(R.id.btnReload).setOnClickListener { webView.reload() }
    }

    private fun applyPreset(index: Int, reload: Boolean = true) {
        currentPresetIndex = index
        val preset = presets[index]
        webView.settings.userAgentString = preset.userAgent
        activeProfileText.text = "Active: ${preset.name}"
        if (reload) webView.reload()
    }

    private fun showProfilePicker() {
        val names = presets.map { it.name }.toTypedArray()
        AlertDialog.Builder(this)
            .setTitle("Choose Device Preset")
            .setSingleChoiceItems(names, currentPresetIndex) { dialog, which ->
                applyPreset(which, reload = true)
                Toast.makeText(this, "Switched to ${presets[which].name}", Toast.LENGTH_SHORT).show()
                dialog.dismiss()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun clearSessionData() {
        CookieManager.getInstance().removeAllCookies(null)
        CookieManager.getInstance().flush()
        WebStorage.getInstance().deleteAllData()
        webView.clearCache(true)
        webView.clearHistory()
        Toast.makeText(this, "Session cookies & cache cleared", Toast.LENGTH_SHORT).show()
        webView.reload()
    }

    private fun loadUrl(raw: String) {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) return
        val target = when {
            trimmed.startsWith("http://") || trimmed.startsWith("https://") -> trimmed
            trimmed.contains(".") && !trimmed.contains(" ") -> "https://$trimmed"
            else -> "https://www.google.com/search?q=$trimmed"
        }
        webView.loadUrl(target)
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        if (webView.canGoBack()) {
            webView.goBack()
        } else {
            super.onBackPressed()
        }
    }
}
