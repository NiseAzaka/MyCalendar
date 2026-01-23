package com.example.mycalendar

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update

@Dao
interface EventDao {
    // 插入数据
    @Insert
    suspend fun insertEvent(event: CalendarEvent)

    // 删除数据
    @Delete
    suspend fun deleteEvent(event: CalendarEvent)
    // 更新数据
    @Update
    suspend fun updateEvent(event: CalendarEvent)
    // 查询某一天的数据
    // SQL 逻辑: 查找开始时间 >= 选中日0点 AND 开始时间 < 次日0点
    @Query("SELECT * FROM events WHERE dtStart >= :start AND dtStart < :end")
    suspend fun getEventsForDate(start: Long, end: Long): List<CalendarEvent>

    // 查询范围内的所有日程（用于月视图标记）
    // 其实和 getEventsForDate 逻辑一样，只是传入的时间范围是整月
    @Query("SELECT dtStart FROM events WHERE dtStart >= :start AND dtStart < :end")
    suspend fun getEventTimestamps(start: Long, end: Long): List<Long>
}