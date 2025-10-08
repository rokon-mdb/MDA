package app.movie_discovery_app.view

import android.annotation.SuppressLint
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import app.movie_discovery_app.R
import app.movie_discovery_app.databinding.FragmentSplashScreenBinding
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@SuppressLint("CustomSplashScreen")
class SplashScreenFragment : Fragment() {

    private var _binding: FragmentSplashScreenBinding? = null
    private val binding get() = _binding!!

    private var navigateFlag = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        _binding = FragmentSplashScreenBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

//        binding.lottieAnimationView.setAnimation(R.raw.splash_screen)
        lifecycleScope.launch {
            delay(3000)
            navigateFlag = true
            findNavController().navigate(R.id.action_splashScreenFragment_to_homeFragment)
        }

    }

    override fun onResume() {
        super.onResume()

        if(navigateFlag){
            findNavController().navigate(R.id.action_splashScreenFragment_to_homeFragment)
        }
    }
}