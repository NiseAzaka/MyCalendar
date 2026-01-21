package com.example.mycalendar

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.widget.Toast

class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val title = intent.getStringExtra("EVENT_TITLE") ?: "日程提醒"
        // 简单起见，我们弹出一个 Toast，实际开发中应该发送 Notification
        Toast.makeText(context, "时间到了: $title", Toast.LENGTH_LONG).show()
    }
}