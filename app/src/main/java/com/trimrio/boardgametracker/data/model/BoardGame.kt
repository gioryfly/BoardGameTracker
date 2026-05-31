package com.trimrio.boardgametracker.data.model

import java.io.Serializable

/**
 * Класс данных настольной игры.
 * Реализует Serializable, чтобы игру можно было легко передавать между экранами (Activity).
 */
data class BoardGame(
    val id: Int,                     // Уникальный ID игры
    val title: String,               // Название игры
    val description: String,         // Описание / Правила кратко
    val imageUrl: String,            // Ссылка на картинку (обложку) игры
    val genre: String,               // Жанр (Стратегия, Семейная, Пати-гейм)
    val minPlayers: Int,             // Минимальное число игроков
    val maxPlayers: Int,             // Максимальное число игроков

    // Эти поля понадобятся для локальной БД (наша личная коллекция)
    var isFavorite: Boolean = false, // Добавлена ли в избранное/коллекцию
    var userRating: Int? = null,     // Личная оценка пользователя (от 1 до 10)
    var userNotes: String? = null    // Личные заметки пользователя к игре
) : Serializable