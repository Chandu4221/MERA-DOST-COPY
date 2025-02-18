package com.meradost.ui.root.fragments

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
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
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.NavOptions
import androidx.navigation.fragment.findNavController
import androidx.navigation.ui.AppBarConfiguration
import androidx.navigation.ui.setupWithNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.chip.Chip
import com.meradost.R
import com.meradost.config.AppConstants
import com.meradost.data.remote.dto.common.UserResDto
import com.meradost.data.remote.utils.NetworkResponse
import com.meradost.databinding.FragmentPostBinding
import com.meradost.libs.dataStore.DataStoreManager
import com.meradost.libs.imageLoader.ImageLoader
import com.meradost.libs.loadingScreen.LoadingScreenManager
import com.meradost.libs.videoLoader.VideoLoader
import com.meradost.ui.root.adapters.postUploadPreviewAdapter.MediaType
import com.meradost.ui.root.adapters.postUploadPreviewAdapter.PostUploadItem
import com.meradost.ui.root.adapters.postUploadPreviewAdapter.PostUploadPreviewAdapter
import com.meradost.ui.utils.GetImageVideoContent
import com.meradost.viewModels.post.PostViewModel
import dagger.hilt.android.AndroidEntryPoint
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File
import java.io.FileOutputStream
import javax.inject.Inject

@AndroidEntryPoint
class PostFragment : Fragment() {
    private val TAG = this::class.java.simpleName

    // VIEW MODEL
    private val postViewModel: PostViewModel by viewModels()

    private lateinit var loadingScreenManager: LoadingScreenManager

    private lateinit var tagsAdapter: ArrayAdapter<String>

    @Inject
    lateinit var dataStoreManager: DataStoreManager

    @Inject
    lateinit var imageLoader: ImageLoader

    @Inject
    lateinit var videoLoader: VideoLoader

    // POST UPLOAD PREVIEW ADAPTER
    private lateinit var postUploadPreviewAdapter: PostUploadPreviewAdapter

    // VIEW BINDING
    private var _binding: FragmentPostBinding? = null
    private val binding get() = _binding!!

    // private var imageFiles: List<File>? = null
    // private var videoFiles: List<File>? = null
    private val peopleTagSelectedUserIds = mutableListOf<Int>()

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
//                    imageFiles = validUris.filter {
//                        context?.contentResolver?.getType(it)?.startsWith("image/") == true
//                    }.mapNotNull { imageUri ->
//                        binding.postImagePreview.setImageURI(imageUri) // Only for images
//                        getFileFromUri(imageUri)
//                    }
//
//                    videoFiles = validUris.filter {
//                        context?.contentResolver?.getType(it)?.startsWith("video/") == true
//                    }.mapNotNull { getFileFromUri(it) }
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
                    postUploadPreviewAdapter.updateItems(postUploadItems)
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
        setupPostUploadPreviewAdapter()
        setupTagsAutoComplete()

        // VIEWMODEL OBSERVERS
        postViewModel.postReelResults.observe(viewLifecycleOwner) {
            when (it) {
                is NetworkResponse.Loading -> {
                    loadingScreenManager.showLoadingScreen()
                }

                is NetworkResponse.Error -> {
                    loadingScreenManager.hideLoadingScreen()
                    Toast.makeText(requireContext(), "${it.errorData?.message}", Toast.LENGTH_SHORT)
                        .show()
                }

                is NetworkResponse.Success -> {
                    Toast.makeText(
                        requireContext(),
                        "Post Uploaded Successfully",
                        Toast.LENGTH_SHORT
                    ).show()
                    // imageFiles = emptyList()
                    loadingScreenManager.hideLoadingScreen()
                    binding.postImagePreview.setImageResource(R.drawable.post_add_image_icon)
                    binding.postCaption.editText?.text?.clear()
                    binding.postDescription.editText?.text?.clear()
                    // CLEAR THE TAGS ADAPTER
                    binding.postTagsChipGroup.removeAllViews()
                    // CLEAR PEOPLE TAG SELECTED USER IDS
                    resetPeopleTagSelectedUserIds()
                    navigateToHome()
                }

                is NetworkResponse.Reset -> {}
            }
        }

