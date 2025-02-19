package com.meradost.ui.root.fragments

import android.net.Uri
import android.os.Bundle
import android.provider.OpenableColumns
import android.util.Log
import android.view.LayoutInflater
import android.view.Menu
import android.view.MenuInflater
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import androidx.navigation.ui.AppBarConfiguration
import androidx.navigation.ui.setupWithNavController
import com.meradost.R
import com.meradost.databinding.FragmentPostBinding
import com.meradost.libs.dataStore.DataStoreManager
import com.meradost.libs.imageLoader.ImageLoader
import com.meradost.libs.loadingScreen.LoadingScreenManager
import com.meradost.libs.videoLoader.VideoLoader
import com.meradost.ui.root.adapters.postUploadPreviewAdapter.MediaType
import com.meradost.ui.root.adapters.postUploadPreviewAdapter.PostUploadItem
import com.meradost.ui.utils.GetImageVideoContent
import com.meradost.viewModels.post.PostViewModel
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class PostFragment : Fragment() {
    private val TAG = this::class.java.simpleName

    // VIEW MODEL
    private val postViewModel: PostViewModel by activityViewModels()

    private lateinit var loadingScreenManager: LoadingScreenManager

    @Inject
    lateinit var dataStoreManager: DataStoreManager

    @Inject
    lateinit var imageLoader: ImageLoader

    @Inject
    lateinit var videoLoader: VideoLoader

    // VIEW BINDING
    private var _binding: FragmentPostBinding? = null
    private val binding get() = _binding!!

    private val MAX_FILE_SIZE = 5 * 1024 * 1024 // 5MB

    private val pickMedia =
        registerForActivityResult(GetImageVideoContent()) { fileUris ->
            if (fileUris.isNotEmpty()) {
                // LIST OF ALL VALID IMAGE AND VIDEO URIs
                val validUris = mutableListOf<Uri>()

                fileUris.forEach { uri ->
                    val mimeType = context?.contentResolver?.getType(uri)
                    if (mimeType?.startsWith("image/") == true || mimeType?.startsWith("video/") == true) {
                        val fileSize = getFileSizeFromUri(uri) // Assuming you have this function
                        if (fileSize <= MAX_FILE_SIZE) {
                            validUris.add(uri)
                        } else {
                            Toast.makeText(
                                requireContext(),
                                "Selected file exceeds the maximum allowed size of ${MAX_FILE_SIZE} MB",
                                Toast.LENGTH_LONG
                            ).show()
                        }
                    } else {
                        Toast.makeText(
                            requireContext(),
                            "Invalid file type selected.",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }

                if (validUris.isNotEmpty()) {
                    val postUploadItems = validUris.map { uri ->
                        val mimeType = context?.contentResolver?.getType(uri)
                        val mediaType = if (mimeType?.startsWith("image/") == true) {
                            MediaType.IMAGE
                        } else {
                            MediaType.VIDEO
                        }
                        PostUploadItem(uri = uri, mediaType = mediaType)
                    }
                    Log.d(TAG, "PREVIEW_ITEMS $postUploadItems")
                    postViewModel.setPickedMedia(items = postUploadItems)
                    findNavController().navigate(R.id.action_navigation_post_to_postUploadPreviewFragment)
                }
            }
        }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // INITIALIZE VIEW BINDING
        _binding = FragmentPostBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        loadingScreenManager = LoadingScreenManager(parentFragmentManager)
        setHasOptionsMenu(true)
        setupAppBar()

        // ON UPLOAD BUTTON CLICK
        binding.createNewPostBtn.setOnClickListener {
            // PICKS UP IMAGE AND VIDEO FILES
            pickMedia.launch("")
        }
    }

    override fun onCreateOptionsMenu(menu: Menu, inflater: MenuInflater) {
        inflater.inflate(R.menu.post_screen_menu, menu)
        super.onCreateOptionsMenu(menu, inflater)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.menu_post_create -> {
                false
            }

            else -> super.onOptionsItemSelected(item)
        }


    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }


    // SET UP APP BAR
    private fun setupAppBar() {
        (activity as? AppCompatActivity)?.setSupportActionBar(binding.toolbar)
        // Set up the toolbar
        val navController = findNavController()
        (activity as AppCompatActivity).setSupportActionBar(binding.toolbar)
        val appBarConfiguration = AppBarConfiguration(navController.graph)
        binding.toolbar.setupWithNavController(navController, appBarConfiguration)
    }

    private fun getFileSizeFromUri(uri: Uri): Long {
        val cursor = requireContext().contentResolver.query(uri, null, null, null, null)
        return if (cursor != null && cursor.moveToFirst()) {
            val sizeIndex = cursor.getColumnIndex(OpenableColumns.SIZE)
            cursor.getLong(sizeIndex)
        } else {
            0
        }.also { cursor?.close() }
    }
}