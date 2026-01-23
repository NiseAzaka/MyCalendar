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
    private val onItemClick: (CalendarEvent) -> Unit // 回调函数，点击事件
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
        // 1. 格式化日期 (例如: 01月25日 10:30)
        val dateFormat = SimpleDateFormat("MM月dd日 HH:mm", Locale.getDefault())
        val timeString = dateFormat.format(Date(event.dtStart))

        // 2. 第一行 (text1): 显示 "日期 标题"
        // 之前变量名叫 tvTime，对应的是上方大字 (text1)
        holder.tvTime.text = "$timeString  ${event.summary}"

        // 3. 第二行 (text2): 显示 "描述"
        // 之前变量名叫 tvSummary，对应的是下方小字 (text2)
        if (event.description.isBlank()) {
            holder.tvSummary.text = "无描述" // 或者直接 "" 让它留空
        } else {
            holder.tvSummary.text = event.description
        }

        // 移除 setOnLongClickListener
        holder.itemView.setOnLongClickListener(null)

        //点击事件，进入编辑
        holder.itemView.setOnClickListener {
            onItemClick(event)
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