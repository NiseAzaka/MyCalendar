package com.example.mycalendar

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.provider.Settings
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
        val etDescription = findViewById<EditText>(R.id.etDescription)
        val timePicker = findViewById<TimePicker>(R.id.timePicker)
        val btnSave = findViewById<Button>(R.id.btnSave)

        timePicker.setIs24HourView(true)

        checkAlarmPermission() // Android 12+

        btnSave.setOnClickListener {
            val summary = etSummary.text.toString()
            val description = etDescription.text.toString()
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
                description = description,
                dtStart = eventTime
            )
            EventRepository.addEvent(newEvent)

            // 2. 设置提醒 (见第七步)
            setAlarm(newEvent)

            // 返回主页
            finish()
        }
    }

    private fun checkAlarmPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val alarmManager = getSystemService(Context.ALARM_SERVICE) as AlarmManager
            if (!alarmManager.canScheduleExactAlarms()) {
                Toast.makeText(this, "请授予应用设置闹钟的权限", Toast.LENGTH_LONG).show()
                // 跳转到系统设置页让用户授权
                val intent = Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM)
                startActivity(intent)
            }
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

        // 再次检查权限防止崩溃
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (alarmManager.canScheduleExactAlarms()) {
                alarmManager.setExact(AlarmManager.RTC_WAKEUP, event.dtStart, pendingIntent)
            } else {
                Toast.makeText(this, "无闹钟权限，提醒设置失败", Toast.LENGTH_SHORT).show()
            }
        } else {
            // Android 12 以下直接设置
            alarmManager.setExact(AlarmManager.RTC_WAKEUP, event.dtStart, pendingIntent)
        }
    }
}