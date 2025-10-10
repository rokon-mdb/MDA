package app.movie_discovery_app.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.movie_discovery_app.data.model.MovieEntity
import app.movie_discovery_app.data.model.MovieList
import app.movie_discovery_app.data.repository.ApiRepository
import app.movie_discovery_app.data.repository.LocalRepository
import app.movie_discovery_app.data.source.network.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LocalViewModel @Inject constructor(
    private val repository: LocalRepository
) : ViewModel() {

    private val _loading = MutableStateFlow(false)
    val loading: StateFlow<Boolean>
        get() = _loading

    private val _errorMsg = MutableStateFlow<String?>(null)
    val errorMsg: StateFlow<String?>
        get() = _errorMsg

    private val _favoriteMovieList = MutableStateFlow<List<MovieEntity>>(emptyList())
    val favoriteMovieList: StateFlow<List<MovieEntity>> get() = _favoriteMovieList


    init {
        getFavoriteMovies()
    }

    fun getFavoriteMovies() {
        viewModelScope.launch {
            _loading.value = true
            try {
                repository.getFavoriteMovies()
                    .catch { exception ->
                        _errorMsg.value = exception.message ?: "Error loading favorites"
                        _loading.value = false
                    }
                    .collect { movieList ->
                        _favoriteMovieList.value = movieList
                        _loading.value = false
                        _errorMsg.value = null
                        Log.i("favorite_tag", "getFavoriteMovies: ${movieList.size} movies")
                    }
            } catch (e: Exception) {
                _errorMsg.value = e.message ?: "Unknown error occurred"
                _loading.value = false
                Log.e("favorite_tag", "getFavoriteMovies: error: $e")
            }
        }
    }

    /*fun getFavoriteMovies() = viewModelScope.launch(Dispatchers.IO) {
        try {
            when (val resource = repository.getFavoriteMovies()) {

                is Resource.Error -> {
                    _errorMsg.value = resource.message
                }

                is Resource.Loading -> {
                    _loading.value = true
                }

                is Resource.Success -> {
                    _favoriteMovieList.value = resource.data as List<MovieEntity>
                    Log.i("favorite_tag", "getTrendingMovies: api: $resource.data")
                }

                else -> {}
            }

        } catch (e: Exception) {
            Log.e("favorite_tag", "getTrendingMovies: api call error: $e")
        }
    }*/

    fun insertFavoriteMovies(movieEntity: MovieEntity) = viewModelScope.launch(Dispatchers.IO) {
        try {
            when (val resource = repository.insertFavoriteMovies(movieEntity)) {

                is Resource.Error -> {
                    _errorMsg.value = resource.message
                }

                is Resource.Loading -> {
                    _loading.value = true
                }

                is Resource.Success -> {

                    Log.i("favorite_tag", "insertFavoriteMovies: api call, vm:")
                }

                is Resource.SuccessMessage -> {

                    Log.i("favorite_tag", "insertFavoriteMovies: api : message: ${resource.message}")
                }
            }

        } catch (e: Exception) {
            Log.e("favorite_tag", "getPopularMovies: api call error: $e")
        }
    }

    fun deleteFavoriteMovie(movieId: Int) = viewModelScope.launch(Dispatchers.IO) {
        try {
            when (val resource = repository.deleteFavoriteMovies(movieId)) {

                is Resource.Error -> {
                    _errorMsg.value = resource.message
                }

                is Resource.Loading -> {
                    _loading.value = true
                }

                is Resource.Success -> {

                    Log.i("favorite_tag", "insertFavoriteMovies: api call, vm:")
                }

                is Resource.SuccessMessage -> {

                    Log.i("favorite_tag", "insertFavoriteMovies: api : message: ${resource.message}")
                }
            }

        } catch (e: Exception) {
            Log.e("favorite_tag", "getPopularMovies: api call error: $e")
        }
    }
}