        // TAG SUGGESTION OBSERVER
        postViewModel.tagSuggestions.observe(viewLifecycleOwner) { it ->
            when (it) {
                is NetworkResponse.Loading -> {}

                is NetworkResponse.Error -> {}

                is NetworkResponse.Success -> {
                    val users = it.data
                    val usernames = users?.map { it.username }
                    // UPDATE THE ADAPTER WITH USERNAMES
                    usernames?.let {
                        updateTagsAdapter(newUsersList = usernames)
                    }

                    // HANDLE TAG SELECTION
                    binding.postTagsAutocomplete.setOnItemClickListener { adapterView, view, i, l ->
                        val selectedUsername = adapterView.getItemAtPosition(i) as String
                        val selectedUser = users?.find { it.username == selectedUsername }
                        selectedUser?.let {
                            // CHECK IF USER ALREADY TAGGED
                            if (!peopleTagSelectedUserIds.contains(it.id)) {
                                addTagChip(it)
                                binding.postTagsAutocomplete.text.clear()
                            } else {
                                Toast.makeText(
                                    requireContext(),
                                    "User already tagged",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        }
                    }
                }

                is NetworkResponse.Reset -> {}
            }
        }

        // CLICK LISTENERS
        binding.postImagePreview.setOnClickListener {
            pickMedia.launch("")
        }


    }

    private fun setupPostUploadPreviewAdapter() {
        postUploadPreviewAdapter = PostUploadPreviewAdapter(
            items = emptyList(),
            imageLoader = imageLoader,
            videoLoader = videoLoader
        )
        binding.postUploadPreviewRecyclerView.adapter = postUploadPreviewAdapter
        binding.postUploadPreviewRecyclerView.layoutManager =
            LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
    }


    private fun setupTagsAutoComplete() {
        val suggestedTags = mutableListOf<String>()
        // SETUP TABS AUTO COMPLETE
        tagsAdapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_dropdown_item_1line,
            suggestedTags
        )
        binding.postTagsAutocomplete.setAdapter(tagsAdapter)
        // FETCH THE TAG SUGGESTION FROM API
        postViewModel.tagSuggestions()
    }

    private fun updateTagsAdapter(newUsersList: List<String>) {
        tagsAdapter.clear()
        tagsAdapter.addAll(newUsersList)
        tagsAdapter.notifyDataSetChanged()
    }

    private fun addTagChip(user: UserResDto) {
        val chip = Chip(requireContext())
        chip.text = user.username
        chip.isCloseIconVisible = true
        chip.setOnCloseIconClickListener {
            binding.postTagsChipGroup.removeView(chip)
            // REMOVE THE USER FROM PEOPLE TAG SELECTED USER IDS
            removePeopleTagSelectedUserId(userId = user.id)
        }
        // Add the chip to the ChipGroup
        binding.postTagsChipGroup.addView(chip)
        // ADD THE USER TO PEOPLE TAG SELECTED USER IDS
        addPeopleTagSelectedUserId(userId = user.id)
    }

