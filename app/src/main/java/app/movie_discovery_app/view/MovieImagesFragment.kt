package app.movie_discovery_app.view

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import app.movie_discovery_app.R
import app.movie_discovery_app.adapter.MoviesImagesAdapter
import app.movie_discovery_app.data.model.MovieImageList
import app.movie_discovery_app.databinding.FragmentMovieImagesBinding
import app.movie_discovery_app.databinding.FragmentSplashScreenBinding
import app.movie_discovery_app.utils.FullScreenImageDialog
import app.movie_discovery_app.viewmodel.ApiViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.launch
import kotlin.getValue


@AndroidEntryPoint
class MovieImagesFragment : Fragment() {

    private var _binding: FragmentMovieImagesBinding? = null
    private val binding get() = _binding!!

    private val apiViewModel: ApiViewModel by viewModels()

    private var movieImagesRes: MovieImageList? = null
    private var movieImagesList: MutableList<MovieImageList.MovieImage> = mutableListOf()

    var movieId = 0
    var movieTitle = ""
    private var movieImagesAdapter: MoviesImagesAdapter = MoviesImagesAdapter(::onMovieImageClick)

    private fun onMovieImageClick(imageUrl: String) {
        // Handle movie image click
        val dialog = FullScreenImageDialog.newInstance(imageUrl)
        dialog.show(parentFragmentManager, "fullscreen_image")
    }


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            movieId = it.getInt(getString(R.string.movieId), 0)
            movieTitle = it.getString(getString(R.string.movieTitle), "")
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        _binding = FragmentMovieImagesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.tvTitle.text = movieTitle
        binding.rvMovieImages.adapter = movieImagesAdapter


        binding.btnBack.setOnClickListener {
            findNavController().popBackStack()
        }

        apiViewModel.getMovieImages(movieId)

        collectMovieImageData()
    }

    override fun onResume() {
        super.onResume()

    }

    override fun onDestroy() {
        super.onDestroy()

        _binding = null
    }


    // Collect viewModel data ==================================================================
    private fun collectMovieImageData() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                // Collect Movie details api call data===================
                launch {
                    apiViewModel.movieImagesResp
                        .filterNotNull()
                        .collect { movieDetails ->
                            movieImagesRes = movieDetails
                            updateMovieImages()
                        }
                }
            }
        }
    }

    private fun updateMovieImages() {
        movieImagesRes?.let {
            movieImagesList.addAll(it.posters ?: listOf())
            movieImagesList.addAll(it.backdrops ?: listOf())
            movieImagesList.addAll(it.logos ?: listOf())
        }
        movieImagesAdapter.submitList(movieImagesList)
    }
}