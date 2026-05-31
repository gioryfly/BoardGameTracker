package com.trimrio.boardgametracker

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.trimrio.boardgametracker.data.local.AppDatabase
import com.trimrio.boardgametracker.data.model.BoardGame
import com.trimrio.boardgametracker.data.network.RetrofitClient
import com.trimrio.boardgametracker.databinding.ActivityCatalogBinding
import com.trimrio.boardgametracker.ui.adapter.BoardGameAdapter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class CatalogActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCatalogBinding
    private lateinit var adapter: BoardGameAdapter
    private lateinit var database: AppDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCatalogBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        database = AppDatabase.getDatabase(this)

        setupRecyclerView()
        loadGamesFromApi()
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }

    private fun setupRecyclerView() {
        adapter = BoardGameAdapter { selectedGame ->

            // Проверяем в фоновом потоке есть ли игра уже в коллекции
            lifecycleScope.launch(Dispatchers.IO) {
                val existingGame = database.boardGameDao().getGameById(selectedGame.id.toString())

                withContext(Dispatchers.Main) {
                    if (existingGame != null) {
                        // Игра уже есть — сообщаем пользователю
                        Toast.makeText(
                            this@CatalogActivity,
                            "«${selectedGame.title}» уже в вашей коллекции",
                            Toast.LENGTH_SHORT
                        ).show()
                    } else {
                        // Игры нет — открываем экран добавления
                        val intent = Intent(this@CatalogActivity, MaiCollectionActivity::class.java).apply {
                            putExtra("GAME_ID", selectedGame.id.toString())
                            putExtra("GAME_TITLE", selectedGame.title)
                            putExtra("GAME_DESC", selectedGame.description ?: "")
                            putExtra("GAME_IMAGE", selectedGame.imageUrl ?: "")
                            putExtra("GAME_RATING", 0)
                            putExtra("GAME_NOTES", "")
                            putExtra("IS_NEW_GAME", true)
                        }
                        startActivity(intent)
                    }
                }
            }
        }

        binding.rvCatalogGames.layoutManager = LinearLayoutManager(this)
        binding.rvCatalogGames.adapter = adapter
    }

    private fun loadGamesFromApi() {
        binding.progressBar.visibility = View.VISIBLE

        RetrofitClient.instance.getGames().enqueue(object : Callback<List<BoardGame>> {

            override fun onResponse(call: Call<List<BoardGame>>, response: Response<List<BoardGame>>) {
                binding.progressBar.visibility = View.GONE
                if (response.isSuccessful && response.body() != null) {
                    adapter.updateData(response.body()!!)
                } else {
                    Toast.makeText(this@CatalogActivity, "Ошибка сервера: ${response.code()}", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: Call<List<BoardGame>>, t: Throwable) {
                binding.progressBar.visibility = View.GONE
                Toast.makeText(this@CatalogActivity, "Ошибка сети: ${t.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }
}