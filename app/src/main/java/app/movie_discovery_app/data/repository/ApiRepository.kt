package app.movie_discovery_app.data.repository

import android.util.Log
import app.movie_discovery_app.data.model.MovieDetails
import app.movie_discovery_app.data.model.MovieList
import app.movie_discovery_app.data.source.network.ApiService
import app.movie_discovery_app.data.source.network.Resource
import dagger.hilt.android.scopes.ActivityScoped
import javax.inject.Inject

@ActivityScoped
class ApiRepository @Inject constructor(
    private val api: ApiService
) {

    suspend fun getTrendingMovies(page: Int): Resource<MovieList> {
        return try {
            val response = api.getTrendingMovies(page = page)
            Resource.Success(response)
        } catch (e: Exception) {
            Log.e("trending_tag", "getTrendingMovies: Error: ${e.message}")

            Resource.Error(
                message = e.message ?: "An unknown error occurred"
            )
        }
    }

    suspend fun getPopularMovies(page: Int): Resource<MovieList> {
        return try {
            val response = api.getPopularMovies(page = page)
            Resource.Success(response)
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
                val response = api.searchMovies(query = query, page = page)
                Resource.Success(response)
            } catch (e: Exception) {
                Resource.Error(
                    message = e.message ?: "Search failed"
                )
            }
        }) as Resource<MovieList>
    }

    suspend fun getMovieDetails(movieId: Int): Resource<MovieDetails> {
        return try {
            val response = api.getMovieDetails(movieId = movieId)
            Resource.Success(response)
        } catch (e: Exception) {
            Resource.Error(
                message = e.message ?: "Search failed"
            )
        }
    }
}
