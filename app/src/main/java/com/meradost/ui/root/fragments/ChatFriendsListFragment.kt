package com.meradost.ui.root.fragments

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.provider.ContactsContract
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.gson.Gson
import com.meradost.config.AppConstants
import com.meradost.data.remote.utils.NetworkResponse
import com.meradost.databinding.FragmentChatFriendsListBinding
import com.meradost.libs.dataStore.DataStoreManager
import com.meradost.libs.imageLoader.ImageLoader
import com.meradost.ui.root.adapters.syncContactsAdapter.SyncContactItem
import com.meradost.ui.root.adapters.syncContactsAdapter.SyncContactsAdapter
import com.meradost.viewModels.user.UserViewModel
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class ChatFriendsListFragment : Fragment() {

    // TAG
    private val TAG = this::class.java.simpleName

    // VIEW MODEL
    private val userViewModel: UserViewModel by viewModels()

    // VIEW BINDING
    private var _binding: FragmentChatFriendsListBinding? = null
    private val binding get() = _binding!!

    // private lateinit var usersAdapter: UsersAdapter
    private lateinit var syncContactsAdapter: SyncContactsAdapter

    @Inject
    lateinit var imageLoader: ImageLoader

    @Inject
    lateinit var gson: Gson

    @Inject
    lateinit var dataStoreManager: DataStoreManager

    private var currentLoggedInUserId: String? = null

    private val contactsReqPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted) {
            // PERMISSION GRANTED, FETCH CONTACTS
            fetchContacts()
        } else {
            // PERMISSION DENIED, SHOW TOAST
            Toast.makeText(requireContext(), "Contacts permission denied", Toast.LENGTH_SHORT)
                .show()
        }
    }


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = FragmentChatFriendsListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onDestroyView() {
        super.onDestroyView()
        binding.usersRecyclerView.adapter = null
        _binding = null
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        // SETUP THE CHAT LIST ADAPTER
        // setupChatList()
        // SETUP SYNC CONTACTS ADAPTER
        setupSyncContactsAdapter()
        // CURRENT LOGGED IN USER ID
        currentLoggedInUserId = dataStoreManager.getStringPreferenceKey(AppConstants.USER_ID_KEY)
        // VIEW MODEL OBSERVERS
//        userViewModel.userListResult.observe(viewLifecycleOwner) {
//            when (it) {
//                is NetworkResponse.Loading -> {}
//                is NetworkResponse.Success -> {
//                    it.data?.let { usersListRes ->
//
//                        if (currentLoggedInUserId == null) {
//                            return@observe
//                        }
//                        // UPDATE THE USERS ADAPTER
//                        usersAdapter.update(usersListRes.filter { user ->
//                            // FILTER CURRENT LOGGED IN USER FROM OTHER USERS
//                            user.id != currentLoggedInUserId!!.toInt()
//                        }.map { UserItem.from(it) })
//                    }
//                }
//
//                is NetworkResponse.Error -> {
//                    Toast.makeText(requireContext(), "Could not load users", Toast.LENGTH_SHORT)
//                        .show()
//                }
//
//                else -> {}
//            }
//        }
        // SYNC CONTACTS RESULTS
        userViewModel.syncContactsResult.observe(viewLifecycleOwner) {
            when (it) {
                is NetworkResponse.Loading -> {}
                is NetworkResponse.Success -> {
                    Log.d(TAG, "${it.data}")
                    // CONVERT TO THE POJO
                    it.data?.let { mapData ->
                        val contactsList = mapData.map { SyncContactItem(it.key, it.value) }
                        Log.d(TAG, "CONTACTS_LIST $contactsList")
                        // UPDATE THE SYNC CONTACTS ADAPTER
                        syncContactsAdapter.update(contactsList)
                    }
                }

                is NetworkResponse.Error -> {
                    Toast.makeText(requireContext(), "Could not sync contacts", Toast.LENGTH_SHORT)
                        .show()
                }

                else -> {}
            }
        }
        // GET THE USERS LIST FROM API
        userViewModel.listUser()

        // CLICK LISTENERS
        binding.syncContactsLayout.syncContactsBtn.setOnClickListener {
            requestContactsPermission()
        }

    }

    private fun setupSyncContactsAdapter() {
        syncContactsAdapter = SyncContactsAdapter(
            items = emptyList()
        )
        binding.usersRecyclerView.adapter = syncContactsAdapter
        binding.usersRecyclerView.layoutManager = LinearLayoutManager(requireContext())
    }

