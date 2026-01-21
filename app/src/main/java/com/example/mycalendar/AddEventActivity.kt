package com.example.mycalendar

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TimePicker
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import java.util.Calendar

class AddEventActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_event) // 请确保创建了对应的 XML

        // 获取传递过来的选中日期
        val selectedDate = intent.getLongExtra("SELECTED_DATE", System.currentTimeMillis())

        val etSummary = findViewById<EditText>(R.id.etSummary)
        val timePicker = findViewById<TimePicker>(R.id.timePicker)
        val btnSave = findViewById<Button>(R.id.btnSave)

        timePicker.setIs24HourView(true)

        btnSave.setOnClickListener {
            val summary = etSummary.text.toString()
            if (summary.isBlank()) {
                Toast.makeText(this, "请输入标题", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // 组合日期和时间
            val calendar = Calendar.getInstance()
            calendar.timeInMillis = selectedDate
            calendar.set(Calendar.HOUR_OF_DAY, timePicker.hour)
            calendar.set(Calendar.MINUTE, timePicker.minute)
            calendar.set(Calendar.SECOND, 0)

            val eventTime = calendar.timeInMillis

            // 1. 创建并保存事件
            val newEvent = CalendarEvent(
                summary = summary,
                dtStart = eventTime
            )
            EventRepository.addEvent(newEvent)

            // 2. 设置提醒 (见第七步)
            setAlarm(newEvent)

            // 返回主页
            finish()
        }
    }

    // 设置系统闹钟提醒
    private fun setAlarm(event: CalendarEvent) {
        val alarmManager = getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(this, AlarmReceiver::class.java).apply {
            putExtra("EVENT_TITLE", event.summary)
        }
        // 使用 event.id 的哈希值作为请求码，确保唯一性
        val pendingIntent = PendingIntent.getBroadcast(
            this,
            event.id.hashCode(),
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        // 精确设置闹钟
        try {
            alarmManager.setExact(AlarmManager.RTC_WAKEUP, event.dtStart, pendingIntent)
        } catch (e: SecurityException) {
            // Android 12+ 需要申请精确闹钟权限，此处略过权限检查逻辑简化代码
            Toast.makeText(this, "需要设置闹钟权限", Toast.LENGTH_SHORT).show()
        }
    }
}