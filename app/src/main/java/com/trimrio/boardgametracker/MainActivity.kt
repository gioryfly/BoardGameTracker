package com.trimrio.boardgametracker

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.trimrio.boardgametracker.data.local.AppDatabase
import com.trimrio.boardgametracker.ui.adapter.SavedGamesAdapter
import com.trimrio.boardgametracker.databinding.ActivityMainBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var adapter: SavedGamesAdapter
    private lateinit var database: AppDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        database = AppDatabase.getDatabase(this)

        // Настраиваем список сохранённых игр
        adapter = SavedGamesAdapter(emptyList()) { selectedGame ->
            // При клике открываем экран деталей для редактирования (IS_NEW_GAME = false)
            val intent = Intent(this, MaiCollectionActivity::class.java).apply {
                putExtra("GAME_ID", selectedGame.id)
                putExtra("GAME_TITLE", selectedGame.title)
                putExtra("GAME_DESC", selectedGame.description)
                putExtra("GAME_IMAGE", selectedGame.imageUrl)
                putExtra("GAME_RATING", selectedGame.userRating)
                putExtra("GAME_NOTES", selectedGame.userNotes)
                putExtra("IS_NEW_GAME", false) // игра уже в коллекции
            }
            startActivity(intent)
        }

        // Обязательно: без layoutManager список не отрисуется
        binding.rvBoardGames.layoutManager = LinearLayoutManager(this)
        binding.rvBoardGames.adapter = adapter

        // Кнопка перехода в каталог
        binding.btnSearchCatalog.setOnClickListener {
            startActivity(Intent(this, CatalogActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        // Обновляем список каждый раз при возврате на главный экран
        loadSavedGames()
    }

    private fun loadSavedGames() {
        lifecycleScope.launch(Dispatchers.IO) {
            val savedGames = database.boardGameDao().getAllGames()
            withContext(Dispatchers.Main) {
                if (savedGames.isEmpty()) {
                    binding.tvEmptyState.visibility = View.VISIBLE
                    binding.rvBoardGames.visibility = View.GONE
                } else {
                    binding.tvEmptyState.visibility = View.GONE
                    binding.rvBoardGames.visibility = View.VISIBLE
                }
                adapter.updateData(savedGames)
            }
        }
    }
}