package app.movie_discovery_app.data.source.network

import app.movie_discovery_app.BuildConfig
import app.movie_discovery_app.data.model.MovieDetails
import app.movie_discovery_app.data.model.MovieList
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface ApiService {

    @GET(ApiEndPoints.TRENDING_MOVIES)
    suspend fun getTrendingMovies(
        @Query("api_key") apiKey: String = BuildConfig.API_KEY,
        @Query("page") page: Int,
    ): MovieList

    @GET(ApiEndPoints.POPULAR_MOVIES)
    suspend fun getPopularMovies(
        @Query("api_key") apiKey: String = BuildConfig.API_KEY,
        @Query("page") page: Int,
    ): MovieList

    @GET(ApiEndPoints.SEARCH_MOVIES)
    fun searchMovies(
        @Query("api_key") apiKey: String = BuildConfig.API_KEY,
        @Query("query") query: String,
        @Query("page") page: Int
    ) : MovieList

    @GET(ApiEndPoints.MOVIE_DETAILS)
    fun getMovieDetails(
        @Query("api_key") apiKey: String = BuildConfig.API_KEY,
        @Path("movie_id") movieId: Int
    ) : MovieDetails

}