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
import com.meradost.databinding.FragmentCommentsBinding
import com.meradost.libs.imageLoader.ImageLoader
import com.meradost.ui.root.adapters.commentsAdapter.CommentItem
import com.meradost.ui.root.adapters.commentsAdapter.CommentsAdapter
import com.meradost.ui.utils.SpaceItemDecoration
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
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

    private lateinit var commentsAdapter: CommentsAdapter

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
        // CLEAR THE ADAPTER
        binding.commentsRecyclerView.adapter = null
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
        viewLifecycleOwner.lifecycleScope.launch {

            commentsAdapter = CommentsAdapter(emptyList(), imageLoader)
            // SETUP THE LAYOUT MANAGER
            binding.commentsRecyclerView.layoutManager = LinearLayoutManager(requireContext())
            // ADD ITEM DECORATION
            binding.commentsRecyclerView.addItemDecoration(
                SpaceItemDecoration(spacing = 16)
            )
            binding.commentsRecyclerView.adapter = commentsAdapter

            // UPDATE COMMENTS
            val comments = listOf(
                CommentItem("Comment 1"),
                CommentItem("Comment 2"),
                CommentItem("Comment 3"),
                CommentItem("Comment 4"),
                CommentItem("Comment 5"),
                CommentItem("Comment 6"),
                CommentItem("Comment 7"),
                CommentItem("Comment 8"),
                CommentItem("Comment 9"),
                CommentItem("Comment 10"),
            )
            commentsAdapter.update(comments)
        }
    }
}