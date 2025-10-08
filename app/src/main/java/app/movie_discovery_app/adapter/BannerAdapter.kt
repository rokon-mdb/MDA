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
import com.bumptech.glide.Glide

class BannerAdapter(
    private val onBannerClick: (BannerItem) -> Unit = {}
) : RecyclerView.Adapter<BannerAdapter.BannerViewHolder>() {

    private val items = mutableListOf<BannerItem>()

    inner class BannerViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val bannerImage: ImageView = itemView.findViewById(R.id.bannerImage)
        private val bannerTitle: TextView = itemView.findViewById(R.id.bannerTitle)

        fun bind(item: BannerItem) {
            // Load image using Glide, Coil, or Picasso
            Glide.with(itemView.context)
                .load("https://image.tmdb.org/t/p/w500"+item.imageUrl)
                .into(bannerImage)

            bannerTitle.text = item.title

            itemView.setOnClickListener {
                onBannerClick(item)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BannerViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_banner, parent, false)
        return BannerViewHolder(view)
    }

    override fun onBindViewHolder(holder: BannerViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    @SuppressLint("NotifyDataSetChanged")
    fun submitList(newItems: List<BannerItem>) {
        items.clear()
        items.addAll(newItems)
        notifyDataSetChanged()
    }
}