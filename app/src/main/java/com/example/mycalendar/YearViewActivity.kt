package com.example.mycalendar

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.FrameLayout
import android.widget.NumberPicker
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView

class YearViewActivity : AppCompatActivity() {

    // 当前显示的年份
    private var displayYear: Int = 2026
    // 当前选中的月份（用于高亮显示），如果是 -1 表示没有选中
    private var selectedMonth: Int = 1

    // 视图组件
    private lateinit var tvYearTitle: TextView
    private lateinit var recyclerMonths: RecyclerView
    private lateinit var btnPrev: Button
    private lateinit var btnNext: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_year_view)

        // 1. 初始化视图组件
        tvYearTitle = findViewById(R.id.tvYearTitle)
        recyclerMonths = findViewById(R.id.recyclerMonths)
        btnPrev = findViewById(R.id.btnPrevYear)
        btnNext = findViewById(R.id.btnNextYear)

        // 2. 接收 Intent 传来的数据 (主界面当前的年月)
        displayYear = intent.getIntExtra("YEAR", 2026)
        selectedMonth = intent.getIntExtra("MONTH", 1)

        // 3. 设置 RecyclerView 为 3 列网格布局
        recyclerMonths.layoutManager = GridLayoutManager(this, 3)

        // 4. 初次刷新界面
        refreshUI()

        // 5. 设置上一午/下一年按钮监听
        btnPrev.setOnClickListener {
            displayYear--
            selectedMonth = -1 // 切换年份后，为了避免混淆，取消之前月份的高亮选中
            refreshUI()
        }

        btnNext.setOnClickListener {
            displayYear++
            selectedMonth = -1
            refreshUI()
        }

        // 6. 设置标题点击监听 (弹出年份选择器)
        tvYearTitle.setOnClickListener {
            showYearPickerDialog()
        }
    }

    /**
     * 刷新界面：更新年份标题和月份网格列表
     */
    private fun refreshUI() {
        tvYearTitle.text = "${displayYear}年"

        // 创建适配器
        // 参数：当前年份，选中的月份，点击回调
        val adapter = MonthAdapter(displayYear, selectedMonth) { clickedMonth ->
            // --- 点击某个月份后的逻辑 ---
            val resultIntent = Intent()
            // 将用户选择的 年、月 放入 Intent
            resultIntent.putExtra("YEAR", displayYear)
            resultIntent.putExtra("MONTH", clickedMonth)

            // 设置结果为 OK，并带回数据
            setResult(Activity.RESULT_OK, resultIntent)

            // 关闭当前 Activity，返回主界面
            finish()
        }

        recyclerMonths.adapter = adapter
    }

    /**
     * 显示年份选择滚动条对话框
     */
    private fun showYearPickerDialog() {
        // 创建 NumberPicker
        val numberPicker = NumberPicker(this).apply {
            minValue = 1900
            maxValue = 2100
            value = displayYear // 默认选中当前显示的年份
            wrapSelectorWheel = false // 不循环滚动
            descendantFocusability = NumberPicker.FOCUS_BLOCK_DESCENDANTS // 禁止键盘输入
        }

        // 使用 FrameLayout 包裹一下，让 Picker 在对话框里居中显示
        val container = FrameLayout(this).apply {
            addView(numberPicker, FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT,
                FrameLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                gravity = Gravity.CENTER
            })
            setPadding(0, 32, 0, 32)
        }

        // 弹出对话框
        AlertDialog.Builder(this)
            .setTitle("选择年份")
            .setView(container)
            .setPositiveButton("确定") { _, _ ->
                // 用户点击确定，更新年份
                displayYear = numberPicker.value
                selectedMonth = -1 // 重置选中状态
                refreshUI() // 刷新界面
            }
            .setNegativeButton("取消", null)
            .show()
    }
}