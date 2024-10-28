package com.meradost.ui.root.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.navigation.ui.AppBarConfiguration
import androidx.navigation.ui.setupWithNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.meradost.databinding.FragmentCommentsBinding
import com.meradost.libs.imageLoader.ImageLoader
import com.meradost.ui.root.adapters.CommentsAdapter
import com.meradost.ui.utils.SpaceItemDecoration
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class CommentsFragment : Fragment() {
    // TAG
    private val TAG = this::class.java.simpleName

    @Inject
    lateinit var imageLoader: ImageLoader

    // VIEW BINDING
    private var _binding: FragmentCommentsBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = FragmentCommentsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupAppBar()
        setupComments()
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


    private fun setupComments() {
        val comments = listOf(
            "Comment 1",
            "Comment 2",
            "Comment 3",
            "Comment 4",
            "Comment 5",
            "Comment 6",
            "Comment 7",
            "Comment 8",
            "Comment 9"
        )
        val adapter = CommentsAdapter(comments, imageLoader)
        // SETUP THE LAYOUT MANAGER
        binding.commentsRecyclerView.layoutManager = LinearLayoutManager(requireContext())
        // ADD ITEM DECORATION
        binding.commentsRecyclerView.addItemDecoration(
            SpaceItemDecoration(spacing = 16)
        )
        binding.commentsRecyclerView.adapter = adapter
    }
}