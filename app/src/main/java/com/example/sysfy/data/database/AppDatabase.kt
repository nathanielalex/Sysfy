package com.example.sysfy.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.sysfy.data.database.dao.QuizDao
import com.example.sysfy.data.database.entities.QuizEntity
import com.example.sysfy.data.database.entities.QuizQuestionEntity

@Database(entities = [QuizEntity::class, QuizQuestionEntity::class], version = 1, exportSchema = false)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {

    abstract fun quizDao(): QuizDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "sysfy_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
