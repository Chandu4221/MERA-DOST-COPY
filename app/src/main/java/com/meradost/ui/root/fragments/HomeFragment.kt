package com.meradost.ui.root.fragments

import android.Manifest
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.Menu
import android.view.MenuInflater
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.navigation.ui.AppBarConfiguration
import androidx.navigation.ui.setupWithNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.work.WorkInfo
import androidx.work.WorkManager
import com.ablanco.zoomy.Zoomy
import com.meradost.BuildConfig
import com.meradost.R
import com.meradost.config.AppConstants
import com.meradost.data.remote.utils.NetworkResponse
import com.meradost.databinding.FragmentHomeBinding
import com.meradost.di.qualifiers.TimeAgoFormatter
import com.meradost.libs.dataStore.DataStoreManager
import com.meradost.libs.exoPlayerManager.ExoPlayerManager
import com.meradost.libs.imageLoader.ImageLoader
import com.meradost.ui.root.adapters.postAdapter.PostAdapter
import com.meradost.ui.root.adapters.postAdapter.PostItem
import com.meradost.ui.utils.getMaterialColor
import com.meradost.viewModels.auth.AuthViewModel
import com.meradost.viewModels.home.HomeViewModel
import com.meradost.viewModels.post.SharedPostUploadViewModel
import com.meradost.viewModels.user.UserViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

@AndroidEntryPoint
class HomeFragment : Fragment() {
    private val TAG = this::class.java.simpleName

    // VIEW MODEL
    private val userViewModel: UserViewModel by viewModels()
    private val homeViewModel: HomeViewModel by viewModels()
    private val authViewModel: AuthViewModel by viewModels()
    private val sharedPostUploadViewModel: SharedPostUploadViewModel by activityViewModels()

    // VIEW BINDING
    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    @Inject
    lateinit var imageLoader: ImageLoader

    private lateinit var exoPlayerManager: ExoPlayerManager<String>

    @Inject
    @TimeAgoFormatter
    @JvmSuppressWildcards
    lateinit var timeAgoFormatter: (Long) -> String

    @Inject
    lateinit var dataStoreManager: DataStoreManager

    private var loggedInUserId: String? = null
    private var loggedInUserName: String? = null

    // private lateinit var postAdapter: PostAdapter
    private lateinit var postAdapter: PostAdapter

