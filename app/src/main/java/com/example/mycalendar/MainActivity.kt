package com.example.mycalendar

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.lifecycle.lifecycleScope
import androidx.activity.result.contract.ActivityResultContracts
import com.google.android.material.floatingactionbutton.FloatingActionButton
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import kotlinx.coroutines.launch
import android.app.DatePickerDialog
import android.view.View
class MainActivity : AppCompatActivity() {

    private lateinit var eventAdapter: EventAdapter // 下方的日程列表适配器
    private lateinit var calendarAdapter: CalendarAdapter // 上方的日历网格适配器

    // 当前展示的月份
    private var currentMonth: YearMonth = YearMonth.now()
    // 当前选中的日期
    private var selectedDate: LocalDate = LocalDate.now()


    // 定义一个启动器，用于接收 YearViewActivity 返回的结果
    private val yearViewLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val data = result.data
            if (data != null) {
                val year = data.getIntExtra("YEAR", currentMonth.year)
                val month = data.getIntExtra("MONTH", currentMonth.monthValue)

                // 2. 根据回传的数据更新日历
                currentMonth = YearMonth.of(year, month)
                // 默认选中该月1号，或者保持之前的 dayOfMonth (需注意大小月溢出)
                // 这里简单处理，重置为1号
                selectedDate = currentMonth.atDay(1)

                refreshData() // 刷新主界面
            }
        }
    }

    @SuppressLint("ClickableViewAccessibility")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // 1. 初始化数据库
        EventRepository.initialize(this)
        setContentView(R.layout.activity_main)

        // 2. 初始化视图控件
        val tvMonthTitle = findViewById<TextView>(R.id.tvMonthTitle)
        val btnPrev = findViewById<Button>(R.id.btnPrevMonth)
        val btnNext = findViewById<Button>(R.id.btnNextMonth)
        val recyclerCalendar = findViewById<RecyclerView>(R.id.recyclerCalendar)
        val recyclerEvents = findViewById<RecyclerView>(R.id.recyclerViewEvents)
        val fabAdd = findViewById<FloatingActionButton>(R.id.fabAdd)

        // 3. 设置日历网格 (7列)
        recyclerCalendar.layoutManager = GridLayoutManager(this, 7)
        calendarAdapter = CalendarAdapter(emptyList(), emptySet(), selectedDate) { date ->
            // 点击日历某一天的回调
            selectedDate = date
            refreshData() // 刷新界面
        }
        recyclerCalendar.adapter = calendarAdapter

        // 4. 设置日程列表
        recyclerEvents.layoutManager = LinearLayoutManager(this)
        eventAdapter = EventAdapter(emptyList()) { event ->
            // 这里是点击回调 (onItemClick)
            val intent = Intent(this, AddEventActivity::class.java)

            // 传递现有数据
            intent.putExtra("EVENT_ID", event.id)
            intent.putExtra("EVENT_SUMMARY", event.summary)
            intent.putExtra("EVENT_DESC", event.description)
            intent.putExtra("EVENT_TIME", event.dtStart)
            // 传递选中日期(年月日)作为兜底
            intent.putExtra("SELECTED_DATE", event.dtStart)

            startActivity(intent)
        }
        recyclerEvents.adapter = eventAdapter

        // 5. 按钮事件

        // =============================================================
        //                          手势滑动支持
        // =============================================================
        // 定义上一月/下一月的逻辑函数，方便复用
        fun goToPrevMonth() {
            currentMonth = currentMonth.minusMonths(1)
            refreshData()
        }

        fun goToNextMonth() {
            currentMonth = currentMonth.plusMonths(1)
            refreshData()
        }

        // 绑定按钮点击
        btnPrev.setOnClickListener { goToPrevMonth() }
        btnNext.setOnClickListener { goToNextMonth() }

        // 绑定手势监听 (支持在日历区域左右滑动)
        recyclerCalendar.addOnItemTouchListener(
            CalendarSwipeListener(
                this,
                onSwipeLeft = {
                    // 向左滑 -> 下一月
                    goToNextMonth()
                },
                onSwipeRight = {
                    // 向右滑 -> 上一月
                    goToPrevMonth()
                }
            )
        )


        // =============================================================
        //                  点击标题快速跳转月份 (浏览12个月)
        // =============================================================
        tvMonthTitle.setOnClickListener {
            val intent = Intent(this, YearViewActivity::class.java)
            // 传递当前展示的年份和月份，以便年视图做高亮回显
            intent.putExtra("YEAR", currentMonth.year)
            intent.putExtra("MONTH", currentMonth.monthValue)

            // 使用启动器启动
            yearViewLauncher.launch(intent)
        }
        fabAdd.setOnClickListener {
            val intent = Intent(this, AddEventActivity::class.java)
            // 将 LocalDate 转为毫秒传给添加页面
            val zoneId = ZoneId.systemDefault()
            val epochMillis = selectedDate.atStartOfDay(zoneId).toInstant().toEpochMilli()
            intent.putExtra("SELECTED_DATE", epochMillis)
            startActivity(intent)
        }

        // 6. 初始加载
        refreshData()
    }

    override fun onResume() {
        super.onResume()
        refreshData()
    }

    private fun refreshData() {
        // 启动一个协程，绑定到 Activity 的生命周期
        lifecycleScope.launch {
            // A. 刷新标题 (UI操作，无需协程，但放在这里也没事)
            val tvMonthTitle = findViewById<TextView>(R.id.tvMonthTitle)
            tvMonthTitle.text = "${currentMonth.year}年 ${currentMonth.monthValue}月"

            val daysInMonth = generateDaysInMonth(currentMonth)

            // B. 查询数据库 (IO 操作，会挂起，不卡界面)
            val zoneId = ZoneId.systemDefault()
            val startMonth = currentMonth.atDay(1).atStartOfDay(zoneId).toInstant().toEpochMilli()
            val endMonth = currentMonth.plusMonths(1).atDay(1).atStartOfDay(zoneId).toInstant().toEpochMilli()

            // [suspend 调用]
            val eventTimestamps = EventRepository.getEventDatesInRange(startMonth, endMonth)

            val eventDates = eventTimestamps.map { timestamp ->
                Instant.ofEpochMilli(timestamp).atZone(zoneId).toLocalDate()
            }.toSet()

            calendarAdapter.updateData(daysInMonth, eventDates, selectedDate)

            // C. 查询当日日程
            val startDay = selectedDate.atStartOfDay(zoneId).toInstant().toEpochMilli()

            // [suspend 调用]
            val currentEvents = EventRepository.getEventsForDate(startDay)

            eventAdapter.updateData(currentEvents)
        }
    }

    // 生成当月的日期列表（包含前面的空格）
    private fun generateDaysInMonth(month: YearMonth): List<LocalDate?> {
        val days = mutableListOf<LocalDate?>()

        // 获取本月第一天是星期几 (1=Monday, ..., 7=Sunday)
        // 为了习惯，我们通常把 Sunday 当作第一列或者 Monday 当作第一列
        // 这里假设 Sunday 是第一列。Java Time 的 DayOfWeek 1是周一。
        // 转换逻辑：WeekFields.of(Locale.getDefault()).firstDayOfWeek 可以获取本地习惯
        // 为了简单教程，我们要手动处理空格：
        // 假设网格是：周日 周一 ... 周六
        val firstDayOfMonth = month.atDay(1)
        val dayOfWeek = firstDayOfMonth.dayOfWeek.value // 1(Mon) - 7(Sun)

        // 如果我们想让周日排第一列：
        // Sun(7)->0空格, Mon(1)->1空格, Tue(2)->2空格 ...
        val emptyCells = if (dayOfWeek == 7) 0 else dayOfWeek

        for (i in 0 until emptyCells) {
            days.add(null)
        }

        val daysInMonth = month.lengthOfMonth()
        for (i in 1..daysInMonth) {
            days.add(month.atDay(i))
        }

        return days
    }
}