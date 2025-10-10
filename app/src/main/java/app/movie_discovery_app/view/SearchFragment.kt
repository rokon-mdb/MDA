package app.movie_discovery_app.view

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import app.movie_discovery_app.R
import app.movie_discovery_app.databinding.FragmentSearchBinding
import app.movie_discovery_app.databinding.FragmentSplashScreenBinding
import app.movie_discovery_app.viewmodel.ApiViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.getValue
import kotlin.text.isNullOrEmpty
import kotlin.text.trim

class SearchFragment: Fragment() {
    private var _binding: FragmentSearchBinding? = null
    private val binding get() = _binding!!

    private val apiViewModel: ApiViewModel by viewModels()


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        _binding = FragmentSearchBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.etSearch.doAfterTextChanged { editable ->
            val query = editable?.toString()?.trim()
            if (!query.isNullOrEmpty()) {
                apiViewModel.searchMovies(query, 1)
            } else {
//                showRecentSearches()
            }
        }

    }

    override fun onResume() {
        super.onResume()

    }

    override fun onDestroyView() {
        super.onDestroyView()

        _binding = null
    }
}