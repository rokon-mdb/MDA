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
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.viewpager2.widget.ViewPager2
import app.movie_discovery_app.MainActivity
import app.movie_discovery_app.R
import app.movie_discovery_app.adapter.BannerAdapter
import app.movie_discovery_app.adapter.FavoriteMoviesAdapter
import app.movie_discovery_app.adapter.MoviesAdapter
import app.movie_discovery_app.data.model.BannerItem
import app.movie_discovery_app.data.model.Movie
import app.movie_discovery_app.data.model.MovieEntity
import app.movie_discovery_app.databinding.FragmentHomeBinding
import app.movie_discovery_app.viewmodel.ApiViewModel
import app.movie_discovery_app.viewmodel.LocalViewModel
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

    private val apiViewModel: ApiViewModel by activityViewModels()
    private val localViewModel: LocalViewModel by activityViewModels()

    private var trendingPage = 1
    private var trendingTotalPage = 1
    private var popularPage = 1
    private var popularTotalPage = 1
    private var favoritePage = 1
    private var topRatedPage = 1
    private var topRatedTotalPage = 1

    private var upcomingPage = 1
    private var upcomingTotalPage = 1
    private var autoScrolling = true

    private val bannerItems: MutableList<BannerItem> = mutableListOf()
    private val trendingItems: MutableList<Movie> = mutableListOf()
    private val popularItems: MutableList<Movie> = mutableListOf()
    private val topRatedItems: MutableList<Movie> = mutableListOf()
    private val upcomingItems: MutableList<Movie> = mutableListOf()
    private val favoriteItems: MutableList<MovieEntity> = mutableListOf()
//    private val tvItems: MutableList<Movie> = mutableListOf()
    private val bannerAdapter: BannerAdapter = BannerAdapter(this::onBannerClick)
    private val trendingAdapter: MoviesAdapter = MoviesAdapter(this::onMovieClick)
    private val popularAdapter: MoviesAdapter = MoviesAdapter(this::onMovieClick)
    private val topRatedAdapter: MoviesAdapter = MoviesAdapter(this::onMovieClick)
    private val upcomingAdapter: MoviesAdapter = MoviesAdapter(this::onMovieClick)
    private val favoriteAdapter: FavoriteMoviesAdapter = FavoriteMoviesAdapter(this::onMovieClick)
