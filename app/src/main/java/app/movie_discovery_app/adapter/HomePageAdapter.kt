package app.movie_discovery_app.adapter

import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import app.movie_discovery_app.R
import app.movie_discovery_app.data.model.Movie
import app.movie_discovery_app.databinding.ItemHomeBannerBinding
import app.movie_discovery_app.databinding.ItemMovieBinding
/*

class HomePageAdapter (
    private val interaction: Interaction,
    private var list: List<ChannelListResponse.Live>,
    private val viewPager: ViewPager2,
    private val listener: ((
        binding: SectionPromotionalBannerBinding?
    ) -> Unit)? = null,
    private val onItemClickListener: ((live: ChannelListResponse.Live) -> Unit)? = null
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {
    private var bannerBinding: SectionPromotionalBannerBinding? = null

    companion object {
        private const val TYPE_ITEM = 0
        private const val TYPE_SLIDER = 1
    }

    override fun getItemViewType(position: Int): Int {
        return if (position == 4) TYPE_SLIDER else TYPE_ITEM
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return if (viewType == TYPE_SLIDER) {
            val bindingTwo = ItemHomeBannerBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
            bannerBinding = bindingTwo
            SliderViewHolder(bindingTwo)
        } else {
            val binding =
                ItemMovieBinding.inflate(LayoutInflater.from(parent.context), parent, false)
            ItemViewHolder(binding)
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        // Prevent IndexOutOfBoundsException
        if (position in list.indices) {
            if (holder is ItemViewHolder) {
                holder.bind(position)

                holder.itemView.setOnClickListener {
                    onItemClickListener?.invoke(list[position])
                }

                */
/*holder.itemView.setOnTouchListener { _, motionEvent ->
                    when (motionEvent.action) {
                        MotionEvent.ACTION_MOVE -> {
                            viewPager.isUserInputEnabled = true
                        }
                    }
                    false
                }*//*

            } else if (holder is SliderViewHolder) {
                holder.bindTwo(position)
            }
        }
    }


    fun submitList(list: List<Movie>) {
        this.list = list
    }

    override fun getItemCount(): Int {
        return list.size
    }

    inner class ItemViewHolder(val binding: HomeGridRowBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(position: Int) {
            val liveItem = list[position]

            // Handle host name and make it scrollable if too long
*/
/*            binding.hostName.text = liveItem.name?.let {
                if (it.length < 14) {
                    it + "                    ".substring(0, 20 - it.length)
                } else {
                    it
                }
            }
//            binding.hostName.isSelected = true

            // Load image
            liveItem.thumbnail?.let { interaction.onImageLoad(it, binding.personImage) }

            // Handle the status (active or offline)
            if (liveItem.expired_at != null){// && DateTimeConverter.isLive(liveItem.expired_at)){
                setOfflineStatus()
            } else {
                setActiveStatus()
            }

            // Set type-related properties
            when (liveItem.type) {
                LiveType.audio.name -> setProperties(icAudio, binding, R.drawable.audio, R.drawable.rv_home_item_audiio_bottom_bg, R.drawable.rv_home_item_audio_top_left_bg, "Audio")
                LiveType.party.name -> setProperties(icParty, binding, R.drawable.party, R.drawable.rv_home_item_party_bottom_bg, R.drawable.rv_home_item_party_top_left_bg, "Party")
                LiveType.multi.name -> setProperties(icMulti, binding, R.drawable.multi, R.drawable.rv_home_item_multi_bg, R.drawable.rv_home_item_multy_top_left_bg, "Multi")
                LiveType.single.name -> setProperties(icVideo, binding, R.drawable.single, R.drawable.rv_home_item_single_bottom_bg, R.drawable.rv_home_item_single_top_left_bg, "Live")
            }

            // Set streamer level and title
            binding.tvStreamerLevel.text = liveItem.streamer_title
            setUserStreamingLevel(liveItem.streamer_level, binding.ivStreamerLevel, binding.layoutStreamerType)*//*

        }
    }

    inner class SliderViewHolder(binding: SectionPromotionalBannerBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bindTwo(position: Int) {
            listener?.invoke(bannerBinding)
        }

        // val imageSlider: SliderView = itemView.findViewById(R.id.imageSlider)
    }

    interface Interaction {
        fun onImageLoad(url: String, imageView: ImageView)
    }
}*/
