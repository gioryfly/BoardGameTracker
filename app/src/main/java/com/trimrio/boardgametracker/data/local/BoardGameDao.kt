package com.trimrio.boardgametracker.data.local

import androidx.room.*

@Dao
interface BoardGameDao {

    // Сюда передаем игру для сохранения. Если игра с таким id уже есть, она перезапишется (REPLACE)
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGame(game: SavedBoardGame)

    // Получить список всех сохраненных настолок
    @Query("SELECT * FROM saved_games")
    suspend fun getAllGames(): List<SavedBoardGame>

    // Новый метод — ищем игру по id, вернёт null если не найдена
    @Query("SELECT * FROM saved_games WHERE id = :gameId LIMIT 1")
    suspend fun getGameById(gameId: String): SavedBoardGame?


    // Обновить данные игры (например, когда пользователь поменяет оценку или заметку)
    @Update
    suspend fun updateGame(game: SavedBoardGame)

    // Удалить игру из коллекции
    @Delete
    suspend fun deleteGame(game: SavedBoardGame)
}