package app.movie_descovery_app.data.model

data class MovieList(
    val page: Int? = 0,
    val results: List<Movie>? = emptyList(),
    val total_pages: Int? = 0,
    val total_results: Int? = 0
)