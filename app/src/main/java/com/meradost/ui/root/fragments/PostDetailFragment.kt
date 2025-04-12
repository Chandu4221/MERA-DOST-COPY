package com.meradost.ui.root.fragments

import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import androidx.navigation.ui.AppBarConfiguration
import androidx.navigation.ui.setupWithNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.PagerSnapHelper
import androidx.recyclerview.widget.RecyclerView
import com.ablanco.zoomy.Zoomy
import com.meradost.BuildConfig
import com.meradost.R
import com.meradost.config.AppConstants
import com.meradost.data.remote.dto.getReels.response.ReelItemResDto
import com.meradost.data.remote.utils.NetworkResponse
import com.meradost.databinding.FragmentPostDetailBinding
import com.meradost.di.qualifiers.TimeAgoFormatter
import com.meradost.libs.dataStore.DataStoreManager
import com.meradost.libs.exoPlayerManager.ExoPlayerManager
import com.meradost.libs.imageLoader.ImageLoader
import com.meradost.ui.root.adapters.postAdapter.PostItem
import com.meradost.ui.root.adapters.postContentAdapter.PostContentAdapter
import com.meradost.ui.utils.formatTimeAgo
import com.meradost.ui.utils.getMaterialColor
import com.meradost.viewModels.postDetails.PostDetailsViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

@AndroidEntryPoint
class PostDetailFragment : Fragment() {

    // TAG
    private val TAG = this::class.java.simpleName

    // VIEW BINDING
    private var _binding: FragmentPostDetailBinding? = null
    private val binding get() = _binding!!

    // USER VIEW MODEL
    private val postDetailsViewModel: PostDetailsViewModel by viewModels()

    @Inject
    lateinit var imageLoader: ImageLoader

    // EXOPLAYER MANAGER
    private lateinit var exoPlayerManager: ExoPlayerManager<String>


    @Inject
    @TimeAgoFormatter
    @JvmSuppressWildcards
    lateinit var timeAgoFormatter: (Long) -> String

    // nav args
    private val args: PostDetailFragmentArgs by navArgs()
    private val reelItem: ReelItemResDto? get() = args.reelItem
    private lateinit var postItem: PostItem

    @Inject
    lateinit var dataStoreManager: DataStoreManager
    private var loggedInUserId: String? = null
    private var loggedInUserName: String? = null

    // POST CONTENT ADAPTER
    private lateinit var postContentAdapter: PostContentAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = FragmentPostDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        // UPDATE POST ITEM
        postItem = PostItem.fromReelsResponseDtoToPostItem(reelItem!!)
        loggedInUserName = dataStoreManager.getStringPreferenceKey(AppConstants.USERNAME_KEY)
        // CREATE PLAYER POOL
        exoPlayerManager =
            ExoPlayerManager(context = requireContext(), initialPoolSize = 3, maxPoolSize = 5)

