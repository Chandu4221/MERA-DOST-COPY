package com.meradost.ui.root.fragments

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.Menu
import android.view.MenuInflater
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.NavOptions
import androidx.navigation.fragment.findNavController
import androidx.navigation.ui.AppBarConfiguration
import androidx.navigation.ui.setupWithNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkInfo
import androidx.work.WorkManager
import androidx.work.workDataOf
import com.google.android.material.chip.Chip
import com.meradost.R
import com.meradost.config.AppConstants
import com.meradost.data.remote.dto.common.UserResDto
import com.meradost.data.remote.utils.NetworkResponse
import com.meradost.databinding.FragmentPostCreateBinding
import com.meradost.libs.dataStore.DataStoreManager
import com.meradost.libs.exoPlayerManager.ExoPlayerManager
import com.meradost.libs.imageLoader.ImageLoader
import com.meradost.ui.root.adapters.postUploadPreviewAdapter.PostUploadItem
import com.meradost.ui.root.adapters.postUploadPreviewAdapter.PostUploadPreviewAdapter
import com.meradost.ui.utils.percentOf
import com.meradost.viewModels.post.PostViewModel
import com.meradost.viewModels.post.SharedPostUploadViewModel
import com.meradost.workers.UploadPostWorker
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class PostCreateFragment : Fragment() {

    // TAG
    private val TAG = this::class.java.simpleName

    // VIEW BINDING
    private var _binding: FragmentPostCreateBinding? = null
    private val binding get() = _binding!!

    @Inject
    lateinit var imageLoader: ImageLoader

    @Inject
    lateinit var dataStoreManager: DataStoreManager

    // EXOPLAYER MANAGER
    private lateinit var exoPlayerManager: ExoPlayerManager<String>

    // POST UPLOAD PREVIEW ADAPTER
    private lateinit var postUploadPreviewAdapter: PostUploadPreviewAdapter

    // POST VIEW MODEL
    private val postViewModel: PostViewModel by activityViewModels()
    private val sharedPostUploadViewModel: SharedPostUploadViewModel by activityViewModels()

    private lateinit var tagsAdapter: ArrayAdapter<String>
    private val peopleTagSelectedUserIds = mutableListOf<Int>()

    // ActivityResultLauncher for requesting notification permission
    private val requestNotificationPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
            startUploadWork(
                filesToUpload = postViewModel.pickedUpMediaItems.value!!,
                areNotificationsEnabled = isGranted
            )
        }


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = FragmentPostCreateBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        // CREATE PLAYER POOL
        exoPlayerManager =
            ExoPlayerManager(context = requireContext(), initialPoolSize = 3, maxPoolSize = 5)

        setupAppBar()
        setHasOptionsMenu(true)
        setupPostUploadPreviewAdapter()
        setupTagsAutoComplete()
        Log.d(TAG, "PICKED UP ITEMS ${postViewModel.pickedUpMediaItems.value}")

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

        // OBSERVE POST VIEW MODEL PICKUP ITEMS
        postViewModel.pickedUpMediaItems.observe(viewLifecycleOwner) { items ->
            postUploadPreviewAdapter.updateItems(items)
        }
    }

    override fun onCreateOptionsMenu(menu: Menu, inflater: MenuInflater) {
        inflater.inflate(R.menu.post_screen_menu, menu)
        super.onCreateOptionsMenu(menu, inflater)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.menu_post_create -> {
                // HANDLE POST CREATE ACTION
                if (!postViewModel.pickedUpMediaItems.value.isNullOrEmpty()
                    && postViewModel.pickedUpMediaItems.value?.size!! > 0
                ) {
                    checkNotificationPermissionAndStartUpload()
                    true
                } else {
                    Toast.makeText(
                        requireContext(),
                        "Please select at least one image",
                        Toast.LENGTH_SHORT
                    ).show()
                    false
                }

            }

            else -> super.onOptionsItemSelected(item)
        }
    }

    override fun onStop() {
        super.onStop()
        exoPlayerManager.pauseAllPlayers()
    }

    override fun onDestroyView() {
        super.onDestroyView()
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
            allowDefaultPlayback = false
        )
        binding.postUploadPreviewRecyclerView.apply {
            adapter = postUploadPreviewAdapter
            val lm = object : LinearLayoutManager(context, HORIZONTAL, false) {
                override fun checkLayoutParams(lp: RecyclerView.LayoutParams): Boolean {
                    lp.width = 25 percentOf width
                    return true
                }
            }
            layoutManager = lm
        }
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

    private fun checkNotificationPermissionAndStartUpload() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(
                    requireContext(),
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED
            ) {
                // Permission already granted, start upload with notifications enabled
                startUploadWork(
                    postViewModel.pickedUpMediaItems.value!!,
                    areNotificationsEnabled = true
                )
            } else {
                // Request permission
                requestNotificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        } else {
            // On older versions, notifications are enabled by default
            startUploadWork(
                postViewModel.pickedUpMediaItems.value!!,
                areNotificationsEnabled = true
            )
        }
    }

    // Function to start the upload work
    private fun startUploadWork(
        filesToUpload: List<PostUploadItem>,
        areNotificationsEnabled: Boolean
    ) {
        val filePaths = filesToUpload.map { it.uri.toString() }.toTypedArray()
        val reelName = binding.postCaption.editText?.text?.trim().toString()
        val description = binding.postDescription.editText?.text?.trim().toString()
        val userId = dataStoreManager.getStringPreferenceKey(AppConstants.USER_ID_KEY).toString()

        // Prepare input data
        val inputData = workDataOf(
            AppConstants.FILE_PATHS to filePaths,
            AppConstants.REEL_NAME to reelName,
            AppConstants.DESCRIPTION to description,
            AppConstants.USERID to userId,
            AppConstants.PEOPLE_TAG_SELECTED_USER_IDS to peopleTagSelectedUserIds.toIntArray(),
            "areNotificationsEnabled" to areNotificationsEnabled
        )

        // Create a OneTimeWorkRequest with the input data
        val uploadWorkRequest = OneTimeWorkRequestBuilder<UploadPostWorker>()
            .setInputData(inputData)
            .build()

        val workRequestId = uploadWorkRequest.id

        // Enqueue the work request
        val uploadPostWorker = WorkManager.getInstance(requireContext())
        uploadPostWorker.enqueue(uploadWorkRequest)

        // SET THE WORK REQUEST ID IN SHARED VIEW MODEL
        sharedPostUploadViewModel.setUploadWorkRequestId(workRequestId)

        // NAVIGATE TO HOME SCREEN CLEARING BACKSTACK
        navigateToHomeAndClearBackstack()

        uploadPostWorker.getWorkInfoByIdLiveData(uploadWorkRequest.id)
            .observe(viewLifecycleOwner) { workInfo ->
                if (workInfo != null) {
                    when (workInfo.state) {
                        WorkInfo.State.SUCCEEDED -> {
                            Log.d(TAG, "UPLOAD WORK SUCCEEDED")
                        }

                        WorkInfo.State.FAILED -> {
                            Log.d(TAG, "UPLOAD WORK FAILED")
                        }

                        WorkInfo.State.RUNNING -> {
                            Log.d(TAG, "UPLOAD WORK RUNNING")
                        }

                        else -> {
                        }
                    }
                }
            }
    }

    private fun navigateToHomeAndClearBackstack() {
        val navController = findNavController()
        val action = PostCreateFragmentDirections.actionNavigationPostCreateToNavigationHome()
        navController.navigate(
            action, NavOptions.Builder()
                .setPopUpTo(R.id.root_nav_graph, true).build()
        )
    }

}