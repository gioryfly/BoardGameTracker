package com.trimrio.boardgametracker

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.trimrio.boardgametracker.data.local.AppDatabase
import com.trimrio.boardgametracker.data.local.SavedBoardGame
import com.trimrio.boardgametracker.databinding.ActivityMaiCollectionBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MaiCollectionActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMaiCollectionBinding
    private lateinit var database: AppDatabase
    private lateinit var gameId: String
    private lateinit var gameTitle: String
    private lateinit var gameDesc: String
    private lateinit var gameImage: String
    private var isNewGame: Boolean = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMaiCollectionBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Настраиваем Toolbar как ActionBar (работает даже с темой NoActionBar)
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        database = AppDatabase.getDatabase(this)

        // Получаем данные, переданные с предыдущего экрана
        gameId = intent.getStringExtra("GAME_ID") ?: ""
        gameTitle = intent.getStringExtra("GAME_TITLE") ?: ""
        gameDesc = intent.getStringExtra("GAME_DESC") ?: ""
        gameImage = intent.getStringExtra("GAME_IMAGE") ?: ""
        val initialRating = intent.getIntExtra("GAME_RATING", 0)
        val initialNotes = intent.getStringExtra("GAME_NOTES") ?: ""
        isNewGame = intent.getBooleanExtra("IS_NEW_GAME", false)

        // Заголовок тулбара зависит от режима: новая игра или редактирование
        supportActionBar?.title = if (isNewGame) "Добавить в коллекцию" else "Редактировать"

        // Кнопку удаления прячем, если игра ещё не в коллекции
        binding.btnDeleteGame.visibility = if (isNewGame) View.GONE else View.VISIBLE

        // Наполняем UI данными
        binding.tvGameDetailTitle.text = gameTitle
        binding.tvGameDetailDesc.text = gameDesc
        binding.detailRatingBar.rating = initialRating.toFloat()
        binding.etDetailUserNotes.setText(initialNotes)

        Glide.with(this)
            .load(gameImage)
            .placeholder(android.R.drawable.ic_menu_gallery)
            .error(android.R.drawable.stat_notify_error)
            .into(binding.ivGameDetailCover)

        // Кнопка "Сохранить" — CREATE если новая, UPDATE если редактирование
        binding.btnSaveDetails.setOnClickListener {
            val newNotes = binding.etDetailUserNotes.text.toString().trim()

            if (newNotes.isEmpty()) {
                binding.etDetailUserNotes.error = "Напишите хотя бы короткую заметку"
                return@setOnClickListener
            }

            val gameToSave = SavedBoardGame(
                id = gameId,
                title = gameTitle,
                description = gameDesc,
                imageUrl = gameImage,
                userRating = binding.detailRatingBar.rating.toInt(),
                userNotes = newNotes
            )

            lifecycleScope.launch(Dispatchers.IO) {
                if (isNewGame) {
                    database.boardGameDao().insertGame(gameToSave)
                } else {
                    database.boardGameDao().updateGame(gameToSave)
                }
                withContext(Dispatchers.Main) {
                    val message = if (isNewGame) {
                        "$gameTitle добавлена в коллекцию!"
                    } else {
                        "Изменения сохранены!"
                    }
                    Toast.makeText(this@MaiCollectionActivity, message, Toast.LENGTH_SHORT).show()
                    finish()
                }
            }
        }

        // Кнопка "Удалить" — DELETE, только для игр уже в коллекции
        binding.btnDeleteGame.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Удалить игру?")
                .setMessage("«$gameTitle» будет удалена из вашей коллекции.")
                .setPositiveButton("Удалить") { _, _ ->
                    val gameToDelete = SavedBoardGame(
                        id = gameId,
                        title = gameTitle,
                        description = gameDesc,
                        imageUrl = gameImage
                    )
                    lifecycleScope.launch(Dispatchers.IO) {
                        database.boardGameDao().deleteGame(gameToDelete)
                        withContext(Dispatchers.Main) {
                            Toast.makeText(
                                this@MaiCollectionActivity,
                                "$gameTitle удалена из коллекции",
                                Toast.LENGTH_SHORT
                            ).show()
                            finish()
                        }
                    }
                }
                .setNegativeButton("Отмена", null)
                .show()
        }
    }

    // Кнопка назад в тулбаре
    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}