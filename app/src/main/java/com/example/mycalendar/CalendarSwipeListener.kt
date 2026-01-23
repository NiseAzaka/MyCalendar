package com.example.mycalendar

import android.content.Context
import android.view.GestureDetector
import android.view.MotionEvent
import androidx.recyclerview.widget.RecyclerView
import kotlin.math.abs

// 继承自 RecyclerView.SimpleOnItemTouchListener
class CalendarSwipeListener(
    context: Context,
    private val onSwipeLeft: () -> Unit,
    private val onSwipeRight: () -> Unit
) : RecyclerView.SimpleOnItemTouchListener() {

    private val gestureDetector = GestureDetector(context, object : GestureDetector.SimpleOnGestureListener() {
        private val SWIPE_THRESHOLD = 100 // 滑动距离阈值
        private val SWIPE_VELOCITY_THRESHOLD = 100 // 滑动速度阈值

        override fun onDown(e: MotionEvent): Boolean {
            // 这里必须返回 true，否则 gestureDetector 不会接收后续的滑动事件
            return true
        }

        override fun onFling(
            e1: MotionEvent?,
            e2: MotionEvent,
            velocityX: Float,
            velocityY: Float
        ): Boolean {
            if (e1 == null) return false
            val diffX = e2.x - e1.x
            val diffY = e2.y - e1.y

            // 只处理水平滑动 (横向距离 > 竖向距离)
            if (abs(diffX) > abs(diffY)) {
                if (abs(diffX) > SWIPE_THRESHOLD && abs(velocityX) > SWIPE_VELOCITY_THRESHOLD) {
                    if (diffX > 0) {
                        onSwipeRight() // 向右滑 -> 上一月
                    } else {
                        onSwipeLeft()  // 向左滑 -> 下一月
                    }
                    return true // 消费掉这个事件
                }
            }
            return false
        }
    })

    override fun onInterceptTouchEvent(rv: RecyclerView, e: MotionEvent): Boolean {
        // 将触摸事件交给 gestureDetector 处理
        // 如果是滑动(Fling)，gestureDetector 会执行回调
        gestureDetector.onTouchEvent(e)

        // 【关键】始终返回 false。
        // 这样 RecyclerView 依然可以接收事件（比如处理点击日期的逻辑），
        // 我们只是在“旁听”手势，一旦检测到 Fling 就执行翻页。
        return false
    }
}