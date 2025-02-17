package com.meradost.ui.root.fragments

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import androidx.navigation.ui.AppBarConfiguration
import androidx.navigation.ui.setupWithNavController
import androidx.recyclerview.widget.GridLayoutManager
import com.meradost.BuildConfig
import com.meradost.config.AppConstants
import com.meradost.data.remote.dto.common.UserResDto
import com.meradost.data.remote.dto.getUserDetails.GetUserDetailsResDto
import com.meradost.data.remote.utils.NetworkResponse
import com.meradost.databinding.FragmentUserProfileBinding
import com.meradost.libs.dataStore.DataStoreManager
import com.meradost.libs.imageLoader.ImageLoader
import com.meradost.ui.root.adapters.postGridAdapter.PostGridAdapter
import com.meradost.ui.root.navArgs.ChatMessagesNavArgs
import com.meradost.ui.root.navArgs.FollowersNavArgs
import com.meradost.ui.root.navArgs.FollowingNavArgs
import com.meradost.ui.utils.SpaceItemDecoration
import com.meradost.ui.utils.createInitialsDrawable
import com.meradost.viewModels.auth.AuthViewModel
import com.meradost.viewModels.user.UserViewModel
import com.meradost.viewModels.userProfile.UserProfileViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class UserProfileFragment : Fragment() {
    // TAG
    private val TAG = this::class.java.simpleName

    // VIEW BINDING
    private var _binding: FragmentUserProfileBinding? = null
    private val binding get() = _binding!!

    // NAVIGATION ARGS
    private val args: UserProfileFragmentArgs by navArgs()
    private val username: String? get() = args.username
    private val userId: String? get() = args.userId

    @Inject
    lateinit var dataStoreManager: DataStoreManager
    private var loggedInUserId: String? = null

    // USER VIEW MODEL
    private val userViewModel: UserViewModel by viewModels()
    private val userProfileViewModel: UserProfileViewModel by viewModels()

    // AUTH VIEW MODEL
    private val authViewModel: AuthViewModel by viewModels()

    // POJO USED TO PASS THE USER ITEM TO THE CHAT FRAGMENT
    private var userResDto: UserResDto? = null

    // USER DETAILS OF THE PARTICULAR USER VIEWED
    private var userDetails: GetUserDetailsResDto? = null

    @Inject
    lateinit var imageLoader: ImageLoader

    private lateinit var postGridAdapter: PostGridAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = FragmentUserProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        loggedInUserId = dataStoreManager.getStringPreferenceKey(AppConstants.USER_ID_KEY)
        setupAppBar()
        setupPostGrid()

        // ============= VIEW MODEL OBSERVERS ===============
        // USER DETAILS OBSERVER
        userProfileViewModel.userDetailsResult.observe(viewLifecycleOwner) {
            when (it) {
                is NetworkResponse.Error -> {}
                is NetworkResponse.Loading -> {}
                is NetworkResponse.Success -> {
                    it.data?.let { userDetails ->
                        setupLayoutData(userDetails)
                    }
                }

                is NetworkResponse.Reset -> {}
            }
        }

        // GET REELS OBSERVER
        userProfileViewModel.getReelsByUserResults.observe(viewLifecycleOwner) {
            when (it) {
                is NetworkResponse.Error -> {
                    Log.d(TAG, "${it.error}")
                }

                is NetworkResponse.Loading -> {}
                is NetworkResponse.Success -> {
                    if (it.data?.size!! > 0) {
                        binding.profileGridView.noPostsCard.visibility = View.GONE
                        binding.profileGridView.gridRecyclerView.visibility = View.VISIBLE
                        postGridAdapter.update(newItems = it.data.map { reelItem ->
                            reelItem
                        })
                    } else {
                        binding.profileGridView.noPostsCard.visibility = View.VISIBLE
                        binding.profileGridView.gridRecyclerView.visibility = View.GONE
                    }
                }

                is NetworkResponse.Reset -> {}
            }
        }

        // FOLLOW USER OBSERVER
        userProfileViewModel.followResult.observe(viewLifecycleOwner) {
            when (it) {
                is NetworkResponse.Error -> {}
                is NetworkResponse.Loading -> {}
                is NetworkResponse.Success -> {
                    userViewModel.getCurrentUserDetails()
                }

                is NetworkResponse.Reset -> {}
                else -> {}
            }
        }

        // UNFOLLOW USER OBSERVER
        userProfileViewModel.unfollowResult.observe(viewLifecycleOwner) {
            when (it) {
                is NetworkResponse.Error -> {}
                is NetworkResponse.Loading -> {}
                is NetworkResponse.Success -> {
                    userViewModel.getCurrentUserDetails()
                }

                is NetworkResponse.Reset -> {}
                else -> {}
            }
        }

        // OBSERVE FOLLOWERS
        authViewModel.followerIds.observe(viewLifecycleOwner) {
            updateFollowButton(followerIds = it)
        }

        // GET USER DETAILS API CALL
        username?.let {
            userProfileViewModel.userDetails(it)
        }
        // GET USER REELS API CALL
        if (userId != null && loggedInUserId != null) {
            userProfileViewModel.getReelsByUser(
                userId = loggedInUserId!!.toInt(),
                reelOwnerId = userId!!.toInt()
            )
        }

        // ====== CLICK LISTENERS ======
        binding.myProfileTopSection.userImage.setOnClickListener {
            userDetails?.let {
                ProfileImagePopupDialogFragment.newInstance(
                    imageUrl = it.photo,
                    username = it.username
                ).show(childFragmentManager, "ProfileImagePopupDialogFragment")
            }
        }
        // FOLLOW USER API
        binding.myProfileTopSection.followUserBtn.setOnClickListener {
            userId?.let {
                userProfileViewModel.follow(followUserId = it.toInt())
            }
        }
        // UNFOLLOW USER API
        binding.myProfileTopSection.followingUserBtn.setOnClickListener {
            userId?.let {
                userProfileViewModel.unfollow(followUserId = it.toInt())
            }
        }
        // MESSAGE BTN CLICK
        binding.myProfileTopSection.messageUserBtn.setOnClickListener {
            userResDto?.let {
                findNavController().navigate(
                    UserProfileFragmentDirections.actionNavigationUserProfileToNavigationChatMessages(
                        chatMsgNavArg = ChatMessagesNavArgs(
                            userId = it.id.toString(),
                            username = it.username,
                            photo = it.photo
                        )
                    )
                )
            }

        }
        // FOLLOWERS SECTION CLICK
        binding.myProfileTopSection.followersSection.setOnClickListener {
            userDetails?.let {
                findNavController().navigate(
                    UserProfileFragmentDirections.actionNavigationUserProfileToFollowersFragment(
                        followerArgs = FollowersNavArgs(
                            username = it.username
                        )
                    )
                )
            }

        }
        // FOLLOWING SECTION CLICK
        binding.myProfileTopSection.followingSection.setOnClickListener {
            userDetails?.let {
                findNavController().navigate(
                    UserProfileFragmentDirections.actionNavigationUserProfileToFollowingFragment(
                        followingArgs = FollowingNavArgs(
                            username = it.username
                        )
                    )
                )
            }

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


    private fun setupPostGrid() {
        viewLifecycleOwner.lifecycleScope.launch {
            postGridAdapter = PostGridAdapter(emptyList(), imageLoader,
                onPostClick = {
                    findNavController().navigate(
                        UserProfileFragmentDirections.actionNavigationUserProfileToNavigationPostDetail(
                            reelItem = it
                        )
                    )
                })
            // SETUP LAYOUT MANAGER
            binding.profileGridView.gridRecyclerView.layoutManager =
                GridLayoutManager(requireContext(), 3)
            // ADD SPACE
            binding.profileGridView.gridRecyclerView.addItemDecoration(
                SpaceItemDecoration(spacing = 1)
            )
            binding.profileGridView.gridRecyclerView.adapter = postGridAdapter
        }
    }

    private fun setupLayoutData(data: GetUserDetailsResDto) {
        userDetails = data
        userResDto = UserResDto(
            id = data.userId.toInt(),
            email = data.email,
            username = data.username,
            followersUserIds = data.followersUserIds,
        )

        // SETUP USERNAME
        binding.toolbar.title = data.username
        // SETUP FULL NAME
        binding.myProfileTopSection.username.text = data.username
        // SETUP POST COUNT
        binding.myProfileTopSection.postCount.text = data.postCount.toString()
        // SETUP FOLLOWERS COUNT
        binding.myProfileTopSection.followersCount.text = data.user.followerscount.toString()
        // SETUP FOLLOWING COUNT
        binding.myProfileTopSection.followingCount.text = data.user.followingcount.toString()

        Log.d(TAG, "USER_DETAILS: ${data.photo.isNullOrEmpty()}")
        if (data.photo.isNullOrEmpty()) {
            val initials = data.username.first().uppercaseChar().toString()
            val initialsDrawable =
                createInitialsDrawable(binding.myProfileTopSection.userImage.context, initials)
            binding.myProfileTopSection.userImage.setImageDrawable(initialsDrawable)
        } else {
            // SETUP USER IMAGE
            val imageUrl = "${BuildConfig.IMAGE_BASE_URL}images/${data.photo}"
            imageLoader.loadImage(imageUrl, binding.myProfileTopSection.userImage)
        }
    }

    private fun updateFollowButton(followerIds: List<Int>?) {
        val isFollowing = followerIds?.contains(userId?.toInt())
        if (isFollowing == true) {
            binding.myProfileTopSection.followUserBtn.visibility = View.GONE
            binding.myProfileTopSection.followingUserBtn.visibility = View.VISIBLE
        } else {
            binding.myProfileTopSection.followingUserBtn.visibility = View.GONE
            binding.myProfileTopSection.followUserBtn.visibility = View.VISIBLE
        }
    }


}