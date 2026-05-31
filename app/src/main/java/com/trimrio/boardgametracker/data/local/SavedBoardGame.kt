package com.trimrio.boardgametracker.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "saved_games")
data class SavedBoardGame(
    @PrimaryKey val id: String, // ID игры, чтобы не было дубликатов
    val title: String,
    val description: String,
    val imageUrl: String,
    val userRating: Int = 0,     // Личная оценка пользователя (для Update)
    val userNotes: String = ""   // Личные заметки (для Update)
)