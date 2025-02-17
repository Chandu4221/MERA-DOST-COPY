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
import com.meradost.config.AppConstants
import com.meradost.data.models.searchUser.SearchUserReqDto
import com.meradost.data.remote.utils.NetworkResponse
import com.meradost.databinding.FragmentSearchBinding
import com.meradost.libs.dataStore.DataStoreManager
import com.meradost.libs.imageLoader.ImageLoader
import com.meradost.ui.root.adapters.usersAdapter.UserItem
import com.meradost.ui.root.adapters.usersAdapter.UsersAdapter
import com.meradost.viewModels.search.SearchViewModel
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
    private val searchViewModel: SearchViewModel by viewModels()

    // IMAGE LOADER
    @Inject
    lateinit var imageLoader: ImageLoader

    @Inject
    lateinit var dataStoreManager: DataStoreManager
    private var loggedInUserId: String? = null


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
        loggedInUserId = dataStoreManager.getStringPreferenceKey(AppConstants.USER_ID_KEY)
        setupAppBar()
        setupUserList()
        // LOAD USERS INITIALLY
        searchViewModel.listUsersInitial()
        // PERFORM SEARCH BASED ON TEXT INPUT QUERY
        binding.userSearchInput.addTextChangedListener {
            // DEBOUNCE SEARCH INPUT
            // DELAY FOR 500 MILLISECONDS BEFORE PERFORMING SEARCH
            searchJob?.cancel()
            searchJob = CoroutineScope(Dispatchers.Main).launch {
                delay(500)
                if (it.toString().isNotEmpty() || it.toString().isNotBlank()) {
                    searchViewModel.searchUser(SearchUserReqDto(it.toString()))
                } else {
                    searchViewModel.listUsersInitial()
                }
            }
        }

        // OBSERVE SEARCH RESULTS
        searchViewModel.searchUserListResult.observe(viewLifecycleOwner) { response ->
            when (response) {
                is NetworkResponse.Loading -> {}

                is NetworkResponse.Success -> {
                    // UPDATE THE USERS ADAPTER WITH NEW CONTENT
                    response.data?.let { newList ->
                        val filteredList = newList.filter { it.id != loggedInUserId?.toInt() }
                        usersAdapter.update(newItems = filteredList.map {
                            UserItem.fromUserResToUserItem(
                                it
                            )
                        })
                    }
                }

                is NetworkResponse.Error -> {}
                is NetworkResponse.Reset -> {}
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
                        username = it.username,
                        userId = it.id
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