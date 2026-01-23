package com.example.mycalendar

import android.app.AlarmManager
import android.app.DatePickerDialog // 导入日期选择对话框
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.TimePicker
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class AddEventActivity : AppCompatActivity() {

    private var eventId: String? = null // 用于判断是编辑还是新建


    private val currentCalendar = Calendar.getInstance() // 用于临时存储用户选择的日期
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_event) // 请确保创建了对应的 XML

        // 获取传递过来的选中日期
        val selectedDate = intent.getLongExtra("SELECTED_DATE", System.currentTimeMillis())

        val etSummary = findViewById<EditText>(R.id.etSummary)
        val etDescription = findViewById<EditText>(R.id.etDescription)
        val btnSelectDate = findViewById<Button>(R.id.btnSelectDate) // 获取日期按钮
        val timePicker = findViewById<TimePicker>(R.id.timePicker)
        val btnSave = findViewById<Button>(R.id.btnSave)
        val btnDelete = findViewById<Button>(R.id.btnDelete)
        timePicker.setIs24HourView(true)

        checkAlarmPermission() // Android 12+

        // 1. 初始化数据
        if (intent.hasExtra("EVENT_ID")) {
            // --- 编辑模式 ---
            eventId = intent.getStringExtra("EVENT_ID")
            etSummary.setText(intent.getStringExtra("EVENT_SUMMARY"))
            etDescription.setText(intent.getStringExtra("EVENT_DESC"))

            // 恢复原有时间
            val originalTime = intent.getLongExtra("EVENT_TIME", System.currentTimeMillis())
            currentCalendar.timeInMillis = originalTime

            btnSave.text = "更新日程"
            btnDelete.text = "删除日程"
            btnDelete.visibility = View.VISIBLE
        } else {
            // --- 新建模式 ---
            val selectedDate = intent.getLongExtra("SELECTED_DATE", System.currentTimeMillis())
            currentCalendar.timeInMillis = selectedDate

            btnSave.text = "保存日程"
            btnDelete.visibility = View.GONE
        }

        // 2. 初始化 UI 显示
        updateDateButtonLabel(btnSelectDate) // 显示当前日期
        timePicker.hour = currentCalendar.get(Calendar.HOUR_OF_DAY)
        timePicker.minute = currentCalendar.get(Calendar.MINUTE)

        // 3. 日期按钮点击事件
        btnSelectDate.setOnClickListener {
            val datePickerDialog = DatePickerDialog(
                this,
                { _, year, month, dayOfMonth ->
                    // 用户选完日期后，更新 currentCalendar
                    currentCalendar.set(Calendar.YEAR, year)
                    currentCalendar.set(Calendar.MONTH, month)
                    currentCalendar.set(Calendar.DAY_OF_MONTH, dayOfMonth)
                    // 更新按钮文字
                    updateDateButtonLabel(btnSelectDate)
                },
                currentCalendar.get(Calendar.YEAR),
                currentCalendar.get(Calendar.MONTH),
                currentCalendar.get(Calendar.DAY_OF_MONTH)
            )
            datePickerDialog.show()
        }

        // 4. 保存逻辑
        btnSave.setOnClickListener {
            val summary = etSummary.text.toString()
            val description = etDescription.text.toString()

            if (summary.isBlank()) {
                Toast.makeText(this, "请输入标题", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // 合并日期(currentCalendar) 和 时间(timePicker)
            currentCalendar.set(Calendar.HOUR_OF_DAY, timePicker.hour)
            currentCalendar.set(Calendar.MINUTE, timePicker.minute)
            currentCalendar.set(Calendar.SECOND, 0)
            currentCalendar.set(Calendar.MILLISECOND, 0)

            val event = CalendarEvent(
                id = eventId ?: java.util.UUID.randomUUID().toString(),
                summary = summary,
                description = description,
                dtStart = currentCalendar.timeInMillis // 使用合并后的新时间
            )

            // [开启协程进行保存]
            lifecycleScope.launch {
                if (eventId != null) {
                    EventRepository.updateEvent(event) // 挂起执行
                } else {
                    EventRepository.addEvent(event)    // 挂起执行
                }

                // 数据库写完了，再进行下一步
                setAlarm(event)
                finish() // 关闭页面
            }
        }

        // 5. 删除逻辑 

        btnDelete.setOnClickListener {
            if (eventId != null) {
                val eventToDelete = CalendarEvent(
                    id = eventId!!,
                    summary = "", dtStart = 0 // 删除只需要ID，其他字段不重要
                )
                // 取消闹钟
                cancelAlarm(eventToDelete)
                // 删除数据库记录
                lifecycleScope.launch {
                    EventRepository.deleteEvent(eventToDelete) // 挂起执行

                    Toast.makeText(this@AddEventActivity, "日程已删除", Toast.LENGTH_SHORT).show()
                    finish()
                }
            }
        }
    }
    // 辅助方法：更新按钮上的文字
    private fun updateDateButtonLabel(button: Button) {
        val dateFormat = SimpleDateFormat("yyyy年MM月dd日", Locale.getDefault())
        button.text = dateFormat.format(currentCalendar.time)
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

    // 取消闹钟的方法
    private fun cancelAlarm(event: CalendarEvent) {
        val alarmManager = getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(this, AlarmReceiver::class.java)

        // 关键：RequestCode 必须与设置时一致 (即 event.id.hashCode())
        // FLAG_NO_CREATE 表示如果 PendingIntent 不存在，则返回 null，不要创建新的
        val pendingIntent = PendingIntent.getBroadcast(
            this,
            event.id.hashCode(),
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_NO_CREATE
        )

        if (pendingIntent != null) {
            alarmManager.cancel(pendingIntent) // 从系统闹钟服务中移除
            pendingIntent.cancel() // 这是一个好习惯，将 PendingIntent 标记为无效
        }
    }
}