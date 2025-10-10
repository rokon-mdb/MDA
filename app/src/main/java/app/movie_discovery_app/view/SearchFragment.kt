package app.movie_discovery_app.view

import android.annotation.SuppressLint
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import app.movie_discovery_app.MainActivity
import app.movie_discovery_app.R
import app.movie_discovery_app.adapter.MoviesAdapter
import app.movie_discovery_app.adapter.SearchMoviesAdapter
import app.movie_discovery_app.connectivity.NetworkConnection
import app.movie_discovery_app.data.model.Movie
import app.movie_discovery_app.data.model.MovieEntity
import app.movie_discovery_app.databinding.FragmentSearchBinding
import app.movie_discovery_app.databinding.FragmentSplashScreenBinding
import app.movie_discovery_app.utils.Utils
import app.movie_discovery_app.viewmodel.ApiViewModel
import com.google.android.material.internal.ViewUtils.hideKeyboard
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.launch
import kotlin.getValue
import kotlin.text.isNullOrEmpty
import kotlin.text.trim

@AndroidEntryPoint
class SearchFragment : Fragment() {
    private var _binding: FragmentSearchBinding? = null
    private val binding get() = _binding!!

    private val apiViewModel: ApiViewModel by viewModels()
    private val searchAdapter: SearchMoviesAdapter = SearchMoviesAdapter(this::onMovieClick)
    private val searchItems: MutableList<Movie> = mutableListOf()
    private var searchTotalPage = 1
    private var searchPage = 1
    private var searchQuery = ""
    private var typeFlag = false
    private var searchJob: Job? = null


    // Movie onClick listener
    private fun onMovieClick(item: Movie) {
        item.id?.let { navigateToMovieDetails(it) }
    }

    // Navigate to movie details fragment
    private fun navigateToMovieDetails(movieId: Int) {

        findNavController().navigate(
            R.id.action_searchFragment_to_movieDetailsFragment,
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
        _binding = FragmentSearchBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // collect search movie data
        collectMovieData()

        // set search list adapter
        binding.rvSearchMovieList.adapter = searchAdapter
        binding.btnBack.setOnClickListener {
            findNavController().popBackStack()
        }

        // set on text change============
        setSearchQuery()

        initScrollListener()
    }

    override fun onResume() {
        super.onResume()
        (requireActivity() as MainActivity).changeBackground(resources.getColor(R.color.purple_500, null))
    }

    override fun onDestroyView() {
        super.onDestroyView()

        searchJob?.cancel()
        _binding = null
    }


    // set search query ======================================
    private fun setSearchQuery() {

        binding.etSearch.doAfterTextChanged { editable ->
            val query = editable?.toString()?.trim()
            typeFlag = true
            if (!query.isNullOrEmpty()) {
                searchJob?.cancel()
                searchJob = lifecycleScope.launch {
                    delay(5_00) // Wait 500ms after typing stops

                    // Only proceed if fragment is still active and query hasn't changed
                    if (isAdded && query == binding.etSearch.text?.toString()?.trim()) {
                        Log.i("query_tag", "Searching: $query")
                        searchQuery = query
                        searchPage = 1
                        if(NetworkConnection.isInternetAvailable()) {
                            apiViewModel.searchMovies(searchQuery, searchPage)
                        }else{
                            Utils.showShortToast(requireContext(), getString(R.string.no_internet))
                        }
                    }
                }
            } else {
                // Clear results when query is empty
                searchQuery = ""
            }
        }
    }

    // Collect Movie Data======================================
    private fun collectMovieData() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    apiViewModel.searchMovieResp
                        .filterNotNull()
                        .collect { movieList ->
                            searchTotalPage = movieList.total_pages ?: 0
                            movieList.results?.let {
                                if (searchPage == 1) searchItems.clear()
                                searchItems.addAll(it)

                                searchAdapter.submitList(searchItems)
                                emptyListCheck()
                            }
                        }
                }
            }
        }
    }

    // check search result list is empty or not ======================================
    private fun emptyListCheck() {
        if (searchItems.isEmpty()){
            binding.tvNotFound.visibility = View.VISIBLE
        }else{
            binding.tvNotFound.visibility = View.GONE
        }
    }


    // set pagination listener ======================================
    private fun initScrollListener() {
        var isScrolling = false

        binding.rvSearchMovieList.apply {
            val rvLayoutManager = layoutManager as LinearLayoutManager

            addOnScrollListener(object :
                RecyclerView.OnScrollListener() {
                @SuppressLint("RestrictedApi")
                override fun onScrollStateChanged(recyclerView: RecyclerView, newState: Int) {
                    super.onScrollStateChanged(recyclerView, newState)
                    isScrolling = newState == RecyclerView.SCROLL_STATE_DRAGGING ||
                            newState == RecyclerView.SCROLL_STATE_SETTLING
                    if (typeFlag) {
                        hideKeyboard(binding.etSearch)
                        typeFlag = false
                    }
                }

                override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                    super.onScrolled(recyclerView, dx, dy)

                    if (dy > 0 && isScrolling) { // Scroll down and user is scrolling
                        val totalItemCount = rvLayoutManager.itemCount
                        val lastVisibleItemPosition = rvLayoutManager.findLastVisibleItemPosition()

                        // Load more items when the last visible item is near the end
                        if (lastVisibleItemPosition >= totalItemCount - 6) { // 6 items from right
                            isScrolling = false
                            searchPage += 1
                            if (searchPage <= searchTotalPage)
                                apiViewModel.searchMovies(searchQuery, searchPage)
                        }
                    }
                }
            })
        }
    }

}