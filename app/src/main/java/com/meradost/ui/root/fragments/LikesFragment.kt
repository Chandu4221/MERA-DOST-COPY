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
import com.meradost.databinding.FragmentLikesBinding
import com.meradost.libs.imageLoader.ImageLoader
import com.meradost.ui.root.adapters.likesAdapter.LikeItem
import com.meradost.ui.root.adapters.likesAdapter.LikesAdapter
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class LikesFragment : Fragment() {
    private val TAG = this::class.java.simpleName

    // VIEW BINDING
    private var _binding: FragmentLikesBinding? = null
    private val binding get() = _binding!!

    @Inject
    lateinit var imageLoader: ImageLoader

    private lateinit var likesAdapter: LikesAdapter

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
            likesAdapter = LikesAdapter(emptyList(), imageLoader)
            binding.likesRecyclerView.adapter = likesAdapter
            // SET THE LAYOUT MANAGER
            binding.likesRecyclerView.layoutManager = LinearLayoutManager(requireContext())
            // SET THE ADAPTER
            binding.likesRecyclerView.adapter = likesAdapter

            // UPDATE LIKES ADAPTER
            val newLikesList = listOf(
                LikeItem("User 1"),
                LikeItem("User 2"),
                LikeItem("User 3"),
                LikeItem("User 4"),
                LikeItem("User 5"),
            )
            likesAdapter.update(newLikesList)
        }

    }

}