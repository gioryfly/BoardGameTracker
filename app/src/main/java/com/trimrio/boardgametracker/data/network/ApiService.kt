package com.trimrio.boardgametracker.data.network

import com.trimrio.boardgametracker.data.model.BoardGame
import retrofit2.Call
import retrofit2.http.GET

interface ApiService {
    // Говорим Ретрофиту, что хотим сделать GET-запрос к окончанию URL "games"
    @GET("games")
    fun getGames(): Call<List<BoardGame>>
}