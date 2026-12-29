package com.drexuop.schoolwidget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter

class ScheduleWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        ids.forEach { updateOne(context, manager, it) }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == ACTION_REFRESH) {
            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(ComponentName(context, ScheduleWidgetProvider::class.java))
            ids.forEach { updateOne(context, manager, it) }
        }
    }

    companion object {
        const val ACTION_REFRESH = "com.drexuop.schoolwidget.REFRESH"
        private val fmt = DateTimeFormatter.ofPattern("HH:mm")

        fun updateOne(context: Context, manager: AppWidgetManager, id: Int, layoutId: Int = R.layout.widget_schedule) {
            val views = RemoteViews(context.packageName, layoutId)
            val dow = LocalDate.now().dayOfWeek.value
            if (dow !in 1..6) {
                views.setTextViewText(R.id.day_title, "ВОСКРЕСЕНЬЕ")
                views.setTextViewText(R.id.lesson_count, "Выходной")
                views.setTextViewText(R.id.next_label, "ОТДЫХАЙ!")
                views.setTextViewText(R.id.lesson_name, "Уроков сегодня нет")
                views.setTextViewText(R.id.lesson_meta, "Хорошего выходного ☀")
                views.setTextViewText(R.id.secondary_line, "Следующее расписание — понедельник")
            } else {
                val lessons = Schedule.data[dow - 1]
                val now = LocalTime.now()
                val active = lessons.indexOfFirst {
                    now >= LocalTime.parse(it.start, fmt) && now < LocalTime.parse(it.end, fmt)
                }
                val next = lessons.indexOfFirst { now < LocalTime.parse(it.start, fmt) }
                val focus = if (active >= 0) active else next
                views.setTextViewText(R.id.day_title, Schedule.days[dow - 1].uppercase())
                views.setTextViewText(R.id.lesson_count, "${lessons.size} уроков")
                if (focus < 0) {
                    views.setTextViewText(R.id.next_label, "ЗАНЯТИЯ ЗАКОНЧИЛИСЬ")
                    views.setTextViewText(R.id.lesson_name, "Можно отдыхать!")
                    views.setTextViewText(R.id.lesson_meta, "Все уроки на сегодня завершены")
                    views.setTextViewText(R.id.secondary_line, "Завтра: ${if (dow == 6) "Понедельник" else Schedule.days[dow]}")
                } else {
                    val l = lessons[focus]
                    views.setTextViewText(R.id.next_label, if (active >= 0) "СЕЙЧАС ИДЁТ УРОК" else "СЛЕДУЮЩИЙ УРОК")
                    views.setTextViewText(R.id.lesson_name, l.subject)
                    views.setTextViewText(R.id.lesson_meta, "${l.start}–${l.end} · Каб. ${l.room}")
                    val later = lessons.getOrNull(focus + 1)
                    views.setTextViewText(R.id.secondary_line,
                        if (later != null) "Далее: ${later.subject} · ${later.start}" else "Последний урок на сегодня")
                }
            }
            val open = PendingIntent.getActivity(context, 0, Intent(context, MainActivity::class.java),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
            views.setOnClickPendingIntent(R.id.widget_root, open)
            manager.updateAppWidget(id, views)
        }
    }
}
