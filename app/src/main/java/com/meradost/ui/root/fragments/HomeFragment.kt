package com.meradost.ui.root.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.Menu
import android.view.MenuInflater
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.MenuProvider
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.navigation.ui.AppBarConfiguration
import androidx.navigation.ui.setupWithNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.meradost.R
import com.meradost.databinding.FragmentHomeBinding
import com.meradost.libs.imageLoader.ImageLoader
import com.meradost.libs.videoLoader.VideoLoader
import com.meradost.ui.root.adapters.postAdapter.PostAdapter
import com.meradost.ui.root.adapters.postAdapter.PostItem
import com.meradost.ui.root.adapters.postContentAdapter.PostContent
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class HomeFragment : Fragment() {
    private val TAG = this::class.java.simpleName

    // VIEW BINDING
    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    @Inject
    lateinit var imageLoader: ImageLoader

    @Inject
    lateinit var videoLoader: VideoLoader

    private lateinit var postAdapter: PostAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // INITIALIZE VIEW BINDING
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        // SETUP ACTION MENU
        //  setupActionMenu()
        setHasOptionsMenu(true)
        setupAppBar()
        setupPosts()
    }

    override fun onCreateOptionsMenu(menu: Menu, inflater: MenuInflater) {
        inflater.inflate(R.menu.home_screen_menu, menu)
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

    private fun setupActionMenu() {
        val menuProvider = object : MenuProvider {
            override fun onCreateMenu(menu: Menu, menuInflater: MenuInflater) {
                menuInflater.inflate(R.menu.home_screen_menu, menu)
            }

            override fun onMenuItemSelected(menuItem: MenuItem): Boolean {
                return when (menuItem.itemId) {
                    R.id.menu_chats -> {
                        findNavController().navigate(HomeFragmentDirections.actionNavigationHomeToChatFragment())
                        true
                    }

                    else -> false
                }
            }
        }
        val menuHost = requireActivity()
        menuHost.apply {
            removeMenuProvider(menuProvider)
            addMenuProvider(menuProvider)
        }
    }


    override fun onDestroyView() {
        super.onDestroyView()
        // CLEAR THE ADAPTER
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
                items = emptyList(),
                imageLoader = imageLoader,
                videoLoader = videoLoader,
                onCommentClick = {
                    navigateToComments()
                },
                onAuthorNameClick = {
                    navigateToUserProfile()
                },
                onAuthorImageClick = {
                    navigateToUserProfile()
                }
            )

            val posts = listOf(
                PostItem(
                    authorName = "User 1", content = listOf(
                        PostContent.Image("https://picsum.photos/200/300"),
                        PostContent.Image("https://picsum.photos/200/300"),
                        PostContent.Image("https://picsum.photos/200/300"),
                        PostContent.Image("https://picsum.photos/200/300"),
                    )
                ),
                PostItem(
                    authorName = "User 2", content = listOf(
                        PostContent.Image("https://picsum.photos/200/300"),
                        PostContent.Image("https://picsum.photos/200/300"),
                        PostContent.Image("https://picsum.photos/200/300"),
                        PostContent.Image("https://picsum.photos/200/300"),
                    )
                ), PostItem(
                    authorName = "User 3", content = listOf(
                        PostContent.Image("https://picsum.photos/200/300"),
                        PostContent.Image("https://picsum.photos/200/300"),
                        PostContent.Image("https://picsum.photos/200/300"),
                        PostContent.Image("https://picsum.photos/200/300"),
                    )
                )
            )

            // SETUP THE LAYOUT MANAGER
            binding.postsRecyclerView.layoutManager = LinearLayoutManager(requireContext())
            // SET THE ADAPTER
            binding.postsRecyclerView.adapter = postAdapter
            // UPDATE THE ADAPTER
            postAdapter.updatePostItems(posts)
        }
    }

    private fun navigateToComments() {
        findNavController().navigate(HomeFragmentDirections.actionNavigationHomeToCommentsFragment())
    }

    private fun navigateToUserProfile() {
        findNavController().navigate(HomeFragmentDirections.actionNavigationHomeToUserProfileFragment())
    }


}