        // SETUP APP BAR
        setupAppBar()
        setupPostContentAdapter()
        setupDetails(postItem = postItem)
        // VIEW MODEL OBSERVERS
        postDetailsViewModel.postLikeResults.observe(viewLifecycleOwner) {
            when (it) {
                is NetworkResponse.Loading -> {}
                is NetworkResponse.Success -> {
                    // UPDATE THE POST ITEM WITH THE NEW LIKE COUNT
                    // AND LIKE STATUS
                    postItem = postItem.copy(
                        isLiked = !postItem.isLiked,
                        likeCount = if (postItem.isLiked) postItem.likeCount - 1 else postItem.likeCount + 1
                    )
                    setupDetails(postItem = postItem)
                }

                is NetworkResponse.Error -> {
                    Log.d(TAG, "${it.error}")
                }

                is NetworkResponse.Reset -> {}
            }
        }
        postDetailsViewModel.unlikePostResult.observe(viewLifecycleOwner) {
            when (it) {
                is NetworkResponse.Loading -> {}
                is NetworkResponse.Success -> {
                    // UPDATE THE POST ITEM WITH THE NEW LIKE COUNT
                    // AND LIKE STATUS
                    postItem = postItem.copy(
                        isLiked = !postItem.isLiked,
                        likeCount = if (postItem.isLiked) postItem.likeCount - 1 else postItem.likeCount + 1
                    )
                    setupDetails(postItem = postItem)
                }

                is NetworkResponse.Error -> {}
                is NetworkResponse.Reset -> {}
            }
        }
        // ====== CLICK LISTENERS ======
        // POST LIKE CLICK LISTENER
        binding.postDetail.postLike.setOnClickListener {
            // HANDLE LIKE CLICKED
            if (!postItem.isLiked) {
                postDetailsViewModel.postLike(reelId = postItem.reelId)
            } else {
                postDetailsViewModel.unlikePost(postId = postItem.reelId)
            }
        }
        // POST COMMENTS CLICK LISTENER
        binding.postDetail.postComments.setOnClickListener {
            navigateToComments(postId = postItem.reelId)
        }
        // POST VIEW ALL COMMENTS CLICK LISTENER
        binding.postDetail.postViewComments.setOnClickListener {
            navigateToComments(postId = postItem.reelId)
        }
        // POST SEND BTN CLICK LISTENER
        binding.postDetail.postSend.setOnClickListener {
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
        }
        // POST AUTHOR IMAGE CLICK
        binding.postDetail.postAuthorImage.setOnClickListener {
            ProfileImagePopupDialogFragment.newInstance(
                imageUrl = postItem.userPhoto,
                username = postItem.username
            ).show(childFragmentManager, "ProfileImagePopupDialogFragment")
        }
    }

    override fun onStop() {
        super.onStop()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        exoPlayerManager.releaseAllPlayers()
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

    private fun navigateToComments(postId: Int) {
        findNavController().navigate(
            PostDetailFragmentDirections.actionNavigationPostDetailToNavigationComments(
                postId = postId.toString()
            )
        )
    }

    private fun setupPostContentAdapter() {
        postContentAdapter = PostContentAdapter(
            createZoomyBuilder = { Zoomy.Builder(requireActivity()) },
            imageLoader = imageLoader,
            exoPlayerManager = exoPlayerManager,
            items = emptyList(),
        )
        // SET THE LAYOUT MANAGER
        binding.postDetail.postContentRecyclerView.layoutManager =
            LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
        // SET THE ADAPTER
        binding.postDetail.postContentRecyclerView.adapter = postContentAdapter
        // SET THE PAGE SNAP HELPER
        val snapHelper = PagerSnapHelper()
        snapHelper.attachToRecyclerView(binding.postDetail.postContentRecyclerView)
        // ADD SCROLL LISTENER
        binding.postDetail.postContentRecyclerView.addOnScrollListener(object :
            RecyclerView.OnScrollListener() {
            override fun onScrollStateChanged(recyclerView: RecyclerView, newState: Int) {
                super.onScrollStateChanged(recyclerView, newState)
                if (newState == RecyclerView.SCROLL_STATE_IDLE) {
                    val layoutManager = recyclerView.layoutManager as LinearLayoutManager
                    val visiblePosition = layoutManager.findFirstCompletelyVisibleItemPosition()
                    if (visiblePosition != RecyclerView.NO_POSITION) {
                        updateActiveItem(visiblePosition)
                    }
                }
            }
        })
    }

    private fun setupDetails(postItem: PostItem) {
        // POST DETAIL USERNAME
        binding.postDetail.postAuthorName.text = postItem.username
        // POST LIKES COUNT
        binding.postDetail.postLikeCount.text = "${postItem.likeCount} Likes"
        // POST DESCRIPTION
        binding.postDetail.postDescription.text = postItem.description
        // POST AUTHOR IMAGE
        postItem.userPhoto?.let {
            val imageUrl = "${BuildConfig.IMAGE_BASE_URL}images/${it}"
            imageLoader.loadImage(imageUrl, binding.postDetail.postAuthorImage)
        }
        // POSTED DATE
        binding.postDetail.postDate.text =
            formatTimeAgo(dateString = postItem.date, timeAgoFormatter = timeAgoFormatter)
        // UPDATE THE ADAPTER
        postContentAdapter.updateContent(postItem.content)
        // UPDATE THE ACTIVE ITEM INITIALLY
        updateActiveItem(0)
        // UPDATE LIKE ICON
        updateLikeIcon(postItem)
        // UPDATE LIKE COUNT
        updateLikeCount(postItem)
    }

    private fun updateActiveItem(position: Int) {
        if (postContentAdapter.itemCount > 1) {
            binding.postDetail.postCounter.visibility = View.VISIBLE
            binding.postDetail.postCounter.text = "${position + 1}/${postContentAdapter.itemCount}"
        } else {
            binding.postDetail.postCounter.visibility = View.GONE
        }
    }

    private fun updateLikeIcon(postItem: PostItem) {
        Log.d(TAG, "${postItem}")
        val likedIcon = R.drawable.outline_favorite_24
        val unlikeIcon = R.drawable.outline_favorite_border_24
        val likeIcon = if (postItem.isLiked) likedIcon else unlikeIcon
        binding.postDetail.postLike.setIconResource(likeIcon)
        val tintColor = if (postItem.isLiked) {
            Color.parseColor("#db222a")
        } else {
            getMaterialColor(requireContext(), com.google.android.material.R.attr.colorOnSurface)
        }
        binding.postDetail.postLike.iconTint = ColorStateList.valueOf(tintColor)
    }

    private fun updateLikeCount(postItem: PostItem) {
        binding.postDetail.postLikeCount.text = "${postItem.likeCount} Likes"
    }


}