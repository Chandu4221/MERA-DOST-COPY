package com.meradost.ui.root.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.DialogFragment
import com.meradost.BuildConfig
import com.meradost.databinding.FragmentProfileImagePopupDialogBinding
import com.meradost.libs.imageLoader.ImageLoader
import com.meradost.ui.utils.createInitialsDrawable
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class ProfileImagePopupDialogFragment : DialogFragment() {

    // TAG
    private val TAG = this::class.java.simpleName

    // VIEW BINDING
    private var _binding: FragmentProfileImagePopupDialogBinding? = null
    private val binding get() = _binding!!

    @Inject
    lateinit var imageLoader: ImageLoader

    private var imageUrl: String? = null
    private var username: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            imageUrl = it.getString(ARG_IMAGE_URL)
            username = it.getString(ARG_USERNAME)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = FragmentProfileImagePopupDialogBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // SET USER IMAGE
        if (imageUrl.isNullOrEmpty()) {
            username?.let {
                val initials = it.first().uppercaseChar().toString()
                val initialsDrawable = createInitialsDrawable(requireContext(), initials)
                binding.popupProfileImage.setImageDrawable(initialsDrawable)
            }
        } else {
            val imageUrl = "${BuildConfig.IMAGE_BASE_URL}images/${imageUrl}"
            imageLoader.loadImage(imageUrl, binding.popupProfileImage)
        }

    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        private const val ARG_IMAGE_URL = "imageUrl"
        private const val ARG_USERNAME = "username"

        @JvmStatic
        fun newInstance(imageUrl: String?, username: String) =
            ProfileImagePopupDialogFragment().apply {
                arguments = Bundle().apply {
                    putString(ARG_IMAGE_URL, imageUrl)
                    putString(ARG_USERNAME, username)
                }
            }
    }

}