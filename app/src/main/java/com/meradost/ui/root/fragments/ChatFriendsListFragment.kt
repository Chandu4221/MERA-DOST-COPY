package com.meradost.ui.root.fragments

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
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
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.gson.Gson
import com.meradost.config.AppConstants
import com.meradost.data.remote.utils.NetworkResponse
import com.meradost.databinding.FragmentChatFriendsListBinding
import com.meradost.libs.dataStore.DataStoreManager
import com.meradost.libs.imageLoader.ImageLoader
import com.meradost.libs.loadingScreen.LoadingScreenManager
import com.meradost.ui.root.adapters.syncContactsAdapter.SyncContactsAdapter
import com.meradost.ui.root.navArgs.ChatMessagesNavArgs
import com.meradost.ui.utils.isWhatsAppNumber
import com.meradost.viewModels.chatFriendsList.ChatFriendsListViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

@AndroidEntryPoint
class ChatFriendsListFragment : Fragment() {

    // TAG
    private val TAG = this::class.java.simpleName

    // VIEW MODEL
    private val chatFriendsListViewModel: ChatFriendsListViewModel by viewModels()

    // VIEW BINDING
    private var _binding: FragmentChatFriendsListBinding? = null
    private val binding get() = _binding!!

    private lateinit var syncContactsAdapter: SyncContactsAdapter

    @Inject
    lateinit var imageLoader: ImageLoader

    @Inject
    lateinit var gson: Gson

    @Inject
    lateinit var dataStoreManager: DataStoreManager

    private lateinit var loadingScreenManager: LoadingScreenManager

    private var loggedInUserId: String? = null
    private var loggedInUserName: String? = null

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
        loadingScreenManager = LoadingScreenManager(parentFragmentManager)

        // SETUP SYNC CONTACTS ADAPTER
        setupSyncContactsAdapter()

        // CURRENT LOGGED IN USER ID
        loggedInUserId = dataStoreManager.getStringPreferenceKey(AppConstants.USER_ID_KEY)
        loggedInUserName = dataStoreManager.getStringPreferenceKey(AppConstants.USERNAME_KEY)

        // VIEW MODEL OBSERVERS
        chatFriendsListViewModel.readAllContactsAsFlowResult.observe(viewLifecycleOwner) {
            syncContactsAdapter.update(it)
            // IF CONTACTS PRESENT SHOW BUTTON TEXT AS RE SYNC
            if (it.isNotEmpty()) {
                binding.syncContactsLayout.syncContactsBtn.text = "ReSync"
            }
        }

        // SYNC CONTACTS RESULTS
        chatFriendsListViewModel.syncContactsResult.observe(viewLifecycleOwner) {
            when (it) {
                is NetworkResponse.Loading -> {
                    loadingScreenManager.showLoadingScreen()
                }

                is NetworkResponse.Success -> {
                    loadingScreenManager.hideLoadingScreen()
                    Log.d(TAG, "${it.data}")
                }

                is NetworkResponse.Error -> {
                    loadingScreenManager.hideLoadingScreen()
                    Toast.makeText(requireContext(), "Could not sync contacts", Toast.LENGTH_SHORT)
                        .show()
                }

                else -> {}
            }
        }

        // CLICK LISTENERS
        binding.syncContactsLayout.syncContactsBtn.setOnClickListener {
            requestContactsPermission()
        }

