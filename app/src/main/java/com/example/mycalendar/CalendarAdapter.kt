package com.example.mycalendar

import android.graphics.Color
import android.graphics.Typeface // 导入字体样式库
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

import java.time.LocalDate

class CalendarAdapter(
    private var days: List<LocalDate?>, // 日期列表，null 代表空格
    private var eventDates: Set<LocalDate>, // 有日程的日期集合
    private var selectedDate: LocalDate, // 当前选中的日期
    private val onItemClick: (LocalDate) -> Unit // 点击回调
) : RecyclerView.Adapter<CalendarAdapter.DayViewHolder>() {

    class DayViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvDay: TextView = view.findViewById(R.id.tvDay)
        val tvLunar: TextView = view.findViewById(R.id.tvLunar)
        val viewDot: View = view.findViewById(R.id.viewDot)
        val container: View = view
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DayViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_calendar_day, parent, false)
        return DayViewHolder(view)
    }

    override fun onBindViewHolder(holder: DayViewHolder, position: Int) {
        val date = days[position]

        if (date == null) {
            // 如果是空格（比如这个月第一天是周三，那么周日、周一、周二是空的）
            holder.tvDay.text = ""
            holder.tvLunar.text = ""
            holder.viewDot.visibility = View.INVISIBLE
            holder.container.setBackgroundColor(Color.TRANSPARENT)
            holder.container.setOnClickListener(null)
        } else {
            holder.tvDay.text = date.dayOfMonth.toString()

            // =========================================================
            //  状态重置与高亮逻辑
            // =========================================================

            // A. 先重置所有样式为默认状态（防止 RecyclerView 复用导致样式错乱）
            // 设置农历文本
            holder.tvLunar.text = LunarUtils.getLunarText(date)

            holder.tvDay.setTextColor(Color.BLACK)       // 默认文字黑色
            holder.tvDay.typeface = Typeface.DEFAULT     // 默认字体正常
            holder.tvLunar.setTextColor(Color.parseColor("#888888"))
            holder.container.setBackgroundColor(Color.TRANSPARENT) // 默认背景透明

            // B. 判断是否是“今天” -> 高亮文字 (例如：蓝色加粗)
            if (date == LocalDate.now()) {
                holder.tvDay.setTextColor(Color.parseColor("#2196F3")) // Android 蓝
                holder.tvDay.typeface = Typeface.DEFAULT_BOLD // 加粗
            }

            // C. 判断是否是“选中” -> 高亮背景 (例如：浅灰色)
            if (date == selectedDate) {
                // 如果即是今天又是选中，背景变灰，文字保持蓝色加粗，叠加效果
                holder.container.setBackgroundColor(Color.LTGRAY)
            }

            // D. 判断是否有“日程” -> 显示小点
            if (eventDates.contains(date)) {
                holder.viewDot.visibility = View.VISIBLE
            } else {
                holder.viewDot.visibility = View.INVISIBLE
            }
            // 点击事件
            holder.container.setOnClickListener {
                onItemClick(date)
            }
        }
    }

    override fun getItemCount() = days.size

    // 更新数据的方法
    fun updateData(newDays: List<LocalDate?>, newEventDates: Set<LocalDate>, newSelected: LocalDate) {
        days = newDays
        eventDates = newEventDates
        selectedDate = newSelected
        notifyDataSetChanged()
    }
}