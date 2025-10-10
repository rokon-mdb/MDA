package app.movie_discovery_app.data.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "movieEntity")
data class MovieEntity(
//    val backdrop_path: String? = "",
    @PrimaryKey
    val id: Int? = 0,
    val original_title: String? = "",
    val popularity: Double? = 0.0,
    val poster_path: String? = "",
    val title: String? = "",
    val vote_average: Double? = 0.0,
    val vote_count: Int? = 0,
    @ColumnInfo
    val updated_at: Long = System.currentTimeMillis()
)