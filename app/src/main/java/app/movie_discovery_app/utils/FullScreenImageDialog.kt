package app.movie_discovery_app.utils

import android.app.Dialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.view.WindowManager
import androidx.fragment.app.DialogFragment
import app.movie_discovery_app.R
import app.movie_discovery_app.data.source.network.ApiEndPoints
import app.movie_discovery_app.databinding.DialogFullScreenImageBinding
import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.DiskCacheStrategy

class FullScreenImageDialog : DialogFragment() {

    companion object {
        private const val ARG_IMAGE_URL = "image_url"

        fun newInstance(imageUrl: String): FullScreenImageDialog {
            val args = Bundle()
            args.putString(ARG_IMAGE_URL, imageUrl)
            val fragment = FullScreenImageDialog()
            fragment.arguments = args
            return fragment
        }
    }

    private var _binding: DialogFullScreenImageBinding? = null
    private val binding get() = _binding!!

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val dialog = super.onCreateDialog(savedInstanceState)
        dialog.window?.requestFeature(Window.FEATURE_NO_TITLE)
        return dialog
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = DialogFullScreenImageBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val imageUrl = arguments?.getString(ARG_IMAGE_URL) ?: ""

        // Load image
        Glide.with(this)
            .load(ApiEndPoints.IMAGE_BASE_URL + imageUrl)
            .diskCacheStrategy(DiskCacheStrategy.AUTOMATIC)
            .placeholder(R.drawable.poster_placeholder)
            .error(R.drawable.poster_placeholder)
            .into(binding.fullscreenImage)

        binding.btnClose.setOnClickListener {
            dismiss()
        }

        // Close on background click
        view.setOnClickListener {
            dismiss()
        }

        // Prevent closing when clicking on image
        binding.fullscreenImage.setOnClickListener {
            // Do nothing or add zoom functionality
        }
    }

    override fun onStart() {
        super.onStart()
        dialog?.window?.setLayout(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT
        )
    }
}