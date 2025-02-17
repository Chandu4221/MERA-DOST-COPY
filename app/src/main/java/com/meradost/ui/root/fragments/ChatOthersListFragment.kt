package com.meradost.ui.root.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.meradost.config.AppConstants
import com.meradost.data.remote.utils.NetworkResponse
import com.meradost.databinding.FragmentChatOthersListBinding
import com.meradost.libs.dataStore.DataStoreManager
import com.meradost.libs.imageLoader.ImageLoader
import com.meradost.ui.root.adapters.usersAdapter.UserItem
import com.meradost.ui.root.adapters.usersAdapter.UsersAdapter
import com.meradost.ui.root.navArgs.ChatMessagesNavArgs
import com.meradost.viewModels.chatOthersList.ChatOthersListViewModel
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class ChatOthersListFragment : Fragment() {

    // TAG
    private val TAG = this::class.java.simpleName

    // VIEW BINDING
    private var _binding: FragmentChatOthersListBinding? = null
    private val binding get() = _binding!!


    private lateinit var usersAdapter: UsersAdapter


    // VIEW MODEL
    // private val userViewModel: UserViewModel by viewModels()
    private val chatOthersListViewModel: ChatOthersListViewModel by viewModels()

    @Inject
    lateinit var imageLoader: ImageLoader

    @Inject
    lateinit var dataStoreManager: DataStoreManager


    private var currentLoggedInUserId: String? = null


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = FragmentChatOthersListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        // SETUP THE CHAT LIST ADAPTER
        setupChatList()
        // CURRENT LOGGED IN USER ID
        currentLoggedInUserId = dataStoreManager.getStringPreferenceKey(AppConstants.USER_ID_KEY)
        // VIEW MODEL OBSERVERS
        chatOthersListViewModel.userListResult.observe(viewLifecycleOwner) {
            when (it) {
                is NetworkResponse.Loading -> {}
                is NetworkResponse.Success -> {
                    it.data?.let { usersListRes ->
                        // UPDATE THE USERS ADAPTER
                        usersAdapter.update(usersListRes.map { UserItem.fromUserResToUserItem(it) })
                    }
                }

                is NetworkResponse.Error -> {
                    Toast.makeText(requireContext(), "Could not load users", Toast.LENGTH_SHORT)
                        .show()
                }

                else -> {}
            }
        }
        // GET THE USERS LIST FROM API
        chatOthersListViewModel.listUser()
    }


    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private fun setupChatList() {
        usersAdapter = UsersAdapter(
            items = emptyList(),
            imageLoader = imageLoader,
            onUserItemClick = {
                // NAVIGATE TO CHAT MESSAGES FRAGMENT
                findNavController().navigate(
                    ChatFragmentDirections.actionNavigationChatToChatMessagesFragment(
                        chatMsgNavArg = ChatMessagesNavArgs(
                            userId = it.id,
                            username = it.username,
                            photo = it.photo
                        )
                    )
                )
            },
        )
        binding.usersRecyclerView.adapter = usersAdapter
        binding.usersRecyclerView.layoutManager = LinearLayoutManager(requireContext())
    }
}