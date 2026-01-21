package com.example.mycalendar

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// Adapter 负责将数据绑定到视图上
class EventAdapter(
    private var events: List<CalendarEvent>,
    private val onDeleteClick: (CalendarEvent) -> Unit // 回调函数，处理删除点击
) : RecyclerView.Adapter<EventAdapter.EventViewHolder>() {

    // ViewHolder 只有持有视图引用的容器，避免重复 findViewById
    class EventViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvTime: TextView = view.findViewById(android.R.id.text1) // 使用系统自带的简单布局
        val tvSummary: TextView = view.findViewById(android.R.id.text2)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): EventViewHolder {
        // 加载一个简单的系统自带双行列表项布局
        val view = LayoutInflater.from(parent.context)
            .inflate(android.R.layout.simple_list_item_2, parent, false)
        return EventViewHolder(view)
    }

    override fun onBindViewHolder(holder: EventViewHolder, position: Int) {
        val event = events[position]
        // 格式化时间
        val timeFormat = SimpleDateFormat("HH:mm", Locale.getDefault())
        holder.tvTime.text = "${timeFormat.format(Date(event.dtStart))} - ${event.description}"
        // 优化显示逻辑：如果有描述，显示 "时间 - 描述"；如果没有，只显示 "时间"
        if (event.description.isNotEmpty()) {
            holder.tvTime.text = "${timeFormat.format(Date(event.dtStart))} - ${event.description}"
        } else {
            holder.tvTime.text = timeFormat.format(Date(event.dtStart))
        }

        holder.tvSummary.text = event.summary

        // 长按删除 (简单实现)
        holder.itemView.setOnLongClickListener {
            onDeleteClick(event)
            true
        }
    }

    override fun getItemCount() = events.size

    // 更新数据的方法
    @SuppressLint("NotifyDataSetChanged")
    fun updateData(newEvents: List<CalendarEvent>) {
        events = newEvents
        notifyDataSetChanged() // 通知列表刷新
    }
}