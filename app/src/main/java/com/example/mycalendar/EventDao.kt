package com.example.mycalendar

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query

@Dao
interface EventDao {
    // 插入数据
    @Insert
    fun insertEvent(event: CalendarEvent)

    // 删除数据
    @Delete
    fun deleteEvent(event: CalendarEvent)

    // 查询某一天的数据
    // SQL 逻辑: 查找开始时间 >= 选中日0点 AND 开始时间 < 次日0点
    @Query("SELECT * FROM events WHERE dtStart >= :start AND dtStart < :end")
    fun getEventsForDate(start: Long, end: Long): List<CalendarEvent>
}