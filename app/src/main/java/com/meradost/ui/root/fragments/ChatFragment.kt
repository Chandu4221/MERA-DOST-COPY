package com.meradost.ui.root.fragments

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.navigation.ui.AppBarConfiguration
import androidx.navigation.ui.setupWithNavController
import com.google.android.material.tabs.TabLayoutMediator
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import com.meradost.config.AppConstants
import com.meradost.data.firebaseModels.UserFB
import com.meradost.databinding.FragmentChatBinding
import com.meradost.libs.dataStore.DataStoreManager
import com.meradost.ui.root.adapters.chatAdapter.ChatPageAdapter
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class ChatFragment : Fragment() {
    // TAG
    private val TAG = this::class.java.simpleName

    // VIEW BINDING
    private var _binding: FragmentChatBinding? = null
    private val binding get() = _binding!!

    @Inject
    lateinit var firebaseDatabase: FirebaseDatabase

    @Inject
    lateinit var dataStoreManager: DataStoreManager

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = FragmentChatBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        // APPBAR
        setupAppBar()
        // SETUP VIEW PAGER TO DISPLAY FRIENDS AND OTHER CHAT FRAGMENTS
        binding.chatsViewPager.adapter = ChatPageAdapter(this)
        // SETUP TABS
        TabLayoutMediator(binding.tabLayout, binding.chatsViewPager) { tab, position ->
            when (position) {
                0 -> tab.text = "Friends"
                1 -> tab.text = "Others"
            }
        }.attach()
        // TODO: MOVE THIS FROM HERE
        // GET THE CURRENT LOGGED IN USER ID FROM THE DATA STORE
        val userId = dataStoreManager.getStringPreferenceKey(AppConstants.USER_ID_KEY)
        // FIREBASE DATABASE
        val usersDataFB = firebaseDatabase.getReference("Users").child(userId.toString())
        // LISTEN TO THE USER DATA CHANGES
        usersDataFB.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                for (ds in snapshot.children) {
                    // MAP TO USER FIREBASE MODEL
                    val user:UserFB? = ds.getValue(UserFB::class.java)
                    user?.let {
                        Log.d(TAG, "${user}")
                    }
                }
            }

            override fun onCancelled(error: DatabaseError) {}
        })

    }

    override fun onDestroyView() {
        super.onDestroyView()
        // CLEAR THE ADAPTER
        binding.chatsViewPager.adapter = null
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


}