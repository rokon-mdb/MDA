package app.movie_descovery_app.data.repository

import android.util.Log
import app.movie_descovery_app.data.model.MovieList
import app.movie_descovery_app.data.source.network.ApiService
import app.movie_descovery_app.data.source.network.Resource
import dagger.hilt.android.scopes.ActivityScoped
import javax.inject.Inject

@ActivityScoped
class ApiRepository @Inject constructor(
    private val api: ApiService
) {

    suspend fun getTrendingMovies(page: Int): Resource<MovieList> {
        return try {
            val response = api.getTrendingMovies(page = page)
            Log.i("trending_tag", "getTrendingMovies: msg: ${response.message}")
            Log.i("trending_tag", "getTrendingMovies: data: ${response.data}")
            response
        } catch (e: Exception) {
            Log.e("trending_tag", "getTrendingMovies: Error: ${e.message}")

            Resource.Error(
                message = e.message ?: "An unknown error occurred"
            )
        }
    }

    suspend fun searchMovies(query: String, page: Int): Resource<MovieList> {
        return (if (query.isBlank()) {
            Resource.Error("Search query cannot be empty")
        } else {
            try {
                val response = api.searchMovies(query, page)
                Resource.Success(response)
            } catch (e: Exception) {
                Resource.Error(
                    message = e.message ?: "Search failed"
                )
            }
        }) as Resource<MovieList>
    }
}
