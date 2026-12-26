package com.guruprasad.mngexpense.data.widget

import android.content.Context
import com.guruprasad.mngexpense.data.analytics.Analytics
import com.guruprasad.mngexpense.data.analytics.AppEvent
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver

/** Registers [TodayWidget] with the launcher (declared in AndroidManifest.xml). */
class TodayWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = TodayWidget()

    /** The first one was placed on the home screen (not called again for a second, or after a restart). */
    override fun onEnabled(context: Context) {
        super.onEnabled(context)
        Analytics.log(AppEvent.WIDGET_ADDED)
    }
}
