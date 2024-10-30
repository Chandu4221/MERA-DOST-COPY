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
import androidx.recyclerview.widget.GridLayoutManager
import com.meradost.databinding.FragmentProfileBinding
import com.meradost.libs.imageLoader.ImageLoader
import com.meradost.ui.root.adapters.postContentAdapter.PostContent
import com.meradost.ui.root.adapters.postGridAdapter.PostGridAdapter
import com.meradost.ui.utils.SpaceItemDecoration
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class ProfileFragment : Fragment() {
    private val TAG = this::class.java.simpleName

    // VIEW BINDING
    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!

    // IMAGE LOADER
    @Inject
    lateinit var imageLoader: ImageLoader

    private lateinit var postGridAdapter: PostGridAdapter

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
        setupAppBar()
        setupPostGrid()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        binding.profileGridView.gridRecyclerView.adapter = null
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

            postGridAdapter = PostGridAdapter(emptyList(), imageLoader)
            // SETUP LAYOUT MANAGER
            binding.profileGridView.gridRecyclerView.layoutManager =
                GridLayoutManager(requireContext(), 3)
            // ADD SPACE
            binding.profileGridView.gridRecyclerView.addItemDecoration(
                SpaceItemDecoration(spacing = 1)
            )
            binding.profileGridView.gridRecyclerView.adapter = postGridAdapter
            // UPDATE CONTENT
            val posts = listOf(
                PostContent.Image("https://picsum.photos/200/300"),
                PostContent.Image("https://picsum.photos/200/300"),
                PostContent.Image("https://picsum.photos/200/300"),
                PostContent.Image("https://picsum.photos/200/300"),
                PostContent.Image("https://picsum.photos/200/300"),
                PostContent.Image("https://picsum.photos/200/300"),
                PostContent.Image("https://picsum.photos/200/300"),
                PostContent.Image("https://picsum.photos/200/300"),
                PostContent.Image("https://picsum.photos/200/300"),
                PostContent.Image("https://picsum.photos/200/300"),
                PostContent.Image("https://picsum.photos/200/300"),
            )
            postGridAdapter.update(posts)
        }


    }


}