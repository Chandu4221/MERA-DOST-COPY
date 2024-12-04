package com.meradost.ui.root.fragments

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.meradost.config.AppConstants
import com.meradost.data.remote.utils.NetworkResponse
import com.meradost.databinding.FragmentChatListBinding
import com.meradost.libs.dataStore.DataStoreManager
import com.meradost.libs.imageLoader.ImageLoader
import com.meradost.libs.loadingScreen.LoadingScreenManager
import com.meradost.ui.root.adapters.usersAdapter.UserItem
import com.meradost.ui.root.adapters.usersAdapter.UsersAdapter
import com.meradost.viewModels.user.UserViewModel
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class ChatListFragment : Fragment() {

    companion object {
        enum class ChatType {
            FRIENDS, OTHERS
        }

        private const val ARG_CHAT_TYPE = "chat_type"
        fun newInstance(chatType: ChatType): ChatListFragment {
            val fragment = ChatListFragment()
            val args = Bundle()
            args.putSerializable(ARG_CHAT_TYPE, chatType)
            fragment.arguments = args
            return fragment
        }
    }

    // TAG
    private val TAG = this::class.java.simpleName

    // VIEW MODEL
    private val userViewModel: UserViewModel by viewModels()

    // VIEW BINDING
    private var _binding: FragmentChatListBinding? = null
    private val binding get() = _binding!!

    private lateinit var usersAdapter: UsersAdapter

    @Inject
    lateinit var imageLoader: ImageLoader

    @Inject
    lateinit var dataStoreManager: DataStoreManager

    // LOADING SCREEN MANAGER
    private lateinit var loadingScreenManager: LoadingScreenManager

    private var currentLoggedInUserId: String? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = FragmentChatListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        // SETUP LOADING SCREEN MANAGER
        loadingScreenManager = LoadingScreenManager(parentFragmentManager)
        // SETUP THE CHAT LIST ADAPTER
        setupChatList()
        // GET THE CHAT TYPE FROM ARGS
        val chatType = arguments?.getSerializable(ARG_CHAT_TYPE) as? ChatType
        Log.d(TAG, "CHAT_TYPE $chatType")
        // CURRENT LOGGED IN USER ID
        currentLoggedInUserId = dataStoreManager.getStringPreferenceKey(AppConstants.USER_ID_KEY)
        // VIEW MODEL OBSERVERS
        userViewModel.userListResult.observe(viewLifecycleOwner) {
            when (it) {
                is NetworkResponse.Loading -> {
                    // SHOW LOADING SCREEN
                    loadingScreenManager.showLoadingScreen()
                }

                is NetworkResponse.Success -> {
                    // HIDE LOADING SCREEN
                    loadingScreenManager.hideLoadingScreen()
                    it.data?.let { usersListRes ->
                        when (chatType) {
                            ChatType.FRIENDS -> {
                                if (currentLoggedInUserId == null) {
                                    return@observe
                                }
                                // UPDATE THE USERS ADAPTER
                                usersAdapter.update(usersListRes.filter { user ->
                                    // FILTER CURRENT LOGGED IN USER FROM OTHER USERS
                                    user.id != currentLoggedInUserId!!.toInt()
                                }.map { UserItem.from(it) })
                            }

                            ChatType.OTHERS -> {
                                // UPDATE THE USERS ADAPTER
                                usersAdapter.update(usersListRes.map { UserItem.from(it) })
                            }

                            else -> {}
                        }
                    }
                }

                is NetworkResponse.Error -> {
                    // HIDE LOADING SCREEN
                    loadingScreenManager.hideLoadingScreen()
                }

                else -> {}
            }
        }
        // GET THE USERS LIST FROM API
        userViewModel.listUser()
    }

    private fun setupChatList() {
        usersAdapter = UsersAdapter(
            items = emptyList(),
            imageLoader = imageLoader,
            onUserItemClick = {
                // NAVIGATE TO CHAT MESSAGES FRAGMENT
                findNavController().navigate(
                    ChatFragmentDirections.actionNavigationChatToChatMessagesFragment(
                        it
                    )
                )
            },
        )
        binding.usersRecyclerView.adapter = usersAdapter
        binding.usersRecyclerView.layoutManager = LinearLayoutManager(requireContext())
    }

    override fun onDestroyView() {
        super.onDestroyView()
        binding.usersRecyclerView.adapter = null
        _binding = null
    }
}