    private val requestImageReadPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            Log.d(TAG, "IMAGE READ PERMISSION GRANTED")
        } else {
            Log.d(TAG, "IMAGE READ PERMISSION DENIED")
        }
    }


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // INITIALIZE VIEW BINDING
        _binding = FragmentHomeBinding.inflate(inflater, container, false)

        // REQUEST READ IMAGES PERMISSION
        requestReadImagesPermissions()
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        loggedInUserId = dataStoreManager.getStringPreferenceKey(AppConstants.USER_ID_KEY)
        loggedInUserName = dataStoreManager.getStringPreferenceKey(AppConstants.USERNAME_KEY)
        // CREATE PLAYER POOL
        exoPlayerManager =
            ExoPlayerManager(context = requireContext(), initialPoolSize = 3, maxPoolSize = 5)

        // SETUP ACTION MENU
        setHasOptionsMenu(true)
        setupAppBar()
        // setupPosts()
        setupPostsTestAdapter()

        // ======== VIEW MODEL OBSERVERS ======
        // GET REELS OBSERVER
        homeViewModel.getReelsResults.observe(viewLifecycleOwner) {
            when (it) {
                is NetworkResponse.Error -> {
                    binding.swipeRefreshLayout.isRefreshing = false
                }

                is NetworkResponse.Loading -> {
                    binding.swipeRefreshLayout.isRefreshing = true
                }

                is NetworkResponse.Success -> {
                    binding.swipeRefreshLayout.isRefreshing = false
                    val list = it.data?.map { reelItemResDto ->
                        PostItem.fromReelsResponseDtoToPostItem(reelsResponseDtoItem = reelItemResDto)
                    } ?: emptyList()
                    // ====== POST ADAPTER TEST =====
                    postAdapter.updatePostItems(list)

                    // ====== POST ADAPTER TEST =====
                    if (list.isNotEmpty()) {
                        binding.noPostsLayout.noPostsLayout.visibility = View.GONE
                        binding.postsRecyclerView.visibility = View.VISIBLE
                        binding.postsRecyclerView.post {
                            if (_binding != null && isAdded) {
                                Log.d(TAG, "TRIGGER VISIBILITY CHECK IN OBSERVER")
                                postAdapter.triggerVisibilityCheck(binding.postsRecyclerView)
                            }
                        }
                    } else {
                        binding.noPostsLayout.noPostsLayout.visibility = View.VISIBLE
                        binding.postsRecyclerView.visibility = View.GONE
                    }
                }

                is NetworkResponse.Reset -> {}
            }
        }

        // POST LIKE OBSERVER
        homeViewModel.postLikeResults.observe(viewLifecycleOwner) {
            when (it) {
                is NetworkResponse.Loading -> {}
                is NetworkResponse.Error -> {}
                is NetworkResponse.Success -> {}
                is NetworkResponse.Reset -> {}
            }
        }

        // USER FOLLOW OBSERVER
        homeViewModel.followResult.observe(viewLifecycleOwner) {
            when (it) {
                is NetworkResponse.Loading -> {}
                is NetworkResponse.Error -> {}
                is NetworkResponse.Success -> {
                    // WHEN USER FOLLOWED SUCCESSFULLY WE ARE GETTING USER DETAILS AGAIN
                    userViewModel.getCurrentUserDetails()
                }

                is NetworkResponse.Reset -> {}
                else -> {}
            }
        }

        // USER UNFOLLOW OBSERVER
        homeViewModel.unfollowResult.observe(viewLifecycleOwner) {
            when (it) {
                is NetworkResponse.Loading -> {}
                is NetworkResponse.Error -> {}
                is NetworkResponse.Success -> {
                    // WHEN USER UNFOLLOWED SUCCESSFULLY WE ARE GETTING USER DETAILS AGAIN
                    userViewModel.getCurrentUserDetails()
                }

                is NetworkResponse.Reset -> {}
                else -> {}
            }
        }

        // FOLLOWERS LIST OBSERVER
        authViewModel.followerIds.observe(viewLifecycleOwner) { followerIds ->
            followerIds?.let {
                postAdapter.updateFollowerIds(it)
            }
        }

        // OBSERVE THE UPLOAD WORK REQUEST
        sharedPostUploadViewModel.uploadWorkRequestId.observe(viewLifecycleOwner) { workRequestId ->
            workRequestId?.let {
                WorkManager.getInstance(requireContext())
                    .getWorkInfoByIdLiveData(it)
                    .observe(viewLifecycleOwner) { workInfo ->
                        if (workInfo != null) {
                            when (workInfo.state) {
                                WorkInfo.State.SUCCEEDED -> {
                                    Toast.makeText(
                                        requireContext(),
                                        "Post Uploaded",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                    // CLEAR THE WORK REQUEST ID IN THE VIEW MODEL
                                    sharedPostUploadViewModel.setUploadWorkRequestId(null)
                                }

                                WorkInfo.State.FAILED -> {
                                    Toast.makeText(
                                        requireContext(),
                                        "Post Upload Failed",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                    // CLEAR THE WORK REQUEST ID IN THE VIEW MODEL
                                    sharedPostUploadViewModel.setUploadWorkRequestId(null)
                                }

                                WorkInfo.State.CANCELLED -> {
                                    Toast.makeText(
                                        requireContext(),
                                        "Post Upload Cancelled",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                    // CLEAR THE WORK REQUEST ID IN THE VIEW MODEL
                                    sharedPostUploadViewModel.setUploadWorkRequestId(null)
                                }

                                WorkInfo.State.RUNNING -> {
                                    val progress = workInfo.progress.getInt("PROGRESS", 0)
                                }

                                WorkInfo.State.ENQUEUED -> {
                                    Log.d("HomeFragment", "Upload Enqueued")
                                }

                                WorkInfo.State.BLOCKED -> {
                                    Log.d("HomeFragment", "Upload Blocked")
                                }
                            }
                        }
                    }
            }
        }

        // SWIPE REFRESH CONTENT
        binding.swipeRefreshLayout.setOnRefreshListener {
            homeViewModel.getReels()
        }
    }

    override fun onCreateOptionsMenu(menu: Menu, inflater: MenuInflater) {
        inflater.inflate(R.menu.home_screen_menu, menu)
        val menuItem = menu.findItem(R.id.menu_chats)
        val colorOnSurface =
            getMaterialColor(requireContext(), com.google.android.material.R.attr.colorOnSurface)
        menuItem.icon?.setTint(colorOnSurface)
        super.onCreateOptionsMenu(menu, inflater)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.menu_chats -> {
                findNavController().navigate(HomeFragmentDirections.actionNavigationHomeToChatFragment())
                true
            }

            else -> super.onOptionsItemSelected(item)
        }
    }

    override fun onResume() {
        super.onResume()
        if (_binding != null && this::postAdapter.isInitialized) {
            binding.postsRecyclerView.post {
                if (_binding != null && isAdded && this::postAdapter.isInitialized) {
                    postAdapter.triggerVisibilityCheck(binding.postsRecyclerView)
                } else {
                    Log.w(TAG, "onResume post-runnable: Fragment/binding/adapter no longer valid.")
                }
            }
        } else {
            Log.w(
                TAG,
                "onResume: View not ready or adapter not initialized, skipping visibility check."
            )
        }
    }

    override fun onStop() {
        super.onStop()
        exoPlayerManager.pauseAllPlayers()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        exoPlayerManager.releaseAllPlayers()
        binding.postsRecyclerView.adapter = null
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

    private fun setupPostsTestAdapter() {
        viewLifecycleOwner.lifecycleScope.launch {
            postAdapter = PostAdapter(
                createZoomyBuilder = { Zoomy.Builder(requireActivity()) },
                loggedInUserId = loggedInUserId,
                items = emptyList(),
                imageLoader = imageLoader,
                exoPlayerManager = exoPlayerManager,
                timeAgoFormatter = timeAgoFormatter,
                onCommentClick = {
                    navigateToComments(it.id)
                },
                onViewAllCommentsClick = {
                    navigateToComments(it.id)
                },
                onAuthorNameClick = {
                    navigateToUserProfile(it.username, it.userId)
                },
                onAuthorImageClick = {
                    // navigateToUserProfile(it.username, it.userId)
                    ProfileImagePopupDialogFragment.newInstance(
                        username = it.username,
                        imageUrl = it.userPhoto
                    ).show(childFragmentManager, "profile_image_popup")
                },
                onLikeClick = { postItem ->
                    Log.d(TAG, "ON LIKE CLICK POST ITEM  ${postItem}")
                    // IF POST IS LIKED BASED ON OPTIMISTIC UPDATE
                    // MAKE POST LIKE API CALL
                    if (postItem.isLiked) {
                        homeViewModel.postLike(reelId = postItem.reelId)
                    } else {
                        homeViewModel.unlikePost(postId = postItem.reelId)
                    }
                },
                onFollowClick = { postItem ->
                    homeViewModel.follow(followUserId = postItem.userId.toInt())
                },
                onUnFollowClick = { postItem ->
                    homeViewModel.unfollow(followUserId = postItem.userId.toInt())
                },
                onShareClick = { postItem ->
                    Log.d(TAG, "setupPosts: ${postItem.id}")
                    // SHARE IMAGE AS WELL AS THE PLAYSTORE LINK
                    val imageUrl = "${BuildConfig.IMAGE_BASE_URL}images/${postItem.image}"
                    Log.d(TAG, "Image URL: $imageUrl")
                    CoroutineScope(Dispatchers.IO).launch {
                        try {
                            val imageUri =
                                imageLoader.getImageUriForSharing(requireContext(), imageUrl)
                            Log.d(TAG, "Image URI: $imageUri")
                            withContext(Dispatchers.Main) {
                                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "image/*"
                                    putExtra(Intent.EXTRA_SUBJECT, "Invite to My App")
                                    /*
                                * I’m [UserName], here for more images and videos. It’s the best app to stay connected with friends and meet new people!
                                * */
                                    putExtra(
                                        Intent.EXTRA_TEXT,
                                        "I’m ${loggedInUserName}, here for more images and videos. It’s the best app to stay connected with friends and meet new people!: https://play.google.com/store/apps/details?id=${requireContext().packageName}"
                                    )
                                    putExtra(Intent.EXTRA_STREAM, imageUri)
                                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                }
                                startActivity(Intent.createChooser(shareIntent, "Share link using"))
                            }
                        } catch (e: Exception) {
                            Log.d(TAG, "setupPosts: ${e.message}")
                        }
                    }
                }
            )
            binding.postsRecyclerView.adapter = postAdapter
            val postAdapterLayoutManager = LinearLayoutManager(requireContext())
            binding.postsRecyclerView.apply {
                adapter = postAdapter
                layoutManager = postAdapterLayoutManager
            }

            // FETCH THE POSTS
            homeViewModel.getReels()
        }
    }

    private fun navigateToComments(postId: String) {
        findNavController().navigate(
            HomeFragmentDirections.actionNavigationHomeToCommentsFragment(
                postId = postId
            )
        )
    }

    private fun navigateToUserProfile(username: String, userId: String) {
        // CHECK IF PASSED userId IS SAME AS LOGGED IN USER ID IN DATA STORE

        if (userId == loggedInUserId) {
            findNavController().navigate(HomeFragmentDirections.actionNavigationHomeToNavigationProfile())
            return
        }

        findNavController().navigate(
            HomeFragmentDirections.actionNavigationHomeToUserProfileFragment(
                username = username,
                userId = userId
            )
        )
    }

    // REQUEST READ PERMISSION
    private fun requestReadImagesPermissions() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            requestImageReadPermissionLauncher.launch(Manifest.permission.READ_MEDIA_IMAGES)
        }
    }
}