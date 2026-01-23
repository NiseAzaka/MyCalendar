package com.example.mycalendar

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.recyclerview.widget.RecyclerView
import java.time.LocalDate

class MonthAdapter(
    private val currentYear: Int,
    private val currentMonth: Int, // 当前选中的月份 (1-12)
    private val onMonthClick: (Int) -> Unit
) : RecyclerView.Adapter<MonthAdapter.MonthViewHolder>() {

    // 固定显示 1 到 12 月
    private val months = (1..12).toList()

    class MonthViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvMonthName: TextView = view.findViewById(R.id.tvMonthName)
        val cardView: CardView = view as CardView
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MonthViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_month_card, parent, false)
        return MonthViewHolder(view)
    }

    override fun onBindViewHolder(holder: MonthViewHolder, position: Int) {
        val month = months[position]
        holder.tvMonthName.text = "${month}月"

        // 高亮显示“当前选中的月份”
        if (month == currentMonth) {
            holder.cardView.setCardBackgroundColor(Color.parseColor("#E3F2FD")) // 浅蓝背景
            holder.tvMonthName.setTextColor(Color.parseColor("#2196F3"))     // 蓝色文字
        } else {
            holder.cardView.setCardBackgroundColor(Color.WHITE)
            holder.tvMonthName.setTextColor(Color.BLACK)
        }

        // 可以在这里扩展：如果是“现在”(Today)所在的月份，加个特殊标记
        val today = LocalDate.now()
        if (currentYear == today.year && month == today.monthValue) {
            holder.tvMonthName.text = "${month}月 (今)"
        }

        holder.itemView.setOnClickListener {
            onMonthClick(month)
        }
    }

    override fun getItemCount() = months.size
}