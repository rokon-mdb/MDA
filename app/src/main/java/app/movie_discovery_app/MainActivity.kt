package app.movie_discovery_app

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import app.movie_discovery_app.connectivity.NetworkConnection
import app.movie_discovery_app.databinding.ActivityMainBinding
import app.movie_discovery_app.viewmodel.ApiViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding

    private val apiViewModel: ApiViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        apiCall()
    }

    private fun apiCall() {
        // call the home page api for early loading================================

        var count = 0
        var delayTime = 0L
        lifecycleScope.launch {
            // Trending Movie Api Call
            while (true) {
                count += 1
                if (NetworkConnection.isInternetAvailable()) {
                    apiViewModel.getTrendingMovies(1)
                    // Popular Movie Api Call
                    apiViewModel.getPopularMovies(1)
                    apiViewModel.getTopRatedMovies(1)
                    apiViewModel.getUpcomingMovies(1)

                    break
                }
                if (count >= 15) count = 15
                delayTime = (2000 * count).toLong()
                delay(delayTime)
            }
        }
    }

    public fun changeBackground(color: Int) {
        binding.main.setBackgroundColor(color)
    }

}