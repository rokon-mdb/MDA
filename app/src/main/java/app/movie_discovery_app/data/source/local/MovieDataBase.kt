package app.movie_discovery_app.data.source.local

import androidx.room.Database
import androidx.room.RoomDatabase
import app.movie_discovery_app.data.model.MovieEntity

@Database(
    entities = [MovieEntity::class],
    version = 1,
    exportSchema = false
)
abstract class MovieDataBase : RoomDatabase() {
    abstract fun movieDao(): MovieDao
}