package app.movie_discovery_app.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.movie_discovery_app.data.model.MovieDetails
import app.movie_discovery_app.data.model.MovieImageList
import app.movie_discovery_app.data.model.MovieList
import app.movie_discovery_app.data.repository.ApiRepository
import app.movie_discovery_app.data.source.network.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ApiViewModel @Inject constructor(
    private val repository: ApiRepository
) : ViewModel() {

    private val _loading = MutableStateFlow(false)
    val loading: StateFlow<Boolean>
        get() = _loading

    private val _errorMsg = MutableStateFlow<String?>(null)
    val errorMsg: StateFlow<String?>
        get() = _errorMsg

    // Trending Movie Api Response==================================================================
    private val _trendingMovieResp = MutableStateFlow<MovieList?>(null)
    val trendingMovieResp: StateFlow<MovieList?> get() = _trendingMovieResp

    // Popular Movie Api Response==================================================================
    private val _popularMovieResp = MutableStateFlow<MovieList?>(null)
    val popularMovieResp: StateFlow<MovieList?> get() = _popularMovieResp

    // Popular Movie Api Response==================================================================
    private val _topRatedMovieResp = MutableStateFlow<MovieList?>(null)
    val topRatedMovieResp: StateFlow<MovieList?> get() = _topRatedMovieResp

    // Popular Movie Api Response==================================================================
    private val _upcomingMovieResp = MutableStateFlow<MovieList?>(null)
    val upcomingMovieResp: StateFlow<MovieList?> get() = _upcomingMovieResp

    // Search Movie Api Response==================================================================
    private val _searchMovieResp = MutableStateFlow<MovieList?>(null)
    val searchMovieResp: StateFlow<MovieList?> get() = _searchMovieResp

    // Movie Details Api Response==================================================================
    private val _movieDetailsResp = MutableStateFlow<MovieDetails?>(null)
    val movieDetailsResp: StateFlow<MovieDetails?> get() = _movieDetailsResp

    // Movie Images Api Response==================================================================
    private val _movieImagesResp = MutableStateFlow<MovieImageList?>(null)
    val movieImagesResp: StateFlow<MovieImageList?> get() = _movieImagesResp

    // Trending Movie Api Call==================================================================
    fun getTrendingMovies(page: Int) = viewModelScope.launch(Dispatchers.IO) {
        try {
            when (val resource = repository.getTrendingMovies(page)) {

                is Resource.Error -> {
                    _errorMsg.value = resource.message
                }

                is Resource.Loading -> {
                    _loading.value = true
                }

                is Resource.Success -> {
                    _trendingMovieResp.value = resource.data
                }

                else -> {}
            }
        } catch (e: Exception) {
            Log.e("API_TAG", "getTrendingMovies: api call error: $e")
        }
    }

    // Popular Movie Api Call==================================================================
    fun getPopularMovies(page: Int) = viewModelScope.launch(Dispatchers.IO) {
        try {
            when (val resource = repository.getPopularMovies(page)) {

                is Resource.Error -> {
                    _errorMsg.value = resource.message
                }

                is Resource.Loading -> {
                    _loading.value = true
                }

                is Resource.Success -> {
                    _popularMovieResp.value = resource.data

                    Log.i("API_TAG", "getTrendingMovies: api call, vm: ${resource.data}")
                }

                else -> {}
            }

        } catch (e: Exception) {
            Log.e("API_TAG", "getPopularMovies: api call error: $e")
        }
    }

    // Top Rated Movie Api Call==================================================================
    fun getTopRatedMovies(page: Int) = viewModelScope.launch(Dispatchers.IO) {
        try {
            when (val resource = repository.getTopRatedMovies(page)) {

                is Resource.Error -> {
                    _errorMsg.value = resource.message
                }

                is Resource.Loading -> {
                    _loading.value = true
                }

                is Resource.Success -> {
                    _topRatedMovieResp.value = resource.data
                }

                else -> {}
            }

        } catch (e: Exception) {
            Log.e("API_TAG", "getTopRatedMovies: api call error: $e")
        }
    }

    // Upcoming Movie Api Call==================================================================
    fun getUpcomingMovies(page: Int) = viewModelScope.launch(Dispatchers.IO) {
        try {
            when (val resource = repository.getUpcomingMovies(page)) {

                is Resource.Error -> {
                    _errorMsg.value = resource.message
                }

                is Resource.Loading -> {
                    _loading.value = true
                }

                is Resource.Success -> {
                    _upcomingMovieResp.value = resource.data
                }

                else -> {}
            }

        } catch (e: Exception) {
            Log.e("API_TAG", "getTopRatedMovies: api call error: $e")
        }
    }

    // Search Movie Api Call==================================================================
    fun searchMovies(query: String, page: Int) = viewModelScope.launch(Dispatchers.IO) {
        try {
            when (val resource = repository.searchMovies(query, page)) {

                is Resource.Error -> {
                    _errorMsg.value = resource.message
                }

                is Resource.Loading -> {
                    _loading.value = true
                }

                is Resource.Success -> {
                    _searchMovieResp.value = resource.data

                    Log.i("API_TAG", "searchMovies: api call, vm: ${resource.data}")
                }

                else -> {}
            }

        } catch (e: Exception) {
            Log.e("API_TAG", "searchMovies: api call error: $e")
        }
    }

    // Movie Details Api Call==================================================================
    fun getMovieDetails(movieId: Int) = viewModelScope.launch(Dispatchers.IO) {
        try {
            when (val resource = repository.getMovieDetails(movieId)) {

                is Resource.Error -> {
                    _errorMsg.value = resource.message
                }

                is Resource.Loading -> {
                    _loading.value = true
                }

                is Resource.Success -> {
                    _movieDetailsResp.value = resource.data

                    Log.i("API_TAG", "getMovieDetails: api call, vm: ${resource.data}")
                }

                else -> {}
            }

        } catch (e: Exception) {
            Log.e("API_TAG", "getMovieDetails: api call error: $e")
        }
    }

    // Movie Details Api Call==================================================================
    fun getMovieImages(movieId: Int) = viewModelScope.launch(Dispatchers.IO) {
        try {
            when (val resource = repository.getMovieImages(movieId)) {

                is Resource.Error -> {
                    _errorMsg.value = resource.message
                }

                is Resource.Loading -> {
                    _loading.value = true
                }

                is Resource.Success -> {
                    _movieImagesResp.value = resource.data
                }

                else -> {}
            }

        } catch (e: Exception) {
            Log.e("API_TAG", "getMovieDetails: api call error: $e")
        }
    }


}