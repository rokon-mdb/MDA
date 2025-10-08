package app.movie_discovery_app

import android.os.Bundle
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import app.movie_discovery_app.databinding.ActivityMainBinding
import app.movie_discovery_app.viewmodel.ApiViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : AppCompatActivity(), View.OnClickListener {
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

        /*apiViewModel.getTrendingMovies(trendingPage)

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.leaderboardResp.collect { movieList ->
                    // Update UI
                    movieList?.let {
                        bindMovies(it)
                    }
                }
            }
        }*/
//        binding.tvTrending.setOnClickListener(this)
    }

    override fun onClick(v: View?) {
        when(v){
            /*
            binding.tvTrending ->{
                apiViewModel.getTrendingMovies(1)
            }
            */
            else -> {}
        }
    }
}