package com.example.mycalendar

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

// version = 1: 数据库版本号，如果以后修改了表结构，这里要加 1
@Database(entities = [CalendarEvent::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun eventDao(): EventDao

    // 单例模式：确保全局只有一个数据库实例
    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "calendar_database" // 数据库文件名
                )

                    .allowMainThreadQueries() // 暂时允许在主线程读写数据库，防止崩溃
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}