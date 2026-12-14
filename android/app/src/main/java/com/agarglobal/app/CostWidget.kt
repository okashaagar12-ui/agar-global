package com.agarglobal.app

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Home-screen widget: shows the last cost result and opens the quick pop-up to change it. */
class CostWidget : AppWidgetProvider() {
    override fun onUpdate(ctx: Context, mgr: AppWidgetManager, ids: IntArray) {
        ids.forEach { mgr.updateAppWidget(it, build(ctx)) }
    }

    companion object {
        fun refreshAll(ctx: Context) {
            val mgr = AppWidgetManager.getInstance(ctx)
            val ids = mgr.getAppWidgetIds(ComponentName(ctx, CostWidget::class.java))
            if (ids.isNotEmpty()) ids.forEach { mgr.updateAppWidget(it, build(ctx)) }
        }

        private fun build(ctx: Context): RemoteViews {
            val v = RemoteViews(ctx.packageName, R.layout.widget_cost)
            val raw = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString("last", null)
            if (raw != null) {
                try {
                    val j = JSONObject(raw)
                    v.setTextViewText(R.id.w_label, "Agar Cost · " + j.optString("label", "Final cost"))
                    v.setTextViewText(R.id.w_cost, j.optString("cost", "—"))
                    v.setTextViewText(R.id.w_unit, j.optString("unit", "PKR per kg"))
                    v.setTextViewText(R.id.w_line, "Recovery " + j.optString("recovery") + "  ·  Raw " + j.optString("raw") +
                        "  ·  By-product " + j.optString("byPrice") + " × " + j.optString("volume") + "%")
                    val at = j.optLong("at", 0)
                    if (at > 0) v.setTextViewText(R.id.w_time, "Updated " + SimpleDateFormat("d MMM, HH:mm", Locale.US).format(Date(at)))
                } catch (_: Exception) { }
            }
            val flags = PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            val quick = Intent(ctx, QuickActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
            v.setOnClickPendingIntent(R.id.w_edit, PendingIntent.getActivity(ctx, 1, quick, flags))
            val open = Intent(ctx, MainActivity::class.java).putExtra("url", costUrl(quick = false)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            v.setOnClickPendingIntent(R.id.w_root, PendingIntent.getActivity(ctx, 2, open, flags))
            return v
        }
    }
}
