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
import androidx.navigation.fragment.findNavController
import androidx.viewpager2.widget.ViewPager2
import app.movie_discovery_app.R
import app.movie_discovery_app.adapter.BannerAdapter
import app.movie_discovery_app.adapter.MoviesAdapter
import app.movie_discovery_app.data.model.BannerItem
import app.movie_discovery_app.data.model.Movie
import app.movie_discovery_app.data.model.MovieList
import app.movie_discovery_app.databinding.FragmentHomeBinding
import app.movie_discovery_app.viewmodel.ApiViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.delay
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
    private var popularPage = 1
    private var favoritePage = 1
    private var tvPage = 1
    private var autoScrolling = true

    private val bannerItems: MutableList<BannerItem> = mutableListOf()
    private val trendingItems: MutableList<Movie> = mutableListOf()
    private val popularItems: MutableList<Movie> = mutableListOf()
    private val favoriteItems: MutableList<Movie> = mutableListOf()
    private val tvItems: MutableList<Movie> = mutableListOf()
    private val bannerAdapter: BannerAdapter = BannerAdapter(this::onBannerClick)
    private val trendingAdapter: MoviesAdapter = MoviesAdapter(this::onMovieClick)
    private val popularAdapter: MoviesAdapter = MoviesAdapter(this::onMovieClick)
    private val favoriteAdapter: MoviesAdapter = MoviesAdapter(this::onMovieClick)
    private val tvAdapter: MoviesAdapter = MoviesAdapter(this::onMovieClick)

    private fun onBannerClick(bannerItem: BannerItem) {
//        Log.i(TAG, "onBannerClick: ")
    }

    private fun onMovieClick(item: Movie) {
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

        inItView()
        setAdapters()

        apiViewModel.getTrendingMovies(trendingPage)
        apiViewModel.getPopularMovies(popularPage)

        collectMovieData()
        binding.btnSearch.setOnClickListener {
            findNavController().navigate(R.id.action_homeFragment_to_searchFragment)
        }

    }

    override fun onResume() {
        super.onResume()

        // Auto-slide functionality
        setupAutoSlide()
    }

    private fun inItView() {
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
        binding.trendingCategory.categoryName.text = resources.getString(R.string.trending)
        binding.popularCategory.categoryName.text = resources.getString(R.string.popular)
        binding.favoriteCategory.categoryName.text = resources.getString(R.string.favorite)
        binding.tvCategory.categoryName.text = resources.getString(R.string.tv)

        binding.progressBar.visibility = View.VISIBLE
    }

    private fun setAdapters() {
        binding.viewPager.adapter = bannerAdapter
        binding.trendingCategory.rvCategoryMovie.adapter = trendingAdapter
        binding.popularCategory.rvCategoryMovie.adapter = popularAdapter
        binding.favoriteCategory.rvCategoryMovie.adapter = favoriteAdapter
        binding.tvCategory.rvCategoryMovie.adapter = tvAdapter
    }

    private fun collectMovieData() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    apiViewModel.trendingMovieResp
                        .filterNotNull()
                        .collect { movieList ->
                            movieList.results?.let {
                                trendingItems.addAll(it)
                                favoriteItems.addAll(it)
                                tvItems.addAll(it)
                                updateMovies()

                                // Update Banner Items
                                if (trendingPage == 1)
                                    updateBanner(it)
                            }
                        }
                }
                launch {
                    apiViewModel.popularMovieResp
                        .filterNotNull()
                        .collect { movieList ->
                            movieList.results?.let {
                                Log.i("API_TAG", "getPopularMovies: api call: $it")

                                popularItems.addAll(it)
                                updatePopularMovies()
                            }
                        }
                }
            }
        }
    }

    private fun updateBanner(movieList: List<Movie>) {
        val sorted = movieList.sortedByDescending { it.popularity }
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


    private fun updateMovies() {
        if (trendingItems.isEmpty()) {
            binding.trendingCategory.noItemFound.visibility = View.VISIBLE
            binding.trendingCategory.rvCategoryMovie.visibility = View.GONE
        } else {
            binding.trendingCategory.noItemFound.visibility = View.GONE
            binding.trendingCategory.rvCategoryMovie.visibility = View.VISIBLE
        }
        trendingAdapter.submitList(trendingItems)
        favoriteAdapter.submitList(favoriteItems)
        tvAdapter.submitList(tvItems)

        binding.progressBar.visibility = View.GONE
    }

    private fun updatePopularMovies() {
        if (popularItems.isEmpty()) {
            binding.popularCategory.noItemFound.visibility = View.VISIBLE
            binding.popularCategory.rvCategoryMovie.visibility = View.GONE
        } else {
            binding.popularCategory.noItemFound.visibility = View.GONE
            binding.popularCategory.rvCategoryMovie.visibility = View.VISIBLE
        }
        popularAdapter.submitList(popularItems)

        binding.progressBar.visibility = View.GONE
    }

}