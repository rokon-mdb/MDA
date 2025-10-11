package app.movie_discovery_app.adapter

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import app.movie_discovery_app.R
import app.movie_discovery_app.data.model.BannerItem
import app.movie_discovery_app.data.model.Movie
import app.movie_discovery_app.data.source.network.ApiEndPoints
import app.movie_discovery_app.databinding.ItemMovieBinding
import app.movie_discovery_app.databinding.ItemSearchMovieBinding
import app.movie_discovery_app.utils.Utils
import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.DiskCacheStrategy

class SearchMoviesAdapter(
    private val onMovieClick: (Movie) -> Unit = {}
) : RecyclerView.Adapter<SearchMoviesAdapter.MovieViewHolder>() {

    private val items = mutableListOf<Movie>()

    inner class MovieViewHolder(val itemViewBinding: ItemSearchMovieBinding) :
        RecyclerView.ViewHolder(itemViewBinding.root) {
        @SuppressLint("DefaultLocale")
        fun bind(item: Movie) {

            Glide.with(itemView.context)
                .load(ApiEndPoints.IMAGE_BASE_URL + item.poster_path)
                .diskCacheStrategy(DiskCacheStrategy.AUTOMATIC)
                .placeholder(R.drawable.poster_placeholder)
                .error(R.drawable.poster_placeholder)
                .into(itemViewBinding.movieImage)

            itemViewBinding.movieTitle.text = item.title
            var temp = "Rating: ${String.format("%.1f", item.vote_average)}/10"
            itemViewBinding.movieRating.text = temp
            temp = "*" + Utils.getCountryName(item.original_language ?: "")
            itemViewBinding.language.text = temp
            temp = "Release: ${item.release_date}"
            itemViewBinding.releaseDate.text = temp
            itemViewBinding.originalTitle.text = item.original_title


            // onClick Listener=============
            itemView.setOnClickListener {
                onMovieClick(item)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MovieViewHolder {
        val binding = ItemSearchMovieBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return MovieViewHolder(binding)
    }

    override fun onBindViewHolder(holder: MovieViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    @SuppressLint("NotifyDataSetChanged")
    fun submitList(newItems: List<Movie>) {
        items.clear()
        items.addAll(newItems)
        notifyDataSetChanged()
    }
}