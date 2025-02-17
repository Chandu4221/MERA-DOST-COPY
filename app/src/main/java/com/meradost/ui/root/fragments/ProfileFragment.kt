package com.meradost.ui.root.fragments

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.Menu
import android.view.MenuInflater
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.navigation.ui.AppBarConfiguration
import androidx.navigation.ui.setupWithNavController
import androidx.recyclerview.widget.GridLayoutManager
import com.meradost.BuildConfig
import com.meradost.R
import com.meradost.config.AppConstants
import com.meradost.data.remote.dto.getUserDetails.GetUserDetailsResDto
import com.meradost.data.remote.utils.NetworkResponse
import com.meradost.databinding.FragmentProfileBinding
import com.meradost.libs.dataStore.DataStoreManager
import com.meradost.libs.imageLoader.ImageLoader
import com.meradost.ui.root.adapters.postGridAdapter.PostGridAdapter
import com.meradost.ui.root.navArgs.FollowersNavArgs
import com.meradost.ui.root.navArgs.FollowingNavArgs
import com.meradost.ui.utils.SpaceItemDecoration
import com.meradost.ui.utils.createInitialsDrawable
import com.meradost.viewModels.profile.ProfileViewModel
import com.meradost.viewModels.user.UserViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class ProfileFragment : Fragment() {
    private val TAG = this::class.java.simpleName

    // VIEW BINDING
    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!

    // USER VIEW MODEL
    private val userViewModel: UserViewModel by viewModels()
    private val profileViewModel: ProfileViewModel by viewModels()

    // IMAGE LOADER
    @Inject
    lateinit var imageLoader: ImageLoader

    @Inject
    lateinit var dataStoreManager: DataStoreManager
    private var userId: String? = null
    private var userName: String? = null

    private lateinit var postGridAdapter: PostGridAdapter

    // CURRENT LOGGED IN USER DETAILS
    private var userDetails: GetUserDetailsResDto? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // INITIALIZE VIEW BINDING
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setHasOptionsMenu(true)
        setupAppBar()
        setupPostGrid()
        // GET USER_ID AND USERNAME FORM DATASTORE
        userId = dataStoreManager.getStringPreferenceKey(AppConstants.USER_ID_KEY)
        userName = dataStoreManager.getStringPreferenceKey(AppConstants.USERNAME_KEY)


        // GET REELS BY USER_ID VIEWMODEL OBSERVER
        profileViewModel.getReelsByUserResults.observe(viewLifecycleOwner) {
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

        // GET USER DETAILS OBSERVER
        userViewModel.currentUserDetailsResult.observe(viewLifecycleOwner) {
            when (it) {
                is NetworkResponse.Error -> {
                    Log.d(TAG, "${it.error}")
                }

                is NetworkResponse.Loading -> {}
                is NetworkResponse.Success -> {
                    setupUserDetails(it.data)
                }

                is NetworkResponse.Reset -> {}
            }
        }

        // ====== VIEWMODEL API CALL ======
        // GET REELS BY USER ID API CALL
        userId?.let {
            profileViewModel.getReelsByUser(
                userId = userId!!.toInt(),
                reelOwnerId = userId!!.toInt()
            )
        }

        userName?.let {
            userViewModel.getCurrentUserDetails()
        }

        // ======= CLICK LISTENERS ======
        binding.profileTopSection.userImage.setOnClickListener {
            userDetails?.let {
                ProfileImagePopupDialogFragment.newInstance(
                    imageUrl = it.photo,
                    username = it.username
                ).show(childFragmentManager, "ProfileImagePopupDialogFragment")
            }
        }
        binding.profileTopSection.editProfileBtn.setOnClickListener {
            findNavController().navigate(ProfileFragmentDirections.actionNavigationProfileToEditProfileFragment())
        }
        // FOLLOWERS SECTION CLICK
        binding.profileTopSection.followersSection.setOnClickListener {
            userDetails?.let {
                findNavController().navigate(
                    ProfileFragmentDirections.actionNavigationProfileToFollowersFragment(
                        followerArgs = FollowersNavArgs(
                            username = it.username
                        )
                    )
                )
            }
        }
        // FOLLOWING SECTION CLICK
        binding.profileTopSection.followingSection.setOnClickListener {
            userDetails?.let {
                findNavController().navigate(
                    ProfileFragmentDirections.actionNavigationProfileToFollowingFragment(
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
        binding.profileGridView.gridRecyclerView.adapter = null
        _binding = null
    }

    override fun onCreateOptionsMenu(menu: Menu, inflater: MenuInflater) {
        inflater.inflate(R.menu.my_profile_menu, menu)
        super.onCreateOptionsMenu(menu, inflater)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.menu_profile_settings -> {
                findNavController().navigate(ProfileFragmentDirections.actionNavigationProfileToAccountSettingsFragment())
                true
            }

            else -> super.onOptionsItemSelected(item)
        }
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
            postGridAdapter = PostGridAdapter(emptyList(), imageLoader, onPostClick = {
                findNavController().navigate(
                    ProfileFragmentDirections.actionNavigationProfileToNavigationPostDetail(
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

    private fun setupUserDetails(data: GetUserDetailsResDto?) {
        userDetails = data
        data?.let {
            // SET THE USERNAME
            binding.profileTopSection.username.text = it.username

            // SET FOLLOWERS COUNT
            binding.profileTopSection.followersCount.text = it.user.followerscount.toString()

            // SET FOLLOWING COUNT
            binding.profileTopSection.followingCount.text = it.user.followingcount.toString()

            // SET POST COUNT
            binding.profileTopSection.postCount.text = it.postCount.toString()

            // SETUP USER IMAGE
            val imageUrl = "${BuildConfig.IMAGE_BASE_URL}images/${data.photo}"
            if (data.photo.isNullOrEmpty()) {
                val initials = data.username.first().uppercaseChar().toString()
                val initialsDrawable =
                    createInitialsDrawable(binding.profileTopSection.userImage.context, initials)
                binding.profileTopSection.userImage.setImageDrawable(initialsDrawable)
            } else {
                imageLoader.loadImage(imageUrl, binding.profileTopSection.userImage)
            }
        }
    }
}