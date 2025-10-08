package app.movie_discovery_app.view

import android.annotation.SuppressLint
import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import androidx.core.content.ContextCompat
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.viewpager2.widget.ViewPager2
import app.movie_discovery_app.R
import app.movie_discovery_app.adapter.BannerAdapter
import app.movie_discovery_app.data.model.BannerItem
import app.movie_discovery_app.data.model.MovieList
import app.movie_discovery_app.databinding.FragmentHomeBinding
import app.movie_discovery_app.viewmodel.ApiViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.launch
import kotlin.getValue

@AndroidEntryPoint
@SuppressLint("CustomSplashScreen")
class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private val apiViewModel: ApiViewModel by viewModels()
    private var trendingPage = 1
    private var autoScrolling = true

    private val bannerItems: MutableList<BannerItem> = mutableListOf()
    private val bannerAdapter: BannerAdapter = BannerAdapter(this::onBannerClick)

    private fun onBannerClick(bannerItem: BannerItem) {
//        Log.i(TAG, "onBannerClick: ")
    }


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)


        binding.viewPager.adapter = bannerAdapter

        // Update indicators when page changes
        binding.viewPager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                updateIndicators(position)
            }

            override fun onPageScrollStateChanged(state: Int) {
                when (state) {
                    ViewPager2.SCROLL_STATE_DRAGGING -> autoScrolling = false
                    ViewPager2.SCROLL_STATE_IDLE -> autoScrolling = true
                    ViewPager2.SCROLL_STATE_SETTLING -> {
                    }
                }
            }
        })


        apiViewModel.getTrendingMovies(trendingPage)

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                apiViewModel.leaderboardResp
                    .filterNotNull()
                    .collect { movieList ->
                        // Update UI
                        bindMovies(movieList)
                    }
            }
        }
    }

    override fun onResume() {
        super.onResume()

        // Auto-slide functionality
        setupAutoSlide()
    }

    private fun bindMovies(movieList: MovieList) {
        val sorted = movieList.results?.sortedByDescending { it.popularity }
        if (sorted != null) {
            for (movie in sorted) {
                Log.i("movie_tag", "bindMovies: popularity: ${movie.popularity}")
                if (bannerItems.size == 5) break

                bannerItems.add(
                    BannerItem(
                        id = movie.id,
                        imageUrl = movie.backdrop_path,
                        title = movie.title,
                        type = movie.media_type,
                        rating = movie.vote_average //.toString()
                    )
                )
            }
        }

        bannerAdapter.submitList(bannerItems)
        setupIndicators()

    }

    private fun setupIndicators() {
        binding.indicatorLayout.removeAllViews()
        val indicators = arrayOfNulls<ImageView>(bannerItems.size)

        for (i in bannerItems.indices) {
            indicators[i] = ImageView(requireContext()).apply {
                setImageDrawable(
                    ContextCompat.getDrawable(
                        this@HomeFragment.requireContext(),
                        if (i == 0) R.drawable.banner_active_indicator else R.drawable.banner_inactive_indicator
                    )
                )
                val params = LinearLayout.LayoutParams(
                    resources.getDimensionPixelSize(R.dimen.indicator_width),
                    resources.getDimensionPixelSize(R.dimen.indicator_height)
                )
                params.setMargins(8, 0, 8, 0)
                layoutParams = params
            }
            binding.indicatorLayout.addView(indicators[i])
        }
    }

    private fun updateIndicators(position: Int) {
        for (i in 0 until binding.indicatorLayout.childCount) {
            val imageView = binding.indicatorLayout.getChildAt(i) as ImageView
            imageView.setImageDrawable(
                ContextCompat.getDrawable(
                    this@HomeFragment.requireContext(),
                    if (i == position) R.drawable.banner_active_indicator else R.drawable.banner_inactive_indicator
                )
            )
        }
    }

    private fun setupAutoSlide() {

        lifecycleScope.launch {
            while (isResumed) {
                delay(3_000)
                Log.i("slide_tag", "setupAutoSlide: slide")
                if (autoScrolling) {
                    val currentItem = binding.viewPager.currentItem
                    val nextItem = if (currentItem == bannerItems.size - 1) 0 else currentItem + 1
                    binding.viewPager.setCurrentItem(nextItem, true)
                }
            }
        }
    }

}