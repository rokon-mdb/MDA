package app.movie_discovery_app.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.movie_discovery_app.data.model.MovieDetails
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

    private val _trendingMovieResp = MutableStateFlow<MovieList?>(null)
    val trendingMovieResp: StateFlow<MovieList?> get() = _trendingMovieResp

    private val _popularMovieResp = MutableStateFlow<MovieList?>(null)
    val popularMovieResp: StateFlow<MovieList?> get() = _popularMovieResp

    private val _searchMovieResp = MutableStateFlow<MovieList?>(null)
    val searchMovieResp: StateFlow<MovieList?> get() = _searchMovieResp

    private val _movieDetailsResp = MutableStateFlow<MovieDetails?>(null)
    val movieDetailsResp: StateFlow<MovieDetails?> get() = _movieDetailsResp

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
            }

        } catch (e: Exception) {
            Log.e("API_TAG", "getTrendingMovies: api call error: $e")
        }
    }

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

                    Log.e("API_TAG", "getTrendingMovies: api call, vm: ${resource.data}")
                }
            }

        } catch (e: Exception) {
            Log.e("API_TAG", "getPopularMovies: api call error: $e")
        }
    }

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

                    Log.e("API_TAG", "searchMovies: api call, vm: ${resource.data}")
                }
            }

        } catch (e: Exception) {
            Log.e("API_TAG", "searchMovies: api call error: $e")
        }
    }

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

                    Log.e("API_TAG", "getMovieDetails: api call, vm: ${resource.data}")
                }
            }

        } catch (e: Exception) {
            Log.e("API_TAG", "getMovieDetails: api call error: $e")
        }
    }


}