package com.meradost.ui.root.fragments

import android.Manifest
import android.content.Intent
import android.graphics.Rect
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.Menu
import android.view.MenuInflater
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.navigation.ui.AppBarConfiguration
import androidx.navigation.ui.setupWithNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.ablanco.zoomy.Zoomy
import com.meradost.BuildConfig
import com.meradost.R
import com.meradost.config.AppConstants
import com.meradost.data.remote.utils.NetworkResponse
import com.meradost.databinding.FragmentHomeBinding
import com.meradost.di.qualifiers.TimeAgoFormatter
import com.meradost.libs.dataStore.DataStoreManager
import com.meradost.libs.imageLoader.ImageLoader
import com.meradost.ui.root.adapters.postAdapter.PostAdapter
import com.meradost.ui.root.adapters.postAdapter.PostAdapterTest
import com.meradost.ui.root.adapters.postAdapter.PostItem
import com.meradost.ui.utils.getMaterialColor
import com.meradost.viewModels.auth.AuthViewModel
import com.meradost.viewModels.home.HomeViewModel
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

    // VIEW BINDING
    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    @Inject
    lateinit var imageLoader: ImageLoader

    @Inject
    @TimeAgoFormatter
    @JvmSuppressWildcards
    lateinit var timeAgoFormatter: (Long) -> String

    @Inject
    lateinit var dataStoreManager: DataStoreManager

    private var loggedInUserId: String? = null
    private var loggedInUserName: String? = null

    private lateinit var postAdapter: PostAdapter
    private lateinit var postAdapterTest: PostAdapterTest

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
        // SETUP ACTION MENU
        setHasOptionsMenu(true)
        setupAppBar()
        setupPosts()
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
                    val list = it.data
                    postAdapter.updatePostItems(list?.map { item ->
                        PostItem.fromReelsResponseDtoToPostItem(item)
                    } ?: emptyList())

                    // ====== POST ADAPTER TEST =====
                    postAdapterTest.updatePostItems(
                        list?.map { item ->
                            PostItem.fromReelsResponseDtoToPostItem(item)
                        } ?: emptyList()
                    )
                    // ====== POST ADAPTER TEST =====

                    if (list?.size!! > 0) {
                        binding.noPostsLayout.noPostsLayout.visibility = View.GONE
                        binding.postsRecyclerView.visibility = View.VISIBLE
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

    override fun onStop() {
        super.onStop()
//        postAdapterTest?.let {
//            val recyclerView = binding.postsRecyclerView
//            for (i in 0 until recyclerView.childCount) {
//                val holder =
//                    recyclerView.findViewHolderForAdapterPosition(i) as? PostAdapterTest.PostViewHolder
//                holder?.pausePlayback()
//            }
//        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        // Release all ExoPlayer instances
//        postAdapterTest?.let {
//            val recyclerView = binding.postsRecyclerView
//            for (i in 0 until recyclerView.childCount) {
//                val holder =
//                    recyclerView.findViewHolderForAdapterPosition(i) as? PostAdapterTest.PostViewHolder
//                holder?.releasePlayer()
//            }
//        }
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

    private fun setupPosts() {
        viewLifecycleOwner.lifecycleScope.launch {
            postAdapter = PostAdapter(
                createZoomyBuilder = { Zoomy.Builder(requireActivity()) },
                loggedInUserId = loggedInUserId,
                items = emptyList(),
                imageLoader = imageLoader,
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
                    Log.d(TAG, "$postItem")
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
                    Log.d(TAG, "setupPosts: $postItem")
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
                },
                onImageClick = {
                    Log.d(TAG, "Image Clicked ${it.imageUrl}")
                    val imageUrl = "${BuildConfig.IMAGE_BASE_URL}images/${it.imageUrl}"
                    // FullScreenImageDialogFragment.newInstance(imageUrl).show(childFragmentManager, "full_screen_image")
                },
            )
            /******************************
            // SETUP THE LAYOUT MANAGER
            val layoutManager = LinearLayoutManager(requireContext())
            binding.postsRecyclerView.layoutManager = layoutManager
            // SET THE ADAPTER
            binding.postsRecyclerView.adapter = postAdapter
            // SET THE EXOPLAYER
            postAdapter.setExoplayer(exoPlayer = exoPlayer)
            // ADD DIVIDER DECORATION ITEM
            val dividerItemDecoration = DividerItemDecoration(
            binding.postsRecyclerView.context,
            LinearLayoutManager.VERTICAL
            )
            ContextCompat.getDrawable(requireContext(), R.drawable.divider)
            ?.let { dividerItemDecoration.setDrawable(it) }
            // binding.postsRecyclerView.addItemDecoration(dividerItemDecoration)

            binding.postsRecyclerView.addOnScrollListener(object :
            RecyclerView.OnScrollListener() {
            override fun onScrollStateChanged(recyclerView: RecyclerView, newState: Int) {
            super.onScrollStateChanged(recyclerView, newState)
            if (newState == RecyclerView.SCROLL_STATE_IDLE) {
            val firstCompletelyVisible =
            layoutManager.findFirstCompletelyVisibleItemPosition()
            // Log.d(TAG, "COMPLETELY VISIBLE ITEM $firstCompletelyVisible")
            }
            }
            })
             ***********************************************************/
            // FETCH THE POSTS
            homeViewModel.getReels()
        }
    }

    private fun setupPostsTestAdapter() {
        postAdapterTest = PostAdapterTest(
            createZoomyBuilder = { Zoomy.Builder(requireActivity()) },
            loggedInUserId = loggedInUserId,
            items = emptyList(),
            imageLoader = imageLoader,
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
                Log.d(TAG, "$postItem")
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
                Log.d(TAG, "setupPosts: $postItem")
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
            },
            onImageClick = {
                Log.d(TAG, "Image Clicked ${it.imageUrl}")
                val imageUrl = "${BuildConfig.IMAGE_BASE_URL}images/${it.imageUrl}"
                // FullScreenImageDialogFragment.newInstance(imageUrl).show(childFragmentManager, "full_screen_image")
            }
        )
        binding.postsRecyclerView.adapter = postAdapterTest
        val postAdapterLayoutManager = LinearLayoutManager(requireContext())
        binding.postsRecyclerView.apply {
            adapter = postAdapterTest
            layoutManager = postAdapterLayoutManager
            addOnScrollListener(object : RecyclerView.OnScrollListener() {
                // RecyclerView.SCROLL_STATE_IDLE - RECYCLER VIEW NOT SCROLLING
                // RecyclerView.SCROLL_STATE_DRAGGING - RECYCLER VIEW IS SCROLLING
                // RecyclerView.SCROLL_STATE_SETTLING - RECYCLER VIEW IS SETTLING AFTER SCROLLING
                override fun onScrollStateChanged(recyclerView: RecyclerView, newState: Int) {
                    super.onScrollStateChanged(recyclerView, newState)

                    if (newState == RecyclerView.SCROLL_STATE_IDLE) {

                        // Original onScrolled logic for 50% visibility
                        val firstVisiblePosition =
                            postAdapterLayoutManager.findFirstVisibleItemPosition()
                        val lastVisiblePosition =
                            postAdapterLayoutManager.findLastVisibleItemPosition()

                        // Check each visible item
                        for (pos in firstVisiblePosition..lastVisiblePosition) {
                            val viewHolder = recyclerView.findViewHolderForAdapterPosition(pos)
                            if (viewHolder is PostAdapterTest.PostViewHolder) {
                                val view = viewHolder.itemView
                                // GET VIEW VISIBLE HEIGHT
                                val rect = Rect()
                                val isVisible = view.getLocalVisibleRect(rect)

                                // VISIBLE HEIGHT = rect.height
                                // TOTAL HEIGHT = view.height
                                // CALCULATE VISIBILITY PERCENTAGE = (VISIBLE HEIGHT / TOTAL HEIGHT) * 100
                                // IF VISIBILITY PERCENTAGE >= 50% THEN SET ACTIVE ITEM
                                if (isVisible && rect.height()
                                        .toFloat() / view.height.toFloat() * 100 >= 50
                                ) {
                                    viewHolder.setActiveItem(position = pos)
                                    break // Only set the first 50%+ visible item as active
                                }
                            }
                        }
                    }// END IF
                }
            })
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