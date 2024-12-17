package com.meradost.ui.root.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.addTextChangedListener
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.navigation.ui.AppBarConfiguration
import androidx.navigation.ui.setupWithNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.meradost.data.models.searchUser.SearchUserReqDto
import com.meradost.data.remote.utils.NetworkResponse
import com.meradost.databinding.FragmentSearchBinding
import com.meradost.libs.imageLoader.ImageLoader
import com.meradost.ui.root.adapters.usersAdapter.UserItem
import com.meradost.ui.root.adapters.usersAdapter.UsersAdapter
import com.meradost.viewModels.user.UserViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class SearchFragment : Fragment() {
    private val TAG = this::class.java.simpleName

    // VIEW BINDING
    private var _binding: FragmentSearchBinding? = null
    private val binding get() = _binding!!

    // VIEW MODEL
    private val userViewModel: UserViewModel by viewModels()

    // IMAGE LOADER
    @Inject
    lateinit var imageLoader: ImageLoader


    // TO DEBOUNCE SEARCH INPUT
    // DELAY FOR 500 MILLISECONDS BEFORE PERFORMING SEARCH
    private var searchJob: Job? = null

    private lateinit var usersAdapter: UsersAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // INITIALIZE VIEW BINDING
        _binding = FragmentSearchBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupAppBar()
        setupUserList()
        // LOAD USERS INITIALLY
        userViewModel.listUsersInitial()
        // PERFORM SEARCH BASED ON TEXT INPUT QUERY
        binding.userSearchInput.addTextChangedListener {
            // DEBOUNCE SEARCH INPUT
            // DELAY FOR 500 MILLISECONDS BEFORE PERFORMING SEARCH
            searchJob?.cancel()
            searchJob = CoroutineScope(Dispatchers.Main).launch {
                delay(500)
                if (it.toString().isNotEmpty() || it.toString().isNotBlank()) {
                    userViewModel.searchUser(SearchUserReqDto(it.toString()))
                } else {
                    userViewModel.listUsersInitial()
                }
            }
        }

        // OBSERVE SEARCH RESULTS
        userViewModel.searchUserListResult.observe(viewLifecycleOwner) { response ->
            when (response) {
                is NetworkResponse.Loading -> {}

                is NetworkResponse.Success -> {
                    // UPDATE THE USERS ADAPTER WITH NEW CONTENT
                    response.data?.let { newList ->
                        usersAdapter.update(newItems = newList.map { UserItem.from(it) })
                    }
                }

                is NetworkResponse.Error -> {}
            }
        }
    }


    override fun onDestroyView() {
        super.onDestroyView()
        // MAKE THE ADAPTER NULL TO AVOID LEAKS
        binding.userListRecyclerView.adapter = null
        _binding = null
    }

    private fun setupUserList() {
        // SETUP SEARCH RESULTS ADAPTER
        usersAdapter = UsersAdapter(
            items = mutableListOf(),
            imageLoader = imageLoader,
            onUserItemClick = {
                findNavController().navigate(
                    SearchFragmentDirections.actionNavigationSearchToNavigationUserProfile(
                        username = it.user.username,
                        userId = it.user.id.toString()
                    )
                )
            }
        )
        // SETUP LAYOUT MANAGER
        binding.userListRecyclerView.layoutManager = LinearLayoutManager(requireContext())
        // SETUP ADAPTER
        binding.userListRecyclerView.adapter = usersAdapter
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

}