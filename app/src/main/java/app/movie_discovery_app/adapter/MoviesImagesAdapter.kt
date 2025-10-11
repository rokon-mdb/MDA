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
import app.movie_discovery_app.data.model.MovieImageList
import app.movie_discovery_app.data.source.network.ApiEndPoints
import app.movie_discovery_app.databinding.ItemMovieBinding
import app.movie_discovery_app.databinding.ItemMovieImagesBinding
import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.DiskCacheStrategy

class MoviesImagesAdapter(
    private val onMovieImageClick: (imageUrl: String) -> Unit = {}
) : RecyclerView.Adapter<MoviesImagesAdapter.MovieViewHolder>() {

    private val items = mutableListOf<MovieImageList.MovieImage>()

    inner class MovieViewHolder(val itemViewBinding: ItemMovieImagesBinding) : RecyclerView.ViewHolder(itemViewBinding.root) {
        @SuppressLint("DefaultLocale")
        fun bind(item: MovieImageList.MovieImage) {

            Glide.with(itemView.context)
                .load(ApiEndPoints.IMAGE_BASE_URL + item.file_path)
                .diskCacheStrategy(DiskCacheStrategy.AUTOMATIC)
                .placeholder(R.drawable.poster_placeholder)
                .error(R.drawable.poster_placeholder)
                .into(itemViewBinding.movieImage)

            val temp = "Rating: ${String.format("%.1f", item.vote_average)}/10"
            itemViewBinding.movieRating.text = temp

            // onClick Listener=============
            itemView.setOnClickListener {
                onMovieImageClick(item.file_path ?: "")
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MovieViewHolder {
        val binding = ItemMovieImagesBinding.inflate(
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
    fun submitList(newItems: List<MovieImageList.MovieImage>) {
        items.clear()
        items.addAll(newItems)
        notifyDataSetChanged()
    }
}