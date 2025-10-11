package app.movie_discovery_app.data.repository

import android.util.Log
import app.movie_discovery_app.data.model.MovieDetails
import app.movie_discovery_app.data.model.MovieImageList
import app.movie_discovery_app.data.model.MovieList
import app.movie_discovery_app.data.source.network.ApiService
import app.movie_discovery_app.data.source.network.Resource
import dagger.hilt.android.scopes.ActivityScoped
import javax.inject.Inject

@ActivityScoped
class ApiRepository @Inject constructor(
    private val api: ApiService
) {

    // Get trending movies from api========================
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

    // Get popular movies from api========================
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

    // Get popular movies from api========================
    suspend fun getTopRatedMovies(page: Int): Resource<MovieList> {
        return try {
            val response = api.getTopRatedMovie(page = page)
            Resource.Success(response)
        } catch (e: Exception) {
            Log.e("trending_tag", "getTopRatedMovies: Error: ${e.message}")

            Resource.Error(
                message = e.message ?: "An unknown error occurred"
            )
        }
    }

    // Get Upcoming movies from api========================
    suspend fun getUpcomingMovies(page: Int): Resource<MovieList> {
        return try {
            val response = api.getUpcomingMovies(page = page)
            Resource.Success(response)
        } catch (e: Exception) {
            Log.e("trending_tag", "getUpcomingMovies: Error: ${e.message}")

            Resource.Error(
                message = e.message ?: "An unknown error occurred"
            )
        }
    }

    // Search movies from api========================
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

    // Get movie details from api========================
    suspend fun getMovieDetails(movieId: Int): Resource<MovieDetails> {
        return try {
            Log.i("details_tag", "getMovieDetails: id: $movieId")

            val response = api.getMovieDetails(movieId = movieId)
            Log.i("details_tag", "getMovieDetails: id: get: ${response.id}")

            Resource.Success(response)
        } catch (e: Exception) {
            Log.e("details_tag", "getMovieDetails: Error: ${e.message}")

            Resource.Error(
                message = e.message ?: "An unknown error occurred"
            )
        }
    }

    // Get movie details from api========================
    suspend fun getMovieImages(movieId: Int): Resource<MovieImageList> {
        return try {
            Log.i("details_tag", "getMovieDetails: id: $movieId")

            val response = api.getMovieImages(movieId = movieId)
            Log.i("details_tag", "getMovieDetails: id: get: ${response.id}")

            Resource.Success(response)
        } catch (e: Exception) {
            Log.e("details_tag", "getMovieDetails: Error: ${e.message}")

            Resource.Error(
                message = e.message ?: "An unknown error occurred"
            )
        }
    }
}
