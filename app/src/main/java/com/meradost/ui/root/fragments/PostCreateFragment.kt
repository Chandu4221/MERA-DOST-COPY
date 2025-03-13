package com.meradost.ui.root.fragments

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
import androidx.appcompat.app.AppCompatActivity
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
    private lateinit var playerPool: ExoPlayerManager<String>

    // POST UPLOAD PREVIEW ADAPTER
    private lateinit var postUploadPreviewAdapter: PostUploadPreviewAdapter

    // POST VIEW MODEL
    private val postViewModel: PostViewModel by activityViewModels()

    private lateinit var tagsAdapter: ArrayAdapter<String>
    private val peopleTagSelectedUserIds = mutableListOf<Int>()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = FragmentPostCreateBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        // INITIALIZE EXOPLAYER MANAGER
        playerPool = ExoPlayerManager(context = requireContext(), poolSize = 2)
        playerPool.pauseAllPlayers()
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
                    startUploadWork(filesToUpload = postViewModel.pickedUpMediaItems.value!!)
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
        playerPool.pauseAllPlayers()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        playerPool.releaseAllPlayers()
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
            playerPool = playerPool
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

    // Function to start the upload work
    private fun startUploadWork(filesToUpload: List<PostUploadItem>) {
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
            AppConstants.PEOPLE_TAG_SELECTED_USER_IDS to peopleTagSelectedUserIds.toIntArray()
        )

        // Create a OneTimeWorkRequest with the input data
        val uploadWorkRequest = OneTimeWorkRequestBuilder<UploadPostWorker>()
            .setInputData(inputData)
            .build()

        // Enqueue the work request
        val uploadPostWorker = WorkManager.getInstance(requireContext())
        uploadPostWorker.enqueue(uploadWorkRequest)
        uploadPostWorker.getWorkInfoByIdLiveData(uploadWorkRequest.id)
            .observe(viewLifecycleOwner) { workInfo ->
                if (workInfo != null) {
                    when (workInfo.state) {
                        WorkInfo.State.SUCCEEDED -> {
                            // NAVIGATE TO HOME SCREEN CLEARING BACKSTACK
                            navigateToHomeAndClearBackstack()
                        }

                        WorkInfo.State.FAILED -> {
                            // Work failed
                            Log.d("UploadPostWorker", "Work failed")
                        }

                        WorkInfo.State.RUNNING -> {
                            // Work is running
                            Log.d("UploadPostWorker", "Work is running")
                        }

                        else -> {
                            // Handle other states if needed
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