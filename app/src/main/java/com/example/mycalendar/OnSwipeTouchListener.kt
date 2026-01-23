package com.example.mycalendar

import android.content.Context
import android.view.GestureDetector
import android.view.MotionEvent
import android.view.View
import kotlin.math.abs

// 这是一个通用的手势监听类
open class OnSwipeTouchListener(context: Context) : View.OnTouchListener {

    private val gestureDetector = GestureDetector(context, GestureListener())

    override fun onTouch(v: View, event: MotionEvent): Boolean {
        // 让 View 自己也处理一下（比如点击），防止点击失效，同时也让手势检测器工作
        // v.performClick()
        return gestureDetector.onTouchEvent(event)
    }

    private inner class GestureListener : GestureDetector.SimpleOnGestureListener() {
        private val SWIPE_THRESHOLD = 100 // 滑动距离阈值
        private val SWIPE_VELOCITY_THRESHOLD = 100 // 滑动速度阈值

        override fun onDown(e: MotionEvent): Boolean {
            return true // 必须返回 true，否则后续的滑动事件收不到
        }

        override fun onFling(
            e1: MotionEvent?,
            e2: MotionEvent,
            velocityX: Float,
            velocityY: Float
        ): Boolean {
            if (e1 == null) return false
            val diffY = e2.y - e1.y
            val diffX = e2.x - e1.x

            // 判断是水平滑动还是垂直滑动
            if (abs(diffX) > abs(diffY)) {
                if (abs(diffX) > SWIPE_THRESHOLD && abs(velocityX) > SWIPE_VELOCITY_THRESHOLD) {
                    if (diffX > 0) {
                        onSwipeRight() // 手指从左往右滑 -> 上一月
                    } else {
                        onSwipeLeft()  // 手指从右往左滑 -> 下一月
                    }
                    return true
                }
            }
            return false
        }
    }

    // 提供给外部重写的方法
    open fun onSwipeRight() {}
    open fun onSwipeLeft() {}
}