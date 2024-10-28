package com.meradost.ui.root.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.navigation.ui.AppBarConfiguration
import androidx.navigation.ui.setupWithNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.meradost.databinding.FragmentHomeBinding
import com.meradost.libs.imageLoader.ImageLoader
import com.meradost.libs.videoLoader.VideoLoader
import com.meradost.ui.root.adapters.PostAdapter
import com.meradost.ui.root.adapters.postContentAdapter.PostContent
import com.meradost.ui.root.adapters.postContentAdapter.PostItem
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
        setupAppBar()
        setupPosts()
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

    private fun setupPosts() {
        viewLifecycleOwner.lifecycleScope.launch {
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
            val adapter = PostAdapter(posts, imageLoader, videoLoader, onCommentClick = {
                navigateToComments()
            })
            // SETUP THE LAYOUT MANAGER
            binding.postsRecyclerView.layoutManager = LinearLayoutManager(requireContext())
            // SET THE ADAPTER
            binding.postsRecyclerView.adapter = adapter
        }
    }

    private fun navigateToComments() {
        findNavController().navigate(HomeFragmentDirections.actionNavigationHomeToCommentsFragment())
    }


}