//    private fun setupChatList() {
//        usersAdapter = UsersAdapter(
//            items = emptyList(),
//            imageLoader = imageLoader,
//            onUserItemClick = {
//                // NAVIGATE TO CHAT MESSAGES FRAGMENT
//                findNavController().navigate(
//                    ChatFragmentDirections.actionNavigationChatToChatMessagesFragment(
//                        it
//                    )
//                )
//            },
//        )
//        binding.usersRecyclerView.adapter = usersAdapter
//        binding.usersRecyclerView.layoutManager = LinearLayoutManager(requireContext())
//    }


    private fun requestContactsPermission() {
        when {
            ContextCompat.checkSelfPermission(
                requireContext(), Manifest.permission.READ_CONTACTS
            ) == PackageManager.PERMISSION_GRANTED -> {
                // PERMISSION ALREADY GRANTED, FETCH CONTACTS
                fetchContacts()
            }

            shouldShowRequestPermissionRationale(Manifest.permission.READ_CONTACTS) -> {
                // SHOW RATIONALE AND REQUEST PERMISSION
                showContactsPermissionRationale()
                contactsReqPermissionLauncher.launch(Manifest.permission.READ_CONTACTS)
            }

            else -> {
                // DIRECTLY REQUEST PERMISSION
                contactsReqPermissionLauncher.launch(Manifest.permission.READ_CONTACTS)
            }
        }
    }

    private fun showContactsPermissionRationale() {
        // ALERT DIALOG TO SHOW RATIONALE
        AlertDialog.Builder(requireContext())
            .setTitle("Contacts Permission Required")
            .setMessage("This app needs access to your contacts to help you find and connect with your friends.")
            .setPositiveButton("OK") { _, _ ->
                // REQUEST PERMISSION
                contactsReqPermissionLauncher.launch(Manifest.permission.READ_CONTACTS)
            }
            .setNegativeButton("Cancel") { dialog, _ -> }
            .show()
    }

    private fun fetchContacts() {
        val contacts = mutableListOf<Contact>()
        val projection = arrayOf(
            ContactsContract.Contacts._ID,
            ContactsContract.Contacts.DISPLAY_NAME_PRIMARY
        )
        val cursor = requireContext().contentResolver.query(
            ContactsContract.Contacts.CONTENT_URI,
            projection,
            null,
            null,
            null
        )

        cursor?.use {
            val idIndex = it.getColumnIndex(ContactsContract.Contacts._ID)
            val nameIndex = it.getColumnIndex(ContactsContract.Contacts.DISPLAY_NAME_PRIMARY)

            while (it.moveToNext()) {
                val contactId = it.getString(idIndex)
                val displayName = it.getString(nameIndex)
                val phoneNumbers = getContactPhoneNumbers(contactId)
                contacts.add(Contact(displayName, phoneNumbers))
            }
        }
        // UPLOAD CONTACTS TO SERVER
        Log.d(TAG, "CONTACTS $contacts")
        syncContactsVerify(contacts)
    }

    private fun syncContactsVerify(contacts: MutableList<Contact>) {
        val phoneNumbers = contacts.flatMap { it.phoneNumbers }.distinct()
        // VERIFY SYNC CONTACTS API CALL
        userViewModel.syncContacts(phoneNumbers = phoneNumbers)
    }

    private fun getContactPhoneNumbers(contactId: String): List<String> {
        val phoneNumbers = mutableListOf<String>()
        val projection = arrayOf(ContactsContract.CommonDataKinds.Phone.NUMBER)
        val selection = "${ContactsContract.CommonDataKinds.Phone.CONTACT_ID} = ?"
        val selectionArgs = arrayOf(contactId)
        val cursor = requireContext().contentResolver.query(
            ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
            projection,
            selection,
            selectionArgs,
            null
        )

        cursor?.use {
            val numberIndex = it.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER)
            while (it.moveToNext()) {
                val phoneNumber = it.getString(numberIndex)
                phoneNumbers.add(phoneNumber)
            }
        }
        return phoneNumbers
    }

    // POJO CLASS FOR CONTACT
    data class Contact(val name: String, val phoneNumbers: List<String>)


}