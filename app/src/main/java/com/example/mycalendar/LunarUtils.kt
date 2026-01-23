package com.example.mycalendar

import android.icu.util.ChineseCalendar
import java.time.LocalDate
import java.time.ZoneId
import java.util.Calendar

object LunarUtils {
    private val chineseNumber = arrayOf("一", "二", "三", "四", "五", "六", "七", "八", "九", "十", "十一", "十二")
    private val lunarDays = arrayOf("初一", "初二", "初三", "初四", "初五", "初六", "初七", "初八", "初九", "初十",
        "十一", "十二", "十三", "十四", "十五", "十六", "十七", "十八", "十九", "二十",
        "廿一", "廿二", "廿三", "廿四", "廿五", "廿六", "廿七", "廿八", "廿九", "三十")

    fun getLunarText(date: LocalDate): String {
        // 通过时间戳 (Millis) 进行转换

        // 1. 将 LocalDate 转为系统默认时区的毫秒数
        // 注意：使用 atStartOfDay 确保是当天的 00:00:00
        val millis = date.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()

        // 2. 创建 ChineseCalendar 并设置时间戳
        val lunarCal = ChineseCalendar()
        lunarCal.timeInMillis = millis

        // 3. 读取农历字段 (注意：ChineseCalendar 计算出的月份也是 0-11)
        val month = lunarCal.get(ChineseCalendar.MONTH)
        val day = lunarCal.get(ChineseCalendar.DAY_OF_MONTH)
        val isLeapMonth = lunarCal.get(ChineseCalendar.IS_LEAP_MONTH) == 1

        // --- 1. 节日处理 (示例) ---
        // 春节 (正月初一)
        if (month == 0 && day == 1 && !isLeapMonth) {
            return "春节"
        }
        // 端午 (五月初五)
        if (month == 4 && day == 5 && !isLeapMonth) {
            return "端午"
        }
        // 中秋 (八月十五)
        if (month == 7 && day == 15 && !isLeapMonth) {
            return "中秋"
        }
        // 除夕 (腊月最后一天)
        // 计算下一天是不是正月初一，如果是，那今天就是除夕
        val nextDayCal = ChineseCalendar()
        nextDayCal.timeInMillis = millis + 24 * 60 * 60 * 1000
        if (nextDayCal.get(ChineseCalendar.MONTH) == 0 && nextDayCal.get(ChineseCalendar.DAY_OF_MONTH) == 1) {
            return "除夕"
        }

        // --- 2. 初一显示月份 (例如：七月) ---
        if (day == 1) {
            val leapPrefix = if (isLeapMonth) "闰" else ""
            // 防止数组越界，虽然理论上 month 应该是 0-11
            val monthName = if (month in chineseNumber.indices) chineseNumber[month] else "?"
            return "$leapPrefix${monthName}月"
        }

        // --- 3. 其他日子显示日期 (例如：初七) ---
        return if (day - 1 in lunarDays.indices) lunarDays[day - 1] else ""
    }
}