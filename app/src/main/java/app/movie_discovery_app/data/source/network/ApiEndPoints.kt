package app.movie_discovery_app.data.source.network


/*
   ● Base Url:  https://api.themoviedb.org/3
   ● Trending Movies: /trending/movie/day?api_key={API_KEY}
   ● Search Movies: /search/movie?api_key={API_KEY}&query={QUERY}
   ● Movie Details: /movie/{movie_id}?api_key={API_KEY}
   ● Movie Images: /movie/{movie_id}/images?api_key={API_KEY}
   ● Popular Movies: /movie/popular?api_key={API_KEY}
   */

object ApiEndPoints {

    const val BASE_URL = "https://api.themoviedb.org/3/"
    const val IMAGE_BASE_URL = "https://image.tmdb.org/t/p/w500"

    const val TRENDING_MOVIES = "trending/movie/day"
    const val SEARCH_MOVIES = "search/movie"
    const val MOVIE_DETAILS = "movie/{movie_id}"
    const val MOVIE_IMAGES = "movie/{movie_id}/images"
    const val POPULAR_MOVIES = "movie/popular"
    const val TOP_RATED_MOVIES = "movie/top_rated"
    const val UPCOMING_MOVIES = "movie/upcoming"

}