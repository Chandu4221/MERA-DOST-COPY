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
import androidx.navigation.fragment.navArgs
import androidx.navigation.ui.AppBarConfiguration
import androidx.navigation.ui.setupWithNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.meradost.data.remote.dto.createComment.request.CreateCommentReqDto
import com.meradost.data.remote.utils.NetworkResponse
import com.meradost.databinding.FragmentCommentsBinding
import com.meradost.di.qualifiers.TimeAgoFormatter
import com.meradost.libs.imageLoader.ImageLoader
import com.meradost.ui.root.adapters.commentsAdapter.CommentItem
import com.meradost.ui.root.adapters.commentsAdapter.CommentsAdapter
import com.meradost.ui.utils.SpaceItemDecoration
import com.meradost.viewModels.comment.CommentsViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class CommentsFragment : Fragment() {
    // TAG
    private val TAG = this::class.java.simpleName

    @Inject
    lateinit var imageLoader: ImageLoader

    @Inject
    @TimeAgoFormatter
    @JvmSuppressWildcards
    lateinit var timeAgoFormatter: (Long) -> String

    // VIEW BINDING
    private var _binding: FragmentCommentsBinding? = null
    private val binding get() = _binding!!

    // VIEW MODEL
    // private val userViewModel: UserViewModel by viewModels()
    private val commentsViewModel: CommentsViewModel by viewModels()
    private lateinit var commentsAdapter: CommentsAdapter


    // NAV ARGS
    private val args: CommentsFragmentArgs by navArgs()
    private val postId: String by lazy { args.postId }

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
        // VIEWMODEL OBSERVER
        commentsViewModel.getCommentsByPostIdResults.observe(viewLifecycleOwner) {
            when (it) {
                is NetworkResponse.Error -> {
                    Log.d(TAG, "${it.error}")
                }

                is NetworkResponse.Loading -> {}
                is NetworkResponse.Success -> {
                    // CONVERT THE NETWORK RESPONSE TO LIST ITEM
                    val comments = it.data?.map {
                        CommentItem.from(it)
                    }
                    // IF IT IS NOT EMPTY
                    // UPDATE THE ADAPTER
                    comments?.let {
                        commentsAdapter.update(comments)
                    }
                }

                is NetworkResponse.Reset -> {}
            }
        }

        // CREATE COMMENT OBSERVER
        commentsViewModel.createCommentResult.observe(viewLifecycleOwner) {
            when (it) {
                is NetworkResponse.Error -> {
                    Log.d(TAG, "${it.error}")
                }

                is NetworkResponse.Loading -> {}
                is NetworkResponse.Success -> {
                    commentsViewModel.getCommentsByPostId(postId)
                }

                is NetworkResponse.Reset -> {}
            }
        }

        // API CALL
        commentsViewModel.getCommentsByPostId(postId)

        // BTN CLICK LISTENER
        binding.msgSendBtn.setOnClickListener {
            val comment = binding.msgInput.text.trim().toString()
            // IF COMMENT IS NULL DON'T POST THE COMMENT
            if (comment.isEmpty()) return@setOnClickListener
            // CREATE THE COMMENT
            commentsViewModel.createComment(
                commentReqDto = CreateCommentReqDto(
                    postId = postId,
                    content = comment,
//                    date = getCurrentFormattedDate(Date())
                    date = System.currentTimeMillis().toString()
                )
            )
            // CLEAR THE INPUT
            binding.msgInput.text.clear()
        }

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
            commentsAdapter = CommentsAdapter(
                items = emptyList(),
                imageLoader = imageLoader,
                timeAgoFormatter = timeAgoFormatter
            )
            // SETUP THE LAYOUT MANAGER
            binding.commentsRecyclerView.layoutManager = LinearLayoutManager(requireContext())
            // ADD ITEM DECORATION
            binding.commentsRecyclerView.addItemDecoration(
                SpaceItemDecoration(spacing = 16)
            )
            binding.commentsRecyclerView.adapter = commentsAdapter
        }
    }
}