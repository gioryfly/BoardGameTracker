package com.trimrio.boardgametracker.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [SavedBoardGame::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {

    abstract fun boardGameDao(): BoardGameDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            // Если база уже создана — возвращаем её, если нет — создаем заново
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "board_games_database"
                )
                    // Позволяет безболезненно обновлять структуру таблиц в будущем
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}