package app.movie_discovery_app.view

import android.annotation.SuppressLint
import android.content.Intent
import android.graphics.ColorFilter
import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import app.movie_discovery_app.R
import app.movie_discovery_app.data.model.MovieDetails
import app.movie_discovery_app.data.source.network.ApiEndPoints
import app.movie_discovery_app.databinding.FragmentMovieDetailsBinding
import app.movie_discovery_app.viewmodel.ApiViewModel
import com.bumptech.glide.Glide
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.launch
import androidx.core.net.toUri
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import app.movie_discovery_app.MainActivity
import app.movie_discovery_app.data.model.MovieEntity
import app.movie_discovery_app.utils.Utils
import app.movie_discovery_app.viewmodel.LocalViewModel
import com.bumptech.glide.load.engine.DiskCacheStrategy

@AndroidEntryPoint
class MovieDetailsFragment : Fragment(), View.OnClickListener {

    private var _binding: FragmentMovieDetailsBinding? = null
    private val binding get() = _binding!!

    private val apiViewModel: ApiViewModel by viewModels()
    private val localViewModel: LocalViewModel by activityViewModels()
    private var movieId: Int = 0
    private var movieTitle: String = ""
    private var favoriteFlag = false
    private var websiteUrl: String? = null
    private var movieDetailsData: MovieDetails? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            movieId = it.getInt(getString(R.string.movieId), 0)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        _binding = FragmentMovieDetailsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        if (movieId == 0) {
            Utils.showShortToast(requireContext(), getString(R.string.movie_not_found))
        }

        Log.i("movie_tag", "onViewCreated: movieId: $movieId")

        // Movie details api call ==================================================================
        apiViewModel.getMovieDetails(movieId)

        // Collect viewModel data ==================================================================
        collectMovieData()

        // Set click listeners ==================================================================
        onClickFunction()

        binding.progressBar.visibility = View.VISIBLE
    }

    override fun onResume() {
        super.onResume()

        (requireActivity() as MainActivity).changeBackground(
            resources.getColor(
                R.color.black,
                null
            )
        )
    }

    override fun onDestroy() {
        super.onDestroy()
        _binding = null
    }

    // set click listeners ==================================================================
    private fun onClickFunction() {
        binding.detailsLayout.backButton.setOnClickListener(this)
        binding.detailsLayout.favoriteButton.setOnClickListener(this)
        binding.detailsLayout.movieHomePage.setOnClickListener(this)
        binding.detailsLayout.moreImages.setOnClickListener(this)
    }

    // Collect viewModel data ==================================================================
    private fun collectMovieData() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                // Collect Movie details api call data===================
                launch {
                    apiViewModel.movieDetailsResp
                        .filterNotNull()
                        .collect { movieDetails ->
                            movieDetailsData = movieDetails
                            updateMovieDetails(movieDetails)
                        }
                }
                // Collect favorite movie list data===================
                launch {
                    localViewModel.favoriteMovieList
                        .filterNotNull()
                        .collect { favoriteMovieList ->
                            favoriteFlag = favoriteMovieList.any { it.id == movieId }
                            if (favoriteFlag) {
                                binding.detailsLayout.favoriteButton.setColorFilter(
                                    ContextCompat.getColor(requireContext(), R.color.red)
                                )
                            } else {
                                binding.detailsLayout.favoriteButton.setColorFilter(
                                    ContextCompat.getColor(requireContext(), R.color.gray)
                                )
                            }
                        }
                }
            }
        }
    }

    // Update UI with movie details data ===================================
    @SuppressLint("DefaultLocale")
    private fun updateMovieDetails(movieDetails: MovieDetails) {

        var temp = ""

        binding.detailsLayout.apply {
            this@MovieDetailsFragment.movieTitle = movieDetails.original_title ?: ""
            movieTitle.text = movieDetails.title
            originalTitle.text = movieDetails.original_title
            overview.text = movieDetails.overview
            releaseDate.text = movieDetails.release_date
            language.text = Utils.getCountryName(movieDetails.original_language ?: "")

            // make a good formation of large revenue number==============
            temp = if (movieDetails.revenue != null) {
                "$" + Utils.largeNumberFormat(movieDetails.revenue)
            } else {
                "-"
            }
            revenueCount.text = temp

            temp = "${movieDetails.runtime} min"
            duration.text = temp

            // show movie rating=======================
            movieRating.text = movieDetails.vote_average.toString()
            temp = "${String.format("%.1f", movieDetails.vote_average)} / 10"
            voteAverage.text = temp

            voteCount.text = movieDetails.vote_count.toString()
            popularity.text = movieDetails.popularity.toString()

            Glide.with(requireContext())
                .load(ApiEndPoints.IMAGE_BASE_URL + movieDetails.backdrop_path)
                .diskCacheStrategy(DiskCacheStrategy.AUTOMATIC)
                .placeholder(R.drawable.poster_placeholder)
                .error(R.drawable.poster_placeholder)
                .into(backdropImage)

            websiteUrl = movieDetails.homepage

        }
        binding.progressBar.visibility = View.GONE
    }

    // Open Movie Official Website ===================================
    private fun openWebsite(url: String) {
        val intent = Intent(Intent.ACTION_VIEW, url.toUri())
        try {
            startActivity(intent)
        } catch (e: Exception) {
            Utils.showShortToast(requireContext(), "No browser app found")
        }
    }

    // onClick listener ==================================================================
    override fun onClick(v: View?) {
        when (v) {
            binding.detailsLayout.backButton -> {
                findNavController().popBackStack()
            }

            binding.detailsLayout.favoriteButton -> {
                if (!favoriteFlag) {
                    movieDetailsData?.let {
                        localViewModel.insertFavoriteMovies(
                            MovieEntity(
                                id = movieId,
                                title = it.title,
                                poster_path = it.poster_path,
                                vote_average = it.vote_average,
                                vote_count = it.vote_count,
                                popularity = it.popularity,
                                original_title = it.original_title
                            )
                        )
                        favoriteFlag = true
                        binding.detailsLayout.favoriteButton.setColorFilter(
                            ContextCompat.getColor(requireContext(), R.color.red)
                        )
                    }
                } else {
                    localViewModel.deleteFavoriteMovie(movieId)
                    favoriteFlag = false
                    binding.detailsLayout.favoriteButton.setColorFilter(
                        ContextCompat.getColor(requireContext(), R.color.gray)
                    )
                }
            }

            binding.detailsLayout.movieHomePage -> {
                if (!websiteUrl.isNullOrEmpty()) {
                    openWebsite(websiteUrl!!)
                } else {
                    Utils.showShortToast(requireContext(), "Website not available")
                }
            }

            binding.detailsLayout.moreImages -> {
                findNavController().navigate(
                    R.id.action_movieDetailsFragment_to_movieImagesFragment,
                    Bundle().apply {
                        putInt(getString(R.string.movieId), movieId)
                        putString(getString(R.string.movieTitle), movieTitle)
                    })
            }

        }
    }

}