package com.trimrio.boardgametracker.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.trimrio.boardgametracker.data.model.BoardGame
import com.trimrio.boardgametracker.databinding.ItemBoardGameBinding

class BoardGameAdapter(
    private var games: List<BoardGame> = emptyList(),
    private val onItemClick: (BoardGame) -> Unit
) : RecyclerView.Adapter<BoardGameAdapter.GameViewHolder>() {

    fun updateData(newGames: List<BoardGame>) {
        this.games = newGames
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): GameViewHolder {
        val binding = ItemBoardGameBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return GameViewHolder(binding)
    }

    override fun onBindViewHolder(holder: GameViewHolder, position: Int) {
        holder.bind(games[position], onItemClick)
    }

    override fun getItemCount(): Int = games.size

    // Слово val без private, чтобы CatalogActivity имела доступ
    class GameViewHolder(val binding: ItemBoardGameBinding) : RecyclerView.ViewHolder(binding.root) {

        fun bind(game: BoardGame, onItemClick: (BoardGame) -> Unit) {
            binding.tvGameTitle.text = game.title
            binding.tvGameGenre.text = game.description ?: "Нет описания"
            binding.tvGamePlayers.text = "Доступно в каталоге"

            Glide.with(binding.root.context)
                .load(game.imageUrl)
                .placeholder(android.R.drawable.ic_menu_gallery)
                .error(android.R.drawable.stat_notify_error)
                .into(binding.ivGameCover)

            binding.root.setOnClickListener {
                onItemClick(game)
            }
        }
    }
}