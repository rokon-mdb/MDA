package app.movie_descovery_app.data.source.network

import app.movie_descovery_app.BuildConfig
import app.movie_descovery_app.data.model.MovieList
import retrofit2.http.GET
import retrofit2.http.Query

interface ApiService {

    @GET(ApiEndPoints.TRENDING_MOVIES)
    suspend fun getTrendingMovies(
        @Query("api_key") apiKey: String = BuildConfig.API_KEY,
        @Query("page") page: Int,
    ): Resource<MovieList>

    fun searchMovies(query: String, page: Int) {
//        TODO("Not yet implemented")
    }

}