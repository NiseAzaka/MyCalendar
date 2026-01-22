package com.example.mycalendar

import android.content.Intent
import android.os.Bundle
import android.widget.CalendarView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import java.util.Calendar

class MainActivity : AppCompatActivity() {

    private lateinit var adapter: EventAdapter

    private var selectedDate: Long = 0L

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // 初始化数据库仓库
        EventRepository.initialize(this)
        // 获取当天 00:00:00 的时间戳
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        selectedDate = calendar.timeInMillis

        setContentView(R.layout.activity_main)

        // 1. 初始化视图组件
        val calendarView = findViewById<CalendarView>(R.id.calendarView)
        val recyclerView = findViewById<RecyclerView>(R.id.recyclerViewEvents)
        val fabAdd = findViewById<FloatingActionButton>(R.id.fabAdd)

        // 2. 初始化 RecyclerView
        recyclerView.layoutManager = LinearLayoutManager(this)
        adapter = EventAdapter(emptyList()) { event ->
            // 处理删除逻辑
            EventRepository.deleteEvent(event)
            refreshEventList()
        }
        recyclerView.adapter = adapter

        // 3. 监听日历点击事件
        calendarView.setOnDateChangeListener { _, year, month, dayOfMonth ->
            // CalendarView 的 month 从 0 开始
            val calendar = Calendar.getInstance()
            calendar.set(year, month, dayOfMonth, 0, 0, 0)
            calendar.set(Calendar.MILLISECOND, 0)
            selectedDate = calendar.timeInMillis

            // 刷新下方列表
            refreshEventList()
        }

        // 4. 初始化时刷新一下当天的列表
        refreshEventList()

        // 5. 点击add按钮跳转
        fabAdd.setOnClickListener {
            val intent = Intent(this, AddEventActivity::class.java)
            intent.putExtra("SELECTED_DATE", selectedDate)
            startActivity(intent)
        }
    }

    // 当从添加页面返回时，刷新列表
    override fun onResume() {
        super.onResume()
        refreshEventList()
    }

    private fun refreshEventList() {
        val events = EventRepository.getEventsForDate(selectedDate)
        adapter.updateData(events)
    }
}