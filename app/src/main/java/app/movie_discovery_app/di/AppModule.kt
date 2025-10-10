package app.movie_discovery_app.di

import android.content.Context
import androidx.room.Room
import app.movie_discovery_app.BuildConfig
import app.movie_discovery_app.data.repository.ApiRepository
import app.movie_discovery_app.data.repository.LocalRepository
import app.movie_discovery_app.data.source.local.MovieDao
import app.movie_discovery_app.data.source.local.MovieDataBase
import app.movie_discovery_app.data.source.network.ApiEndPoints
import app.movie_discovery_app.data.source.network.ApiService
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import okhttp3.Cache
import okhttp3.ConnectionPool
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Response
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.io.File
import java.io.IOException
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    // Moshi Converter==========================
    val moshi: Moshi = Moshi.Builder()
        .add(KotlinJsonAdapterFactory())
        .build()

    // Remote API Service Builder==========================
    @Provides
    @Singleton
    fun provideApi(okHttpClient: OkHttpClient): ApiService =
        Retrofit.Builder()
            .baseUrl(ApiEndPoints.BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(
                MoshiConverterFactory.create(moshi)
            )
            .build()
            .create(ApiService::class.java)

    // Provide OkHttpClient==========================
    @Provides
    @Singleton
    fun provideOkHttpClient(): OkHttpClient {

        // Timeout settings: These can be adjusted based on specific use cases.
        val connectTimeout = 30L  // 30 seconds for connection timeout.
        val writeTimeout = 60L   // 60 seconds for write timeout.
        val readTimeout = 60L    // 60 seconds for read timeout.

        // Logging Interceptor=============================
        val loggingInterceptor = HttpLoggingInterceptor().apply {
            level = if (BuildConfig.DEBUG) HttpLoggingInterceptor.Level.BODY
            else HttpLoggingInterceptor.Level.NONE
        }

        // Header Interceptor===============================
        val headerInterceptor = Interceptor { chain ->
            val request = chain.request().newBuilder()
                .addHeader("Cache-Control", "no-cache")
                .addHeader("Content-Type", "application/json")
                .addHeader("Accept", "application/json")
                .build()
            chain.proceed(request)
        }

        val retryInterceptor = Interceptor { chain ->
            var response: Response? = null
            var tryCount = 0
            val maxRetries = 1  // Retry 3 times for failed network requests
            val backoffTime = 3L  // 3 seconds between retries (with exponential backoff)

            while (tryCount < maxRetries) {
                response?.close() // Ensure previous response is closed

                response = try {
                    chain.proceed(chain.request())
                } catch (e: Exception) {
                    if (tryCount < maxRetries - 1) {
                        tryCount++
                        Thread.sleep(backoffTime * tryCount)  // Exponential backoff
                        continue
                    } else {
                        throw e
                    }
                }

                if (response.isSuccessful) {
                    return@Interceptor response
                }

                tryCount++
            }

            response ?: throw IOException("Max retries reached")
        }

        // Cache configuration (use a more appropriate directory on Android)
        val cacheDir = File("cache_dir") // Update this to context.cacheDir on Android
        val cacheSize = 10L * 1024 * 1024 // 10 MB
        val cache = Cache(cacheDir, cacheSize)

        // Build OkHttpClient ==============================
        return OkHttpClient.Builder()
            .addInterceptor(retryInterceptor)  // Add retry logic
            .connectTimeout(connectTimeout, TimeUnit.SECONDS)
            .writeTimeout(writeTimeout, TimeUnit.SECONDS)
            .readTimeout(readTimeout, TimeUnit.SECONDS)
            .retryOnConnectionFailure(true)
            .addInterceptor(headerInterceptor)
            .addNetworkInterceptor(loggingInterceptor)
            .followRedirects(true)
            .followSslRedirects(true)
            .cache(cache)
            .connectionPool(ConnectionPool(5, 5, TimeUnit.MINUTES)) // Keep-Alive for 5 minutes
            .build()
    }


    // Provide Gson Builder==========================
    @Provides
    @Singleton
    fun provideGson(): Gson = GsonBuilder().create()

    // Generic function to provide repositories and remove redundant code============
    private inline fun <reified T : Any> provideRemoteRepository(api: ApiService): T =
        T::class.java.getConstructor(ApiService::class.java).newInstance(api)

    // Remote Repository Provider==========================================
    @Provides
    @Singleton
    fun provideApiRepository(api: ApiService) = provideRemoteRepository<ApiRepository>(api)


    /********************==========================*******************
    *  Local Repository Access===================
    * */

    @Provides
    @Singleton
    fun provideDatabase(    // Local Room Database Provider====================
        @ApplicationContext context: Context
    ): MovieDataBase {
        return Room.databaseBuilder(
            context,
            MovieDataBase::class.java,
            "app_database.db"
        ).build()
    }


    @Provides
    @Singleton
    fun provideMovieDao(database: MovieDataBase): MovieDao {  // Local Dao Provider====================
        return database.movieDao()
    }

    // Local Repository Provider Generic Class==========================================
    private inline fun <reified T : Any> provideLocalRepository(dao: MovieDao): T =
        T::class.java.getConstructor(
            MovieDao::class.java
        ).newInstance(dao)

    // Local Repository Provider==========================================
    @Provides
    @Singleton
    fun provideLocalRepository(dao: MovieDao) = provideLocalRepository<LocalRepository>(dao)
}
