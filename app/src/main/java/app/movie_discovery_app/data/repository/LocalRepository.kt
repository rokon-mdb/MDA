package app.movie_discovery_app.data.repository

import android.util.Log
import androidx.core.app.NotificationCompat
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

    // get favorite movies from database========================
    fun getFavoriteMovies(): Flow<List<MovieEntity>> {
        return dao.getFavoriteMovies()
    }

    // insert favorite movie into database========================
    suspend fun insertFavoriteMovies(movieEntity: MovieEntity): Resource<String> {
        return try {
            dao.insertMovies(movieEntity)
//            true
            Resource.SuccessMessage(message = "Success")
        } catch (e: Exception) {
            Log.e("favorite_tag", "insertFavoriteMovies: Error: ${e.message}")
//            false
            Resource.Error(
                message = e.message ?: "An unknown error occurred"
            )
        }
    }

    // delete favorite movie by movie_id from database========================
    suspend fun deleteFavoriteMovies(movieId: Int): Resource<String> {
        return try {
            dao.deleteMovieById(movieId)
//            true
            Resource.SuccessMessage(message = "Success")
        } catch (e: Exception) {
            Log.e("favorite_tag", "deleteFavoriteMovies: Error: ${e.message}")
//            false
            Resource.Error(
                message = e.message ?: "An unknown error occurred"
            )
        }
    }

}