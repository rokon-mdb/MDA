package app.movie_discovery_app.data.source.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import app.movie_discovery_app.data.model.MovieEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MovieDao {

    // get favorite movies from database========================
    @Query("SELECT * FROM movieEntity ORDER BY updated_at DESC")
    fun getFavoriteMovies(): Flow<List<MovieEntity>>

    // insert favorite movie into database========================
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMovies(movieEntity: MovieEntity)//: Long

    // delete all favorite movie from database========================
    @Query("DELETE FROM movieEntity")
    suspend fun deleteAllMovies()

    // get favorite movie by movie_id from database========================
    @Query("SELECT * FROM movieEntity WHERE id = :id")
    suspend fun getMovieById(id: Int): MovieEntity

    // delete favorite movie by movie_id from database========================
    @Query("DELETE FROM movieEntity WHERE id = :id")
    suspend fun deleteMovieById(id: Int)//: Int

}