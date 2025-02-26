package com.meradost.ui.root.fragments

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import androidx.navigation.ui.AppBarConfiguration
import androidx.navigation.ui.setupWithNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.PagerSnapHelper
import androidx.recyclerview.widget.RecyclerView
import com.meradost.databinding.FragmentPostUploadPreviewBinding
import com.meradost.libs.imageLoader.ImageLoader
import com.meradost.libs.videoLoader.VideoLoader
import com.meradost.ui.root.adapters.postUploadPreviewAdapter.PostUploadPreviewAdapter
import com.meradost.ui.utils.percentOf
import com.meradost.viewModels.post.PostViewModel
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class PostUploadPreviewFragment : Fragment() {

    // TAG
    private val TAG = this::class.java.simpleName

    // VIEW BINDING
    private var _binding: FragmentPostUploadPreviewBinding? = null
    private val binding get() = _binding!!

    @Inject
    lateinit var imageLoader: ImageLoader

    @Inject
    lateinit var videoLoader: VideoLoader

    // POST UPLOAD PREVIEW ADAPTER
    private lateinit var postUploadPreviewAdapter: PostUploadPreviewAdapter

    // POST VIEW MODEL
    private val postViewModel: PostViewModel by activityViewModels()


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        _binding = FragmentPostUploadPreviewBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupAppBar()
        setupPostUploadPreviewAdapter()

        // OBSERVE POST VIEW MODEL PICKUP ITEMS
        postViewModel.pickedUpMediaItems.observe(viewLifecycleOwner) { items ->
            Log.d(TAG, "onViewCreated: $items")
            postUploadPreviewAdapter.updateItems(items)
        }

        // CLICK LISTENER
        binding.proceedToNextBtn.setOnClickListener {
            findNavController().navigate(PostUploadPreviewFragmentDirections.actionNavigationPostUploadPreviewToPostCreateFragment())
        }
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


    private fun setupPostUploadPreviewAdapter() {
        postUploadPreviewAdapter = PostUploadPreviewAdapter(
            items = emptyList(),
            imageLoader = imageLoader,
            videoLoader = videoLoader
        )

        binding.postUploadPreviewRecyclerView.apply {
            adapter = postUploadPreviewAdapter
            layoutManager = object : LinearLayoutManager(context, HORIZONTAL, false) {
                override fun checkLayoutParams(lp: RecyclerView.LayoutParams): Boolean {
                    lp.width = 85 percentOf width
                    return true
                }
            }
            // Add SnapHelper for snapping behavior
            val snapHelper = PagerSnapHelper()
            snapHelper.attachToRecyclerView(this)


            addOnScrollListener(object : RecyclerView.OnScrollListener() {
                override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                    super.onScrolled(recyclerView, dx, dy)
                    val layoutManager = recyclerView.layoutManager as LinearLayoutManager
                    val firstVisibleItemPosition = layoutManager.findFirstVisibleItemPosition()
                    val lastVisibleItemPosition = layoutManager.findLastVisibleItemPosition()

                    for (i in firstVisibleItemPosition..lastVisibleItemPosition) {
                        val viewHolder = recyclerView.findViewHolderForAdapterPosition(i)
                        if (viewHolder is PostUploadPreviewAdapter.VideoViewHolder) {
                            if (!viewHolder.isPlaying()) {
                                viewHolder.play()
                            }
                        }
                    }

                    val notVisiblePositions = (0 until firstVisibleItemPosition) + (lastVisibleItemPosition + 1 until recyclerView.adapter!!.itemCount)
                    for (i in notVisiblePositions) {
                        val viewHolder = recyclerView.findViewHolderForAdapterPosition(i)
                        if (viewHolder is PostUploadPreviewAdapter.VideoViewHolder) {
                            if (viewHolder.isPlaying()) {
                                viewHolder.pause()
                            }
                        }
                    }
                }
            })


        }
    }


}