package com.meradost.ui.root.fragments

import android.graphics.Rect
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.ViewTreeObserver
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import androidx.navigation.ui.AppBarConfiguration
import androidx.navigation.ui.setupWithNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import com.meradost.BuildConfig
import com.meradost.config.AppConstants
import com.meradost.data.firebaseModels.ChatFB
import com.meradost.databinding.FragmentChatMessagesBinding
import com.meradost.libs.dataStore.DataStoreManager
import com.meradost.libs.imageLoader.ImageLoader
import com.meradost.ui.root.adapters.chatMessageAdapter.ChatMessageAdapter
import com.meradost.ui.utils.createInitialsDrawable
import com.meradost.ui.utils.scrollToBottomWithOffset
import com.meradost.utils.SoftInputUtils
import com.meradost.utils.generateUniqueChatId
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

@AndroidEntryPoint
class ChatMessagesFragment : Fragment() {
    // TAG
    private val TAG = this::class.java.simpleName

    // VIEW BINDING
    private var _binding: FragmentChatMessagesBinding? = null
    private val binding get() = _binding!!

    // NAV ARGS
    private val navArgs: ChatMessagesFragmentArgs by navArgs()

    // USER ITEM FROM NAV ARGS
    private val chatMsgNavArg by lazy { navArgs.chatMsgNavArg }

    // CHAT MESSAGES ADAPTER
    private lateinit var chatMsgsAdapter: ChatMessageAdapter

    // DATA STORE MANAGER
    @Inject
    lateinit var dataStoreManager: DataStoreManager

    @Inject
    lateinit var imageLoader: ImageLoader


    // FIREBASE DATABASE
    @Inject
    lateinit var firebaseDatabase: FirebaseDatabase

    private lateinit var chatsDBRef: DatabaseReference
    private lateinit var newChatRef: DatabaseReference
    private lateinit var chatListener: ValueEventListener

    private var loggedInUserId: String? = null

    private var rootView: View? = null // Store the root view
    private var keyboardVisibilityListener: ViewTreeObserver.OnGlobalLayoutListener? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        _binding = FragmentChatMessagesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onResume() {
        super.onResume()
        SoftInputUtils.setAdjustResize(requireActivity())
    }