        // READ ALL SYNC CONTACTS FROM LOCAL DATABASE
        chatFriendsListViewModel.readAllContactsAsFlow()
    }

    private fun setupSyncContactsAdapter() {
        syncContactsAdapter = SyncContactsAdapter(
            items = emptyList(),
            imageLoader = imageLoader,
            onInviteClick = { syncContactItem ->
                // Get the package name programmatically
                val packageName = requireContext().packageName
                /*
                * I’m [UserName], here for more images and videos. It’s the best app to stay connected with friends and meet new people!
                * */
                val message =
                    "I’m ${loggedInUserName}, here for more images and videos. It’s the best app to stay connected with friends and meet new people!: https://play.google.com/store/apps/details?id=$packageName"
                val pm: PackageManager = requireContext().packageManager
                // CHECK IF NUMBER HAVE WHATSAPP
                val isWhatsAppNumber =
                    isWhatsAppNumber(requireContext(), syncContactItem.phoneNumber)

                if (isWhatsAppNumber) {
                    val whatsappIntent = Intent(Intent.ACTION_VIEW).apply {
                        data = Uri.parse(
                            "https://api.whatsapp.com/send?phone=${syncContactItem.phoneNumber}&text=${
                                Uri.encode(message)
                            }"
                        )
                        setPackage("com.whatsapp")
                    }
                    startActivity(whatsappIntent)
                } else {
                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_SUBJECT, "Invite to My App")
                        putExtra(Intent.EXTRA_TEXT, message)
                    }
                    startActivity(Intent.createChooser(shareIntent, "Share link using"))
                }
            },
            onMsgClick = { syncContactItem ->
                syncContactItem.userId?.let {
                    findNavController().navigate(
                        ChatFragmentDirections.actionNavigationChatToChatMessagesFragment(
                            chatMsgNavArg = ChatMessagesNavArgs(
                                userId = syncContactItem.userId,
                                username = syncContactItem.name,
                                photo = syncContactItem.contactUserImage
                            )
                        )
                    )
                }
            }
        )
        binding.usersRecyclerView.adapter = syncContactsAdapter
        binding.usersRecyclerView.layoutManager = LinearLayoutManager(requireContext())
    }

    // ========= CONTACTS PERMISSION =======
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
// ========= CONTACTS PERMISSION =======

    // ===== FETCHING CONTACTS FROM DEVICE ======
    private fun fetchContacts() {
        CoroutineScope(Dispatchers.IO).launch {
            val contacts = mutableListOf<Contact>()
            val projectionContacts = arrayOf(
                ContactsContract.Contacts._ID,
                ContactsContract.Contacts.DISPLAY_NAME_PRIMARY
            )
            val cursorContacts = requireContext().contentResolver.query(
                ContactsContract.Contacts.CONTENT_URI,
                projectionContacts,
                null,
                null,
                null
            )

            cursorContacts?.use {
                val idIndex = it.getColumnIndex(ContactsContract.Contacts._ID)
                val nameIndex =
                    it.getColumnIndex(ContactsContract.Contacts.DISPLAY_NAME_PRIMARY)
                val deferredContacts = mutableListOf<Deferred<Contact>>()

                while (it.moveToNext()) {
                    val contactId = it.getString(idIndex)
                    val displayName = it.getString(nameIndex)
                    val deferredContact = async {
                        val phoneNumbers = getContactPhoneNumbers(contactId)
                        Contact(
                            id = contactId,
                            name = displayName,
                            phoneNumbers = phoneNumbers
                        )
                    }
                    deferredContacts.add(deferredContact)
                }
                contacts.addAll(deferredContacts.awaitAll())
            }

            withContext(Dispatchers.Main) {
                Log.d(TAG, "fetchContacts: $contacts")
                syncContactsVerify(contacts)
            }
        }
    }

    private fun getContactPhoneNumbers(contactId: String): List<String> {
        val phoneNumbers = mutableListOf<String>()
        CoroutineScope(Dispatchers.IO).launch {
            val projectionPhones = arrayOf(
                ContactsContract.CommonDataKinds.Phone.NUMBER
            )
            val selection = "${ContactsContract.CommonDataKinds.Phone.CONTACT_ID} = ?"
            val selectionArgs = arrayOf(contactId)
            val cursorPhones = requireContext().contentResolver.query(
                ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
                projectionPhones,
                selection,
                selectionArgs,
                null
            )
            cursorPhones?.use {
                val numberIndex =
                    it.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER)
                while (it.moveToNext()) {
                    val phoneNumber = it.getString(numberIndex)
                    phoneNumbers.add(phoneNumber)
                }
            }
        }
        return phoneNumbers
    }
// ===== FETCHING CONTACTS FROM DEVICE ======

    private fun syncContactsVerify(contacts: MutableList<Contact>) {
        val phoneNumbers = contacts.flatMap { c ->
            c.phoneNumbers.map { ph ->
                "${c.name}:$ph"
            }
        }.distinct()
        // VERIFY SYNC CONTACTS API CALL
        chatFriendsListViewModel.syncContacts(phoneNumbers = phoneNumbers)
    }

    // POJO CLASS FOR CONTACT
    data class Contact(
        val id: String,
        val name: String,
        val phoneNumbers: List<String>
    )
}