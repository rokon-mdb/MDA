package app.movie_discovery_app.data.model

data class MovieImageList(
    val backdrops: List<MovieImage>? = null,
    val id: Int? = 0,
    val logos: List<MovieImage>? = null,
    val posters: List<MovieImage>? = null
) {
    data class MovieImage(
        val aspect_ratio: Double? = 0.0,
        val file_path: String? = "",
        val height: Int? = 0,
        val iso_3166_1: String? = "",
        val iso_639_1: String? = "",
        val vote_average: Double? = 0.0,
        val vote_count: Int? = 0,
        val width: Int? = 0
    )
}