package com.example.mycalendar

object EventRepository {
    // 使用一个可变列表存储所有的事件
    private val events = mutableListOf<CalendarEvent>()

    // 添加事件
    fun addEvent(event: CalendarEvent) {
        events.add(event)
    }

    // 删除事件
    fun deleteEvent(event: CalendarEvent) {
        events.remove(event)
    }

    // 根据日期查询事件 (简单筛选)
    // 这里我们需要判断事件的时间戳是否属于选中的那一天
    fun getEventsForDate(selectedDateStart: Long): List<CalendarEvent> {
        val selectedDateEnd = selectedDateStart + 24 * 60 * 60 * 1000 // 一天后
        return events.filter {
            it.dtStart >= selectedDateStart && it.dtStart < selectedDateEnd
        }
    }

    // 获取单个事件
    fun getEventById(id: String): CalendarEvent? {
        return events.find { it.id == id }
    }
}