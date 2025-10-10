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

    @Query("SELECT * FROM movieEntity ORDER BY updated_at DESC")
    fun getFavoriteMovies(): Flow<List<MovieEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMovies(movieEntity: MovieEntity)//: Long

    @Delete
    suspend fun deleteUser(movieEntity: MovieEntity)

    @Query("DELETE FROM movieEntity")
    suspend fun deleteAllUsers()

    @Query("SELECT * FROM movieEntity WHERE id = :id")
    suspend fun getMovieById(id: Int): MovieEntity

    @Query("DELETE FROM movieEntity WHERE id = :id")
    suspend fun deleteMovieById(id: Int)//: Int

}