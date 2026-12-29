package com.drexuop.schoolwidget

import android.app.Activity
import android.os.Bundle
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.graphics.Color
import android.graphics.Typeface

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val scroll = ScrollView(this).apply { setBackgroundColor(Color.rgb(16,23,37)) }
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(22, 28, 22, 28)
        }
        fun label(text: String, size: Float, color: Int, bold: Boolean = false) {
            root.addView(TextView(this).apply {
                this.text = text; textSize = size; setTextColor(color)
                if (bold) setTypeface(null, Typeface.BOLD)
                setPadding(0, 7, 0, 7)
            })
        }
        label("МОЁ РАСПИСАНИЕ", 12f, Color.rgb(140,203,255), true)
        label("Уроки на неделю", 27f, Color.WHITE, true)
        Schedule.days.forEachIndexed { index, day ->
            label(day.uppercase(), 16f, Color.rgb(140,203,255), true)
            Schedule.data[index].forEachIndexed { i, lesson ->
                label("${i+1}. ${lesson.subject}", 16f, Color.WHITE, true)
                label("${lesson.start}–${lesson.end}  ·  Каб. ${lesson.room}  ·  ${lesson.teacher}",
                    12f, Color.rgb(177,194,216))
            }
        }
        scroll.addView(root)
        setContentView(scroll)
    }
}
