package com.example.mycalendar

import java.util.UUID

// 参考 RFC 5545 标准定义核心字段
// VEVENT 组件: 代表一个日程事件
data class CalendarEvent(
    // UID: 唯一标识符，用于区分不同的事件
    val id: String = UUID.randomUUID().toString(),

    // SUMMARY: 事件的简短摘要或标题
    var summary: String,

    // DESCRIPTION: 事件的详细描述
    var description: String = "",

    // DTSTART: 事件开始时间 (存储为毫秒级时间戳)
    var dtStart: Long,

    // DTEND: 事件结束时间 (为了简化，暂定默认时长，只存开始时间)
    var dtEnd: Long = dtStart + 3600000 // 默认1小时
)