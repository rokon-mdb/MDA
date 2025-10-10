package app.movie_discovery_app.view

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
import app.movie_discovery_app.R
import app.movie_discovery_app.adapter.MoviesAdapter
import app.movie_discovery_app.data.model.Movie
import app.movie_discovery_app.data.model.MovieEntity
import app.movie_discovery_app.databinding.FragmentSearchBinding
import app.movie_discovery_app.databinding.FragmentSplashScreenBinding
import app.movie_discovery_app.viewmodel.ApiViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.launch
import kotlin.getValue
import kotlin.text.isNullOrEmpty
import kotlin.text.trim

@AndroidEntryPoint
class SearchFragment: Fragment() {
    private var _binding: FragmentSearchBinding? = null
    private val binding get() = _binding!!

    private val apiViewModel: ApiViewModel by viewModels()
    private val searchAdapter: MoviesAdapter = MoviesAdapter(this::onMovieClick)
    private val searchItems: MutableList<Movie> = mutableListOf()
    private var searchTotalPage = 1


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

        // set on text change============
        binding.etSearch.doAfterTextChanged { editable ->
            val query = editable?.toString()?.trim()
            if (!query.isNullOrEmpty()) {
                apiViewModel.searchMovies(query, 1)
            }
            /* else {
//                showRecentSearches()
            }*/
        }

    }

    override fun onResume() {
        super.onResume()

    }

    override fun onDestroyView() {
        super.onDestroyView()

        _binding = null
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
                                searchItems.addAll(it)
                            }
                        }
                }
            }
        }
    }

}