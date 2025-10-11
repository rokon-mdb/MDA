package app.movie_discovery_app.adapter

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import app.movie_discovery_app.R
import app.movie_discovery_app.data.model.BannerItem
import app.movie_discovery_app.data.source.network.ApiEndPoints
import app.movie_discovery_app.databinding.ItemBannerBinding
import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.DiskCacheStrategy

class BannerAdapter(
    private val onBannerClick: (BannerItem) -> Unit = {}
) : RecyclerView.Adapter<BannerAdapter.BannerViewHolder>() {

    private val items = mutableListOf<BannerItem>()

    inner class BannerViewHolder(val itemViewBinding: ItemBannerBinding) :
        RecyclerView.ViewHolder(itemViewBinding.root) {
        fun bind(item: BannerItem) {
            // Load image using Glide, Coil, or Picasso
            Glide.with(itemView.context)
                .load(ApiEndPoints.IMAGE_BASE_URL + item.imageUrl)
                .diskCacheStrategy(DiskCacheStrategy.AUTOMATIC)
                .placeholder(R.drawable.poster_placeholder)
                .error(R.drawable.poster_placeholder)
                .into(itemViewBinding.bannerImage)

            itemViewBinding.bannerTitle.text = item.title

            // onClick Listener=============
            itemView.setOnClickListener {
                onBannerClick(item)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BannerViewHolder {
        val binding = ItemBannerBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return BannerViewHolder(binding)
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