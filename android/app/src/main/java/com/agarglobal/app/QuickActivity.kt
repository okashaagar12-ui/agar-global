package com.agarglobal.app

import android.app.Activity
import android.os.Bundle
import android.view.ViewGroup
import android.webkit.WebView

/** The small pop-up opened by the widget's Edit button: result plus raw price, by-product price and volume. */
class QuickActivity : Activity() {
    private lateinit var web: WebView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        web = WebView(this)
        setContentView(web)
        val dm = resources.displayMetrics
        window.setLayout((dm.widthPixels * 0.92).toInt(), (dm.heightPixels * 0.72).toInt())
        setUpWebView(web, this)
        web.layoutParams?.let { it.width = ViewGroup.LayoutParams.MATCH_PARENT; it.height = ViewGroup.LayoutParams.MATCH_PARENT }
        web.loadUrl(costUrl(quick = true))
    }

    override fun onPause() { super.onPause(); CostWidget.refreshAll(this) }
}
