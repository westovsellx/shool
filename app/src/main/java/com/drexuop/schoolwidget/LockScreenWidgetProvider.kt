package com.drexuop.schoolwidget

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent

class LockScreenWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        ids.forEach { ScheduleWidgetProvider.updateOne(context, manager, it, R.layout.widget_schedule_lock) }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == ScheduleWidgetProvider.ACTION_REFRESH) {
            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(ComponentName(context, LockScreenWidgetProvider::class.java))
            ids.forEach { ScheduleWidgetProvider.updateOne(context, manager, it, R.layout.widget_schedule_lock) }
        }
    }
}