//    private val tvAdapter: MoviesAdapter = MoviesAdapter(this::onMovieClick)

    // Banner onClick listener
    private fun onBannerClick(bannerItem: BannerItem) {
        bannerItem.id?.let { navigateToMovieDetails(it) }
    }

    // Movie onClick listener
    private fun onMovieClick(item: Movie) {
        item.id?.let { navigateToMovieDetails(it) }
    }

    // Favorite Movie onClick listener
    private fun onMovieClick(item: MovieEntity) {
        item.id?.let { navigateToMovieDetails(it) }
    }


    // Navigate to movie details fragment
    private fun navigateToMovieDetails(movieId: Int) {

        findNavController().navigate(
            R.id.action_homeFragment_to_movieDetailsFragment,
            Bundle().apply {
                putInt(getString(R.string.movieId), movieId)
            }
        )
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

        // init view
        inItView()
        // set adapter
        setAdapters()

        // get favorite movies from database
        localViewModel.getFavoriteMovies()

        // collect viewModel movie data
        collectMovieData()

        // onClick Listener=============

        binding.btnSearch.setOnClickListener {
            findNavController().navigate(R.id.action_homeFragment_to_searchFragment)
        }

    }

    override fun onResume() {
        super.onResume()

        // Auto-slide functionality
        setupAutoSlide()

        (requireActivity() as MainActivity).changeBackground(resources.getColor(R.color.purple_500, null))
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
        binding.topRatedCategory.categoryName.text = resources.getString(R.string.top_rated)
        binding.upcomingCategory.categoryName.text = resources.getString(R.string.upcoming)

        binding.progressBar.visibility = View.VISIBLE
    }

    private fun setAdapters() {
        binding.viewPager.adapter = bannerAdapter
        binding.trendingCategory.rvCategoryMovie.adapter = trendingAdapter
        binding.popularCategory.rvCategoryMovie.adapter = popularAdapter
        binding.favoriteCategory.rvCategoryMovie.adapter = favoriteAdapter
        binding.topRatedCategory.rvCategoryMovie.adapter = topRatedAdapter
        binding.upcomingCategory.rvCategoryMovie.adapter = upcomingAdapter

        initScrollListener()
    }

    private fun initScrollListener() {
        var isTrendingScrolling = false
        var isPopularScrolling = false
        var isTopRatedScrolling = false
        var isUpcomingScrolling = false

        binding.trendingCategory.rvCategoryMovie.apply {
            val rvLayoutManager = layoutManager as LinearLayoutManager

            addOnScrollListener(object :
                RecyclerView.OnScrollListener() {
                override fun onScrollStateChanged(recyclerView: RecyclerView, newState: Int) {
                    super.onScrollStateChanged(recyclerView, newState)
                    isTrendingScrolling = newState == RecyclerView.SCROLL_STATE_DRAGGING ||
                            newState == RecyclerView.SCROLL_STATE_SETTLING
                }

                override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                    super.onScrolled(recyclerView, dx, dy)

                    if (dx > 0 && isTrendingScrolling) { // Scroll down and user is scrolling
                        val totalItemCount = rvLayoutManager.itemCount
                        val lastVisibleItemPosition = rvLayoutManager.findLastVisibleItemPosition()

                        // Load more items when the last visible item is near the end
                        if (lastVisibleItemPosition >= totalItemCount - 6) { // 6 items from right
                            isTrendingScrolling = false
                            trendingPage += 1
                            if (trendingPage <= trendingTotalPage)
                                apiViewModel.getTrendingMovies(trendingPage)
                            Log.d(
                                "pagination_tag",
                                "Loading more data, trending page: $trendingPage"
                            )
                        }
                    }
                }
            })
        }

        binding.popularCategory.rvCategoryMovie.apply {
            val rvLayoutManager = layoutManager as LinearLayoutManager

            addOnScrollListener(object :
                RecyclerView.OnScrollListener() {
                override fun onScrollStateChanged(recyclerView: RecyclerView, newState: Int) {
                    super.onScrollStateChanged(recyclerView, newState)
                    isPopularScrolling = newState == RecyclerView.SCROLL_STATE_DRAGGING ||
                            newState == RecyclerView.SCROLL_STATE_SETTLING
                }

                override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                    super.onScrolled(recyclerView, dx, dy)

                    if (dx > 0 && isPopularScrolling) { // Scroll down and user is scrolling
                        val totalItemCount = rvLayoutManager.itemCount
                        val lastVisibleItemPosition = rvLayoutManager.findLastVisibleItemPosition()

                        // Load more items when the last visible item is near the end
                        if (lastVisibleItemPosition >= totalItemCount - 6) { // 6 items from right
                            isPopularScrolling = false
                            popularPage += 1
                            if (popularPage <= popularTotalPage)
                                apiViewModel.getTrendingMovies(popularPage)
                            Log.d("pagination_tag", "Loading more data, popular page: $popularPage")
                        }
                    }
                }
            })
        }

        binding.topRatedCategory.rvCategoryMovie.apply {
            val rvLayoutManager = layoutManager as LinearLayoutManager

            addOnScrollListener(object :
                RecyclerView.OnScrollListener() {
                override fun onScrollStateChanged(recyclerView: RecyclerView, newState: Int) {
                    super.onScrollStateChanged(recyclerView, newState)
                    isTopRatedScrolling = newState == RecyclerView.SCROLL_STATE_DRAGGING ||
                            newState == RecyclerView.SCROLL_STATE_SETTLING
                }

                override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                    super.onScrolled(recyclerView, dx, dy)

                    if (dx > 0 && isTopRatedScrolling) { // Scroll down and user is scrolling
                        val totalItemCount = rvLayoutManager.itemCount
                        val lastVisibleItemPosition = rvLayoutManager.findLastVisibleItemPosition()

                        // Load more items when the last visible item is near the end
                        if (lastVisibleItemPosition >= totalItemCount - 6) { // 6 items from right
                            isTopRatedScrolling = false
                            topRatedPage += 1
                            if (topRatedPage <= topRatedTotalPage)
                                apiViewModel.getTopRatedMovies(topRatedPage)
                        }
                    }
                }
            })
        }

        binding.upcomingCategory.rvCategoryMovie.apply {
            val rvLayoutManager = layoutManager as LinearLayoutManager

            addOnScrollListener(object :
                RecyclerView.OnScrollListener() {
                override fun onScrollStateChanged(recyclerView: RecyclerView, newState: Int) {
                    super.onScrollStateChanged(recyclerView, newState)
                    isUpcomingScrolling = newState == RecyclerView.SCROLL_STATE_DRAGGING ||
                            newState == RecyclerView.SCROLL_STATE_SETTLING
                }

                override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                    super.onScrolled(recyclerView, dx, dy)

                    if (dx > 0 && isUpcomingScrolling) { // Scroll down and user is scrolling
                        val totalItemCount = rvLayoutManager.itemCount
                        val lastVisibleItemPosition = rvLayoutManager.findLastVisibleItemPosition()

                        // Load more items when the last visible item is near the end
                        if (lastVisibleItemPosition >= totalItemCount - 6) { // 6 items from right
                            isUpcomingScrolling = false
                            upcomingPage += 1
                            if (upcomingPage <= upcomingTotalPage)
                                apiViewModel.getUpcomingMovies(upcomingPage)
                        }
                    }
                }
            })
        }
    }

    // Collect Movie Data
    private fun collectMovieData() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                // Trending Movie Api Data Collect
                launch {
                    apiViewModel.trendingMovieResp
                        .filterNotNull()
                        .collect { movieList ->
                            trendingTotalPage = movieList.total_pages ?: 0
                            movieList.results?.let {
                                if (trendingPage == 1) trendingItems.clear()

                                trendingItems.addAll(it)
                                updateTrendingMovies()

                                // Update Banner Items
                                if (trendingPage == 1)
                                    updateBanner(it)
                            }
                        }
                }
                // Popular Movie Api Data Collect
                launch {
                    apiViewModel.popularMovieResp
                        .filterNotNull()
                        .collect { movieList ->
                            movieList.results?.let {
                                Log.i("API_TAG", "getPopularMovies: api call: $it")
                                popularTotalPage = movieList.total_pages ?: 0
                                if (popularPage == 1) popularItems.clear()
                                popularItems.addAll(it)
                                updatePopularMovies()
                            }
                        }
                }
                // Top Rated Movie Api Data Collect
                launch {
                    apiViewModel.topRatedMovieResp
                        .filterNotNull()
                        .collect { movieList ->
                            movieList.results?.let {
                                Log.i("API_TAG", "topRatedMovieResp: api call: $it")
                                topRatedTotalPage = movieList.total_pages ?: 0
                                if (topRatedPage == 1) topRatedItems.clear()
                                topRatedItems.addAll(it)
                                updateTopRatedMovies()
                            }
                        }
                }
                // Upcoming Movie Api Data Collect
                launch {
                    apiViewModel.upcomingMovieResp
                        .filterNotNull()
                        .collect { movieList ->
                            movieList.results?.let {
                                Log.i("API_TAG", "upcomingMovieResp: api call: $it")
                                upcomingTotalPage = movieList.total_pages ?: 0
                                if (upcomingPage == 1) upcomingItems.clear()
                                upcomingItems.addAll(it)
                                updateUpcomingMovies()
                            }
                        }
                }
                // Favorite Movie Data Collect from Database
                launch {
                    localViewModel.favoriteMovieList
                        .filterNotNull()
                        .collect { movieList ->
                            favoriteItems.clear()
                            favoriteItems.addAll(movieList)
                            updateFavoriteMovies()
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


    private fun updateTrendingMovies() {
        checkEmptyList()
        trendingAdapter.submitList(trendingItems)
        binding.progressBar.visibility = View.GONE
    }

    private fun checkEmptyList() {
        binding.trendingCategory.apply {
            if (trendingItems.isEmpty()) {
                noItemFound.visibility = View.VISIBLE
                rvCategoryMovie.visibility = View.GONE
            } else {
                noItemFound.visibility = View.GONE
                rvCategoryMovie.visibility = View.VISIBLE
            }
        }

        binding.popularCategory.apply {
            if (popularItems.isEmpty()) {
                noItemFound.visibility = View.VISIBLE
                rvCategoryMovie.visibility = View.GONE
            } else {
                noItemFound.visibility = View.GONE
                rvCategoryMovie.visibility = View.VISIBLE
            }
        }

        binding.favoriteCategory.apply {
            if (favoriteItems.isEmpty()) {
                noItemFound.visibility = View.VISIBLE
                rvCategoryMovie.visibility = View.GONE
            } else {
                noItemFound.visibility = View.GONE
                rvCategoryMovie.visibility = View.VISIBLE
            }
        }

        binding.topRatedCategory.apply {
            if (topRatedItems.isEmpty()) {
                noItemFound.visibility = View.VISIBLE
                rvCategoryMovie.visibility = View.GONE
            } else {
                noItemFound.visibility = View.GONE
                rvCategoryMovie.visibility = View.VISIBLE
            }
        }

        binding.upcomingCategory.apply {
            if (upcomingItems.isEmpty()) {
                noItemFound.visibility = View.VISIBLE
                rvCategoryMovie.visibility = View.GONE
            } else {
                noItemFound.visibility = View.GONE
                rvCategoryMovie.visibility = View.VISIBLE
            }
        }
    }

    private fun updatePopularMovies() {
        checkEmptyList()
        popularAdapter.submitList(popularItems)
        binding.progressBar.visibility = View.GONE
    }

    private fun updateTopRatedMovies() {
        checkEmptyList()
        topRatedAdapter.submitList(topRatedItems)
        binding.progressBar.visibility = View.GONE
    }

    private fun updateUpcomingMovies() {
        checkEmptyList()
        upcomingAdapter.submitList(upcomingItems)
        binding.progressBar.visibility = View.GONE
    }

    private fun updateFavoriteMovies() {
        checkEmptyList()
        favoriteAdapter.submitList(favoriteItems)
        binding.progressBar.visibility = View.GONE
    }

}