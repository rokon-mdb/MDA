package app.movie_discovery_app.data.source.network

import app.movie_discovery_app.BuildConfig
import app.movie_discovery_app.data.model.MovieDetails
import app.movie_discovery_app.data.model.MovieImageList
import app.movie_discovery_app.data.model.MovieList
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface ApiService {

    // Trending Movie Api Call==================================================================
    @GET(ApiEndPoints.TRENDING_MOVIES)
    suspend fun getTrendingMovies(
        @Query("api_key") apiKey: String = BuildConfig.API_KEY,
        @Query("page") page: Int,
    ): MovieList

    // Popular Movie Api Call==================================================================
    @GET(ApiEndPoints.POPULAR_MOVIES)
    suspend fun getPopularMovies(
        @Query("api_key") apiKey: String = BuildConfig.API_KEY,
        @Query("page") page: Int,
    ): MovieList

    // Top Rated Movie Api Call==================================================================
    @GET(ApiEndPoints.TOP_RATED_MOVIES)
    suspend fun getTopRatedMovie(
        @Query("api_key") apiKey: String = BuildConfig.API_KEY,
        @Query("page") page: Int,
    ): MovieList

    // Upcoming Movie Api Call==================================================================
    @GET(ApiEndPoints.UPCOMING_MOVIES)
    suspend fun getUpcomingMovie(
        @Query("api_key") apiKey: String = BuildConfig.API_KEY,
        @Query("page") page: Int,
    ): MovieList

    // Search Movie Api Call==================================================================
    @GET(ApiEndPoints.SEARCH_MOVIES)
    suspend fun searchMovies(
        @Query("api_key") apiKey: String = BuildConfig.API_KEY,
        @Query("query") query: String,
        @Query("page") page: Int
    ) : MovieList

    // Movie Details Api Call==================================================================
    @GET(ApiEndPoints.MOVIE_DETAILS)
    suspend fun getMovieDetails(
        @Path("movie_id") movieId: Int,
        @Query("api_key") apiKey: String = BuildConfig.API_KEY,
    ): MovieDetails

    // Movie Images Api Call==================================================================
    @GET(ApiEndPoints.MOVIE_IMAGES)
    suspend fun getMovieImages(
        @Path("movie_id") movieId: Int,
        @Query("api_key") apiKey: String = BuildConfig.API_KEY,
    ): MovieImageList

}