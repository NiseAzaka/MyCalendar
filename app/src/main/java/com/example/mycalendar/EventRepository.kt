package com.example.mycalendar

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
object EventRepository {
    // 持有数据库 DAO 的引用
    private var eventDao: EventDao? = null

    // 初始化方法：在 App 启动时调用一次
    fun initialize(context: Context) {
        val db = AppDatabase.getDatabase(context)
        eventDao = db.eventDao()
    }
    // 添加事件
    suspend fun addEvent(event: CalendarEvent) = withContext(Dispatchers.IO) {
        eventDao?.insertEvent(event)
    }

    // 删除事件
    suspend fun deleteEvent(event: CalendarEvent) = withContext(Dispatchers.IO) {
        eventDao?.deleteEvent(event)
    }
    // 更新事件
    suspend fun updateEvent(event: CalendarEvent) = withContext(Dispatchers.IO){
        eventDao?.updateEvent(event)
    }
    // 根据日期查询事件 (简单筛选)
    // 这里我们需要判断事件的时间戳是否属于选中的那一天
    suspend fun getEventsForDate(selectedDateStart: Long): List<CalendarEvent> = withContext(Dispatchers.IO){
        val selectedDateEnd = selectedDateStart + 24 * 60 * 60 * 1000 // 一天后
        // 如果 Dao 还没初始化（例如还没运行到 onCreate），返回空列表防止崩溃
        eventDao?.getEventsForDate(selectedDateStart, selectedDateEnd) ?: emptyList()
    }
    // 查询范围内的所有日程（用于月视图标记）
    suspend fun getEventDatesInRange(start: Long, end: Long): List<Long> = withContext(Dispatchers.IO){
        eventDao?.getEventTimestamps(start, end) ?: emptyList()
    }
    // 获取单个事件
    // fun getEventById(id: String): CalendarEvent? { ... }
}