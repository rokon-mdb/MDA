package app.movie_discovery_app.data.repository

import android.util.Log
import app.movie_discovery_app.data.model.MovieEntity
import app.movie_discovery_app.data.source.local.MovieDao
import app.movie_discovery_app.data.source.network.Resource
import dagger.hilt.android.scopes.ActivityScoped
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

@ActivityScoped
class LocalRepository @Inject constructor(
    private val dao: MovieDao
) {

    fun getFavoriteMovies(): Resource<Flow<List<MovieEntity>>> {
        return try {
            val response = dao.getFavoriteMovies()
            Resource.Success(response)
        } catch (e: Exception) {
            Log.e("favorite_tag", "getTrendingMovies: Error: ${e.message}")

            Resource.Error(
                message = e.message ?: "An unknown error occurred"
            )
        }
    }

    suspend fun insertFavoriteMovies(movieEntity: MovieEntity) {
        try {
            val response = dao.insertMovies(movieEntity)
            Resource.Success(response)
        } catch (e: Exception) {
            Log.e("favorite_tag", "getTrendingMovies: Error: ${e.message}")

            Resource.Error(
                message = e.message ?: "An unknown error occurred"
            )
        }
    }

}