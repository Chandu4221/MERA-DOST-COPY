package com.meradost.ui.root.fragments

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.meradost.data.models.core.User
import com.meradost.databinding.FragmentChatListBinding
import com.meradost.libs.imageLoader.ImageLoader
import com.meradost.ui.root.adapters.usersAdapter.UserItem
import com.meradost.ui.root.adapters.usersAdapter.UsersAdapter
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

    // VIEW BINDING
    private var _binding: FragmentChatListBinding? = null
    private val binding get() = _binding!!

    private lateinit var chatAdapter: UsersAdapter

    @Inject
    lateinit var imageLoader: ImageLoader

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = FragmentChatListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        // SETUP THE CHAT LIST ADAPTER
        setupChatList()
        // GET THE CHAT TYPE
        val chatType = arguments?.getSerializable(ARG_CHAT_TYPE) as? ChatType
        Log.d(TAG, "CHAT_TYPE $chatType")
        // DISPLAY THE CHATS
        when (chatType) {
            ChatType.FRIENDS -> {
                // DISPLAY FRIENDS CHATS
                val friends = listOf(
                    UserItem(
                        user = User(
                            email = "user1@email",
                            username = "Friend 1",
                            id = 1,
                            mobile = "1111111111"
                        ),
                    ),
                    UserItem(
                        user = User(
                            email = "user2@email",
                            username = "Friend 2",
                            id = 2,
                            mobile = "2222222222"
                        )
                    ),
                    UserItem(
                        user = User(
                            email = "user3@email",
                            username = "Friend 3",
                            id = 3, mobile = "3333333333"
                        )
                    ),
                    UserItem(
                        user = User(
                            email = "user1@email",
                            username = "Friend 1",
                            id = 1,
                            mobile = "1111111111"
                        ),
                    ),
                    UserItem(
                        user = User(
                            email = "user2@email",
                            username = "Friend 2",
                            id = 2,
                            mobile = "2222222222"
                        )
                    ),
                    UserItem(
                        user = User(
                            email = "user3@email",
                            username = "Friend 3",
                            id = 3, mobile = "3333333333"
                        )
                    ),
                    UserItem(
                        user = User(
                            email = "user1@email",
                            username = "Friend 1",
                            id = 1,
                            mobile = "1111111111"
                        ),
                    ),
                    UserItem(
                        user = User(
                            email = "user2@email",
                            username = "Friend 2",
                            id = 2,
                            mobile = "2222222222"
                        )
                    ),
                    UserItem(
                        user = User(
                            email = "user3@email",
                            username = "Friend 3",
                            id = 3, mobile = "3333333333"
                        )
                    )
                )
                chatAdapter.update(friends)
            }

            ChatType.OTHERS -> {
                // DISPLAY OTHERS CHATS
                val friends = listOf(
                    UserItem(
                        user = User(
                            email = "user1@email",
                            username = "Other 1",
                            id = 1,
                            mobile = "1111111111"
                        ),
                    ),
                    UserItem(
                        user = User(
                            email = "user2@email",
                            username = "Other 2",
                            id = 2,
                            mobile = "2222222222"
                        )
                    ),
                    UserItem(
                        user = User(
                            email = "user3@email",
                            username = "Other 3",
                            id = 3, mobile = "3333333333"
                        )
                    ),
                    UserItem(
                        user = User(
                            email = "user1@email",
                            username = "Other 1",
                            id = 1,
                            mobile = "1111111111"
                        ),
                    ),
                    UserItem(
                        user = User(
                            email = "user2@email",
                            username = "Other 2",
                            id = 2,
                            mobile = "2222222222"
                        )
                    ),
                    UserItem(
                        user = User(
                            email = "user3@email",
                            username = "Other 3",
                            id = 3, mobile = "3333333333"
                        )
                    ), UserItem(
                        user = User(
                            email = "user1@email",
                            username = "Other 1",
                            id = 1,
                            mobile = "1111111111"
                        ),
                    ),
                    UserItem(
                        user = User(
                            email = "user2@email",
                            username = "Other 2",
                            id = 2,
                            mobile = "2222222222"
                        )
                    ),
                    UserItem(
                        user = User(
                            email = "user3@email",
                            username = "Other 3",
                            id = 3, mobile = "3333333333"
                        )
                    )
                )
                chatAdapter.update(friends)
            }

            else -> {}
        }
    }

    private fun setupChatList() {
        chatAdapter = UsersAdapter(
            items = emptyList(),
            imageLoader = imageLoader,
            onUserItemClick = {},
        )
        binding.usersRecyclerView.adapter = chatAdapter
        binding.usersRecyclerView.layoutManager = LinearLayoutManager(requireContext())
    }

    override fun onDestroyView() {
        super.onDestroyView()
        binding.usersRecyclerView.adapter = null
        _binding = null
    }
}