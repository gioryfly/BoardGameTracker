package com.trimrio.boardgametracker.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.trimrio.boardgametracker.data.local.SavedBoardGame
import com.trimrio.boardgametracker.databinding.ItemBoardGameBinding

class SavedGamesAdapter(
    private var games: List<SavedBoardGame>,
    private val onItemClick: (SavedBoardGame) -> Unit
) : RecyclerView.Adapter<SavedGamesAdapter.SavedViewHolder>() {

    fun updateData(newGames: List<SavedBoardGame>) {
        this.games = newGames
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SavedViewHolder {
        val binding = ItemBoardGameBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return SavedViewHolder(binding)
    }

    override fun onBindViewHolder(holder: SavedViewHolder, position: Int) {
        holder.bind(games[position], onItemClick)
    }

    override fun getItemCount(): Int = games.size

    class SavedViewHolder(val binding: ItemBoardGameBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(game: SavedBoardGame, onItemClick: (SavedBoardGame) -> Unit) {
            binding.tvGameTitle.text = game.title

            // Вместо жанра покажем личную оценку и заметку
            binding.tvGameGenre.text = "Моя оценка: ${game.userRating}/5"
            binding.tvGamePlayers.text = if (game.userNotes.isNotEmpty()) "Заметка: ${game.userNotes}" else "Нет заметок"

            Glide.with(binding.root.context)
                .load(game.imageUrl)
                .placeholder(android.R.drawable.ic_menu_gallery)
                .error(android.R.drawable.stat_notify_error)
                .into(binding.ivGameCover)

            binding.root.setOnClickListener { onItemClick(game) }
        }
    }
}