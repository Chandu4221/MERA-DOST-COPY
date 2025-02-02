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
import com.meradost.databinding.FragmentFollowersBinding
import com.meradost.libs.imageLoader.ImageLoader
import com.meradost.ui.root.adapters.followersAdapter.FollowerItem
import com.meradost.ui.root.adapters.followersAdapter.FollowersAdapter
import com.meradost.ui.root.navArgs.FollowersNavArgs
import com.meradost.ui.utils.SpaceItemDecoration
import com.meradost.viewModels.followers.FollowersViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class FollowersFragment : Fragment() {

    // TAG
    private val TAG = FollowersFragment::class.java.simpleName

    // VIEW BINDING
    private var _binding: FragmentFollowersBinding? = null
    private val binding get() = _binding!!

    @Inject
    lateinit var imageLoader: ImageLoader

    // FOLLOWERS ADAPTER
    private lateinit var followersAdapter: FollowersAdapter

    // FOLLOWER VIEW MODEL
    private val followersViewModel: FollowersViewModel by viewModels()

    //NAV ARGS
    private val args: FollowersFragmentArgs by navArgs()
    private val followersArgs: FollowersNavArgs by lazy { args.followerArgs }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = FragmentFollowersBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupAppBar()
        setupFollowersAdapter()

        // VIEW MODEL OBSERVERS
        followersViewModel.followersListResult.observe(viewLifecycleOwner) {
            when (it) {
                is NetworkResponse.Error -> {}
                is NetworkResponse.Loading -> {}
                is NetworkResponse.Reset -> {}
                is NetworkResponse.Success -> {

                    if (it.data?.isEmpty() == true) {
                        binding.noFollowersLayout.visibility = View.VISIBLE
                        binding.followersRecyclerView.visibility = View.GONE
                    } else {
                        binding.noFollowersLayout.visibility = View.GONE
                        binding.followersRecyclerView.visibility = View.VISIBLE
                    }

                    it.data?.let { followersList ->
                        followersAdapter.update(followersList.map { item ->
                            FollowerItem.fromFollowerResDto(item)
                        })
                    }
                }
            }
        }
        // API CALL
        followersViewModel.getFollowersList(username = followersArgs.username)
    }


    override fun onDestroyView() {
        super.onDestroyView()
        // CLEAR THE ADAPTER
        binding.followersRecyclerView.adapter = null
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

    // SETUP FOLLOWERS ADAPTER
    private fun setupFollowersAdapter() {
        viewLifecycleOwner.lifecycleScope.launch {
            followersAdapter = FollowersAdapter(
                items = emptyList(),
                imageLoader = imageLoader,
                onItemClickListener = {
                    // NAVIGATE TO USER PROFILE FRAGMENT
                    findNavController().navigate(
                        FollowersFragmentDirections.actionNavigationFollowersToNavigationUserProfile(
                            username = it.username,
                            userId = it.id
                        )
                    )
                }
            )
            // SETUP THE LAYOUT MANAGER
            binding.followersRecyclerView.layoutManager = LinearLayoutManager(requireContext())
            // ADD ITEM DECORATION
            binding.followersRecyclerView.addItemDecoration(SpaceItemDecoration(spacing = 16))

            binding.followersRecyclerView.adapter = followersAdapter
        }

    }


}