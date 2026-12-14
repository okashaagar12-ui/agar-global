package com.agarglobal.app

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.webkit.JavascriptInterface
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient

const val APP_URL = "https://okashaagar12-ui.github.io/agar-global/"
const val PREFS = "agar_widget"

/** Called by the web page (see "ANDROID WIDGET BRIDGE" in index.html) whenever the cost result changes. */
class Bridge(private val ctx: Context) {
    @JavascriptInterface
    fun updateCost(json: String) {
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString("last", json).apply()
        CostWidget.refreshAll(ctx)
    }
}

@SuppressLint("SetJavaScriptEnabled")
fun setUpWebView(w: WebView, ctx: Context) {
    val s = w.settings
    s.javaScriptEnabled = true
    s.domStorageEnabled = true
    s.databaseEnabled = true
    s.cacheMode = WebSettings.LOAD_DEFAULT
    s.allowFileAccess = false
    s.mediaPlaybackRequiresUserGesture = true
    s.setSupportZoom(true)
    s.builtInZoomControls = true
    s.displayZoomControls = false
    s.loadWithOverviewMode = true
    s.useWideViewPort = true
    w.addJavascriptInterface(Bridge(ctx.applicationContext), "AgarAndroid")
    w.webViewClient = object : WebViewClient() {
        override fun shouldOverrideUrlLoading(view: WebView, req: WebResourceRequest): Boolean {
            val u = req.url
            val inside = u.host == "okashaagar12-ui.github.io" && (u.path ?: "").startsWith("/agar-global")
            if (inside) return false
            try { ctx.startActivity(Intent(Intent.ACTION_VIEW, u).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) } catch (_: Exception) {}
            return true
        }
    }
}

fun costUrl(quick: Boolean): String = APP_URL + "?app=cost" + if (quick) "&quick=1" else ""
fun Uri?.orApp(): String = this?.toString() ?: APP_URL
