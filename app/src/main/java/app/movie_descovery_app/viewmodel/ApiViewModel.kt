package app.movie_descovery_app.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.movie_descovery_app.data.model.MovieList
import app.movie_descovery_app.data.repository.ApiRepository
import app.movie_descovery_app.data.source.network.Resource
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

    private val _loading = MutableStateFlow<Boolean>(false)
    val loading: StateFlow<Boolean>
        get() = _loading

    private val _errorMsg = MutableStateFlow<String?>(null)
    val errorMsg: StateFlow<String?>
        get() = _errorMsg

    private val _trendingMovieResp = MutableStateFlow<MovieList?>(null)
    val leaderboardResp: StateFlow<MovieList?> get() = _trendingMovieResp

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
                    Log.i("trending_tag", "getTrendingMovies: msg: ${resource.message}")
                    Log.i("trending_tag", "getTrendingMovies: data: ${resource.data}")
                }
            }

        } catch (e: Exception) {
            Log.e("API_TAG", "getLeaderboardData: api call error: $e")
        }
    }

}