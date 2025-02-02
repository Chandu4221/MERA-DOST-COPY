package com.meradost.ui.root.fragments

import android.os.Bundle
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
import androidx.recyclerview.widget.LinearLayoutManager
import com.meradost.data.remote.utils.NetworkResponse
import com.meradost.databinding.FragmentFollowingBinding
import com.meradost.libs.imageLoader.ImageLoader
import com.meradost.ui.root.adapters.followingAdapter.FollowingAdapter
import com.meradost.ui.root.adapters.followingAdapter.FollowingItem
import com.meradost.ui.root.navArgs.FollowingNavArgs
import com.meradost.ui.utils.SpaceItemDecoration
import com.meradost.viewModels.following.FollowingViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class FollowingFragment : Fragment() {

    // TAG
    private val TAG = FollowingFragment::class.java.simpleName

    // VIEW BINDING
    private var _binding: FragmentFollowingBinding? = null
    private val binding get() = _binding!!

    @Inject
    lateinit var imageLoader: ImageLoader

    // FOLLOWING ADAPTER
    private lateinit var followingAdapter: FollowingAdapter

    // FOLLOWING VIEW MODEL
    private val followingViewModel: FollowingViewModel by viewModels()

    // NAV ARGS
    private val args: FollowingFragmentArgs by navArgs()
    private val followingArgs: FollowingNavArgs by lazy { args.followingArgs }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = FragmentFollowingBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupAppBar()
        setupFollowingAdapter()

        // VIEW MODEL OBSERVERS
        followingViewModel.followingListResult.observe(viewLifecycleOwner) {
            when (it) {
                is NetworkResponse.Error -> {}
                is NetworkResponse.Loading -> {}
                is NetworkResponse.Reset -> {}
                is NetworkResponse.Success -> {

                    if (it.data?.isEmpty() == true) {
                        binding.noFollowingLayout.visibility = View.VISIBLE
                        binding.followingRecyclerView.visibility = View.GONE
                    } else {
                        binding.noFollowingLayout.visibility = View.GONE
                        binding.followingRecyclerView.visibility = View.VISIBLE
                    }

                    it.data?.let { followingList ->
                        followingAdapter.update(followingList.map { item ->
                            FollowingItem.fromFollowingResDto(item)
                        })
                    }
                }
            }

        }

        // API CALL
        followingViewModel.getFollowingList(username = followingArgs.username)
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

    private fun setupFollowingAdapter() {
        viewLifecycleOwner.lifecycleScope.launch {
            followingAdapter = FollowingAdapter(
                items = emptyList(),
                imageLoader = imageLoader,
                onItemClickListener = {
                    // NAVIGATE TO USER PROFILE
                    findNavController().navigate(
                        FollowingFragmentDirections.actionNavigationFollowingToNavigationUserProfile(
                            username = it.username,
                            userId = it.id
                        )
                    )
                }
            )
            // SETUP THE LAYOUT MANAGER
            binding.followingRecyclerView.layoutManager = LinearLayoutManager(requireContext())
            // ADD ITEM DECORATION
            binding.followingRecyclerView.addItemDecoration(SpaceItemDecoration(spacing = 16))
            binding.followingRecyclerView.adapter = followingAdapter

        }
    }


}