    override fun onCreateOptionsMenu(menu: Menu, inflater: MenuInflater) {
        inflater.inflate(R.menu.post_screen_menu, menu)
        super.onCreateOptionsMenu(menu, inflater)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.menu_post_create -> {
                // HANDLE POST CREATE ACTION
//                if (!imageFiles.isNullOrEmpty() && imageFiles?.size!! > 0) {
//                    uploadReel(imageFiles!!)
//                    true
//                } else {
//                    Toast.makeText(
//                        requireContext(),
//                        "Please select at least one image",
//                        Toast.LENGTH_SHORT
//                    ).show()
//                    false
//                }
                false
            }

            else -> super.onOptionsItemSelected(item)
        }


    }

    override fun onDestroyView() {
        super.onDestroyView()
        postViewModel.resetPostReel()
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

    private fun getFileFromUri(uri: Uri): File? {
        val fileName = getFileName(uri)
        val file = File(requireContext().cacheDir, fileName)
        val inputStream = requireContext().contentResolver.openInputStream(uri) ?: return null
        val outputStream = FileOutputStream(file)
        inputStream.use { input ->
            outputStream.use { output ->
                input.copyTo(output)
            }
        }
        return file
    }

    private fun getFileName(uri: Uri): String {
        var name = "unknown"
        val cursor = requireContext().contentResolver.query(
            uri,
            null,
            null,
            null,
            null
        )
        cursor?.use {
            if (it.moveToFirst()) {
                val columnIndex = it.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (columnIndex >= 0) {
                    name = it.getString(columnIndex)
                }
            }
        }
        return name
    }

    private fun uploadReel(imageFiles: List<File>) {
        val imageParts = imageFiles.map { imageFile ->
            MultipartBody.Part.createFormData(
                "image",
                imageFile.name,
                imageFile.asRequestBody("image/*".toMediaTypeOrNull())
            )
        }
        val reelName = binding.postCaption.editText?.text?.trim().toString()
        val description = binding.postDescription.editText?.text?.trim().toString()
        val reelNamePart = reelName.toRequestBody("text/plain".toMediaTypeOrNull())
        val descriptionPart = description.toRequestBody("text/plain".toMediaTypeOrNull())
        val sharedOnSocialPart = true.toString().toRequestBody("text/plain".toMediaTypeOrNull())
        // DATE AS MILLIS
        val datePart =
            System.currentTimeMillis().toString().toRequestBody("text/plain".toMediaTypeOrNull())
        val locationPart = "".toRequestBody("text/plain".toMediaTypeOrNull())
        val tagPeoplePart =
            peopleTagSelectedUserIds.toString().toRequestBody("text/plain".toMediaTypeOrNull())
        val userId = dataStoreManager.getStringPreferenceKey(AppConstants.USER_ID_KEY).toString()
        val userIdPart = userId.toRequestBody("text/plain".toMediaTypeOrNull())
        postViewModel.postReel(
            images = imageParts,
            reelName = reelNamePart,
            date = datePart,
            description = descriptionPart,
            sharedOnSocial = sharedOnSocialPart,
            location = locationPart,
            tagPeople = tagPeoplePart,
            userId = userIdPart
        )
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

    private fun getResizedBitmap(
        imageUri: Uri,
        context: Context,
        maxWidth: Int,
        maxHeight: Int
    ): Bitmap? {
        val inputStream = context.contentResolver.openInputStream(imageUri)
        val options = BitmapFactory.Options().apply {
            inJustDecodeBounds = true
        }
        BitmapFactory.decodeStream(inputStream, null, options)
        inputStream?.close()

        val width = options.outWidth
        val height = options.outHeight
        var inSampleSize = 1

        if (height > maxHeight || width > maxWidth) {
            val halfHeight = height / 2
            val halfWidth = width / 2

            while (halfHeight / inSampleSize >= maxHeight && halfWidth / inSampleSize >= maxWidth) {
                inSampleSize *= 2
            }
        }

        options.inSampleSize = inSampleSize
        options.inJustDecodeBounds = false
        val inputStreamResized = context.contentResolver.openInputStream(imageUri)
        val resizedBitmap = BitmapFactory.decodeStream(inputStreamResized, null, options)
        inputStreamResized?.close()

        return resizedBitmap
    }

    private fun navigateToHome() {
        // NAVIGATE TO HOME CLEARING BACKSTACK
        val navOptions = NavOptions.Builder()
            .setPopUpTo(R.id.root_nav_graph, true) // Adjust this according to your nav graph ID
            .build()
        findNavController().navigate(
            PostFragmentDirections.actionNavigationPostToNavigationHome(),
            navOptions
        )
    }


    // TAG SELECTION ADD AND REMOVE USERS
    // ADD USER TO PEOPLE TAG SELECTED USER IDS
    private fun addPeopleTagSelectedUserId(userId: Int) {
        peopleTagSelectedUserIds.add(userId)
    }

    // REMOVE USER FROM PEOPLE TAG SELECTED USER IDS
    private fun removePeopleTagSelectedUserId(userId: Int) {
        peopleTagSelectedUserIds.remove(userId)
    }

    // CLEAR PEOPLE TAG SELECTED USER IDS
    private fun resetPeopleTagSelectedUserIds() {
        peopleTagSelectedUserIds.clear()
    }

}