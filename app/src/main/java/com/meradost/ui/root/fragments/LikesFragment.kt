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
import androidx.navigation.ui.AppBarConfiguration
import androidx.navigation.ui.setupWithNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.meradost.config.AppConstants
import com.meradost.data.remote.utils.NetworkResponse
import com.meradost.databinding.FragmentLikesBinding
import com.meradost.libs.dataStore.DataStoreManager
import com.meradost.libs.imageLoader.ImageLoader
import com.meradost.ui.root.adapters.likesAdapter.LikesAdapter
import com.meradost.viewModels.like.LikeViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class LikesFragment : Fragment() {
    private val TAG = this::class.java.simpleName

    // VIEW MODEL
    private val likeViewModel: LikeViewModel by viewModels()

    // VIEW BINDING
    private var _binding: FragmentLikesBinding? = null
    private val binding get() = _binding!!

    @Inject
    lateinit var imageLoader: ImageLoader

    private lateinit var likesAdapter: LikesAdapter

    @Inject
    lateinit var dataStoreManager: DataStoreManager
    private var userId: String? = null
    private var userName: String? = null


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // INITIALIZE VIEW BINDING
        _binding = FragmentLikesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupAppBar()
        setupLikes()
        // GET USER_ID AND USERNAME FORM DATASTORE
        userId = dataStoreManager.getStringPreferenceKey(AppConstants.USER_ID_KEY)
        userName = dataStoreManager.getStringPreferenceKey(AppConstants.USERNAME_KEY)

        // OBSERVE LIKES
        likeViewModel.reelLikesResult.observe(viewLifecycleOwner) {
            when (it) {
                is NetworkResponse.Error -> {
                    Log.d(TAG, "ERROR ${it.error}")
                }

                is NetworkResponse.Loading -> {}
                is NetworkResponse.Success -> {
                    it.data?.let { reelLikesData -> likesAdapter.update(reelLikesData) }
                }

                is NetworkResponse.Reset -> {}
            }
        }
        // USER LIKES API CALL
        likeViewModel.reelLikes()
    }


    override fun onDestroyView() {
        super.onDestroyView()
        binding.likesRecyclerView.adapter = null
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


    private fun setupLikes() {
        viewLifecycleOwner.lifecycleScope.launch {
            likesAdapter =
                LikesAdapter(items = emptyList(), imageLoader = imageLoader, onItemClickListener = {
                    // IF USER_ID IS SAME AS LIKED_BY_USER_ID THEN NAVIGATE TO PROFILE
                    if (it.likedByUserId == userId?.toInt()) {
                        findNavController().navigate(
                            LikesFragmentDirections.actionNavigationLikesToNavigationProfile()
                        )
                        return@LikesAdapter
                    }
                    // ELSE NAVIGATE TO USER PROFILE
                    findNavController().navigate(
                        LikesFragmentDirections.actionNavigationLikesToNavigationUserProfile(
                            username = it.likedByUserName,
                            userId = it.likedByUserId.toString()
                        )
                    )
                })
            // SET THE LAYOUT MANAGER
            binding.likesRecyclerView.layoutManager = LinearLayoutManager(requireContext())
            // SET THE ADAPTER
            binding.likesRecyclerView.adapter = likesAdapter
        }

    }

}