    override fun onPause() {
        super.onPause()
        SoftInputUtils.setAdjustPan(requireActivity())
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        // SETUP THE APP BAR
        setupAppBar()

        // SETUP THE CHAT MESSAGES ADAPTER
        setupChatMessagesAdapter()

        // SETUP THE CHAT MESSAGES LISTENER
        setupChatMessagesValueListener()

        // SETUP KEYBOARD VISIBILITY LISTENER
//        rootView = requireActivity().window.decorView.findViewById<View>(android.R.id.content)
//        setupKeyboardVisibilityListener(rootView!!, binding.chatMsgsRecyclerView)

        // SETUP LOGGED IN USER ID FROM DATASTORE MANAGER
        loggedInUserId = dataStoreManager.getStringPreferenceKey(AppConstants.USER_ID_KEY)

        // GENERATE RANDOM UNIQUE ID FOR EACH CHAT USING THE `generateUniqueChatId` FUNCTION
        // NEW CHATS ARE APPENDED TO THIS UNIQUE ID
        val uniqueChatId = generateUniqueChatId(
            loggedInUserId.toString(),
            chatMsgNavArg.userId
        )

        // INITIALIZE THE FIREBASE DATABASE
        chatsDBRef = firebaseDatabase.getReference("Chats").child(uniqueChatId)

        // ATTACH CHAT MESSAGES LISTENER
        chatsDBRef.addValueEventListener(chatListener)

        // ON SEND CLICK LISTENER
        binding.msgSendBtn.setOnClickListener {
            // GET THE MESSAGE FROM THE INPUT
            val message = binding.msgInput.text.trim().toString()
            // SEND THE MESSAGE TO THE DATABASE
            if (message.isNotEmpty() && message.isNotBlank()) {
                viewLifecycleOwner.lifecycleScope.launch(Dispatchers.IO) {
                    // GENERATE A NEW MESSAGE REFERENCE FOR EACH MESSAGE
                    newChatRef = chatsDBRef.push()
                    newChatRef.setValue(
                        ChatFB(
                            isseen = false,
                            message = message,
                            sender = loggedInUserId.toString(),
                            receiver = chatMsgNavArg.userId
                        )
                    ).addOnSuccessListener {
                        // CLEAR THE FIELD INPUT
                        viewLifecycleOwner.lifecycleScope.launch(Dispatchers.Main) {
                            binding.msgInput.text.clear()
                        }
                    }.addOnFailureListener {
                        Toast.makeText(
                            requireContext(),
                            "Cannot send message at the moment",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            }
            // SCROLL CHAT MESSAGE TO BOTTOM
        }

    }


    override fun onDestroyView() {
//        if (rootView != null) { // Check if rootView is not null before removing listener
//            removeKeyboardVisibilityListener(rootView!!)
//            rootView = null // Important: Clear the reference to avoid memory leaks
//        }
        super.onDestroyView()
        binding.chatMsgsRecyclerView.adapter = null
        chatsDBRef.removeEventListener(chatListener)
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
        // SET THE RECEIVER PROFILE IMAGE IN THE TOOLBAR
        // TODO: SET THE PROFILE IMAGE OF THE RECEIVER LATER
        // SET THE RECEIVER NAME IN THE TOOLBAR
        binding.receiverFullName.text = chatMsgNavArg.username
        // SET USER IMAGE
        val imageUrl = "${BuildConfig.IMAGE_BASE_URL}images/${chatMsgNavArg.photo}"

        // SET USER IMAGE IN THE APP BAR
        if (chatMsgNavArg.photo.isNullOrEmpty()) {
            val initials = chatMsgNavArg.username.first().uppercaseChar().toString()
            val initialsDrawable =
                createInitialsDrawable(binding.receiverProfileImage.context, initials)
            binding.receiverProfileImage.setImageDrawable(initialsDrawable)
        } else {
            imageLoader.loadImage(imageUrl, binding.receiverProfileImage)
        }

    }

    // SETUP CHAT MESSAGES ADAPTER
    private fun setupChatMessagesAdapter() {
        viewLifecycleOwner.lifecycleScope.launch {
            // GET USER ID FROM DATA STORE MANAGER
            val userId = dataStoreManager.getStringPreferenceKey(AppConstants.USER_ID_KEY)
            if (userId.isNullOrEmpty()) return@launch
            // INITIALIZE THE ADAPTER
            chatMsgsAdapter = ChatMessageAdapter(emptyList(), userId)
            // SETUP THE LAYOUT MANAGER
            binding.chatMsgsRecyclerView.layoutManager =
                LinearLayoutManager(requireContext())
            // SET THE ADAPTER
            binding.chatMsgsRecyclerView.adapter = chatMsgsAdapter
        }
    }

    // SETUP CHAT MESSAGES VALUE LISTENER
    private fun setupChatMessagesValueListener() {
        chatListener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                viewLifecycleOwner.lifecycleScope.launch(Dispatchers.IO) {
                    // WHEN VALUE CHANGED
                    if (snapshot.exists()) {
                        val chatMessages = mutableListOf<ChatFB>()
                        // LOOP AND APPEND TO THE LIST
                        for (data in snapshot.children) {
                            val chat = data.getValue(ChatFB::class.java)
                            if (chat != null) {
                                chatMessages.add(chat)
                            }
                        }
                        withContext(Dispatchers.Main) {
                            if (_binding != null) {
                                // UPDATE THE ADAPTER
                                chatMsgsAdapter.update(chatMessages)
                                // SCROLL CHAT MESSAGE TO BOTTOM
                                scrollToBottomWithOffset(
                                    binding.chatMsgsRecyclerView,
                                    chatMsgsAdapter,
                                    100
                                )
                            }
                        }
                    }
                }
            }

            override fun onCancelled(error: DatabaseError) {
                if (_binding != null) {
                    Toast.makeText(requireContext(), "Failed to get chats", Toast.LENGTH_SHORT)
                        .show()
                }
            }
        }
    }

    private fun setupKeyboardVisibilityListener(
        rootView: View,
        recyclerView: androidx.recyclerview.widget.RecyclerView
    ) {
        if (keyboardVisibilityListener != null) {
            // Listener already attached, avoid duplicates
            return
        }

        keyboardVisibilityListener = ViewTreeObserver.OnGlobalLayoutListener {
            val rect = Rect()
            rootView.getWindowVisibleDisplayFrame(rect)
            val screenHeight = rootView.height
            val keypadHeight = screenHeight - rect.bottom

            val isKeyboardVisible = keypadHeight > screenHeight * 0.15 // Adjust threshold as needed

            if (isKeyboardVisible) {
                recyclerView.post { // Use post to ensure layout is complete
                    if ((recyclerView.adapter?.itemCount ?: 0) > 0) {
                        recyclerView.scrollToPosition(recyclerView.adapter!!.itemCount - 1)
                    }
                }
            }
        }

        rootView.viewTreeObserver.addOnGlobalLayoutListener(keyboardVisibilityListener)
    }

    private fun removeKeyboardVisibilityListener(rootView: View) {
        if (keyboardVisibilityListener != null && rootView.viewTreeObserver.isAlive) {
            rootView.viewTreeObserver.removeOnGlobalLayoutListener(keyboardVisibilityListener)
            keyboardVisibilityListener = null
        }
    }

}