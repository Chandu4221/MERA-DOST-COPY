package com.meradost.ui.root.fragments

import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.FileProvider
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import androidx.navigation.ui.AppBarConfiguration
import androidx.navigation.ui.setupWithNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.PagerSnapHelper
import androidx.recyclerview.widget.RecyclerView
import com.meradost.databinding.FragmentPostUploadPreviewBinding
import com.meradost.libs.exoPlayerManager.ExoPlayerManager
import com.meradost.libs.imageLoader.ImageLoader
import com.meradost.ui.root.adapters.postUploadPreviewAdapter.PostUploadItem
import com.meradost.ui.root.adapters.postUploadPreviewAdapter.PostUploadPreviewAdapter
import com.meradost.ui.utils.percentOf
import com.meradost.viewModels.post.PostViewModel
import com.yalantis.ucrop.UCrop
import dagger.hilt.android.AndroidEntryPoint
import java.io.File
import javax.inject.Inject

@AndroidEntryPoint
class PostUploadPreviewFragment : Fragment() {

    // TAG
    private val TAG = this::class.java.simpleName

    // VIEW BINDING
    private var _binding: FragmentPostUploadPreviewBinding? = null
    private val binding get() = _binding!!

    @Inject
    lateinit var imageLoader: ImageLoader

    // EXOPLAYER MANAGER
    private lateinit var exoPlayerManager: ExoPlayerManager<String>

    // POST UPLOAD PREVIEW ADAPTER
    private lateinit var postUploadPreviewAdapter: PostUploadPreviewAdapter

    // POST VIEW MODEL
    private val postViewModel: PostViewModel by activityViewModels()

    // Track the clicked item's ID
    private var clickedItemId: String? = null

    // CROP IMAGE LAUNCHER
    private val cropImageLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            when (result.resultCode) {
                AppCompatActivity.RESULT_OK -> {
                    result.data?.let { data ->
                        val resultUri = UCrop.getOutput(data)
                        resultUri?.let { fileUri ->
                            val file = File(fileUri.path!!)
                            val contentUri = FileProvider.getUriForFile(
                                requireContext(),
                                "${requireContext().packageName}.provider",
                                file
                            )
                            Log.d(TAG, "Converted to content URI: $contentUri")

                            val clickedItem =
                                postViewModel.pickedUpMediaItems.value?.find { it.id == clickedItemId }
                            clickedItem?.let { item ->
                                postViewModel.updateCroppedMediaItem(item.id, contentUri)
                            }
                        }

                    }

                }

                UCrop.RESULT_ERROR -> {
                    result.data?.let { data ->
                        val cropError = UCrop.getError(data)
                        Log.e(TAG, "Crop error: $cropError")
                        Toast.makeText(context, "Error cropping image", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        _binding = FragmentPostUploadPreviewBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        // CREATE PLAYER POOL
        exoPlayerManager =
            ExoPlayerManager(context = requireContext(), initialPoolSize = 3, maxPoolSize = 5)

        setupAppBar()
        setupPostUploadPreviewAdapter()

        // OBSERVE POST VIEW MODEL PICKUP ITEMS
        postViewModel.pickedUpMediaItems.observe(viewLifecycleOwner) { items ->
            Log.d(TAG, "onViewCreated: $items")
            postUploadPreviewAdapter.updateItems(items)
        }

        // CLICK LISTENER
        binding.proceedToNextBtn.setOnClickListener {
            findNavController().navigate(PostUploadPreviewFragmentDirections.actionNavigationPostUploadPreviewToPostCreateFragment())
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        // SHUTDOWN EXOPLAYER
        exoPlayerManager.releaseAllPlayers()
        binding.postUploadPreviewRecyclerView.adapter = null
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


    private fun setupPostUploadPreviewAdapter() {
        postUploadPreviewAdapter = PostUploadPreviewAdapter(
            items = emptyList(),
            imageLoader = imageLoader,
            exoPlayerManager = exoPlayerManager,
            onImageClick = {
                startImageCrop(it)
            }
        )
        val previewLayoutManager = object : LinearLayoutManager(context, HORIZONTAL, false) {
            override fun checkLayoutParams(lp: RecyclerView.LayoutParams): Boolean {
                lp.width = 85 percentOf width
                return true
            }
        }

        binding.postUploadPreviewRecyclerView.apply {
            adapter = postUploadPreviewAdapter
            layoutManager = previewLayoutManager
            // Add SnapHelper for snapping behavior
            val snapHelper = PagerSnapHelper()
            snapHelper.attachToRecyclerView(this)
        }
    }


    // Function to start cropping
    fun startImageCrop(item: PostUploadItem) {
        Log.d(TAG, "startImageCrop ${item.id}")
        clickedItemId = item.id
        val sourceUri = item.uri
        val imagesDir = File(requireContext().cacheDir, "images")
        imagesDir.mkdirs()
        val destinationFile = File(imagesDir, "cropped_${System.currentTimeMillis()}.jpg")
        val destinationUri = Uri.fromFile(destinationFile)

        val intent = UCrop.of(sourceUri, destinationUri)
            .withAspectRatio(1f, 1f) // Optional: set desired aspect ratio
            .withMaxResultSize(1080, 1080) // Optional: set max size
            .getIntent(requireContext())

        // Launch the cropping activity using the launcher
        cropImageLauncher.launch(intent)
    }

}