package com.meradost.viewModels.chatFriendsList

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.meradost.data.remote.utils.NetworkResponse
import com.meradost.data.repositories.user.UserRepository
import com.meradost.ui.root.adapters.syncContactsAdapter.SyncContactItem
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ChatFriendsListViewModel @Inject constructor(
    private val userRepository: UserRepository
) : ViewModel() {
    // TAG
    private val TAG = this::class.java.simpleName


    // ===== SYNC CONTACTS VERIFY =====
    private val _syncContactsResult =
        MutableLiveData<NetworkResponse<Map<String, String>, String>>()
    val syncContactsResult: LiveData<NetworkResponse<Map<String, String>, String>> get() = _syncContactsResult
    fun syncContacts(phoneNumbers: List<String>) {
        viewModelScope.launch(Dispatchers.IO) {
            userRepository.syncContacts(phoneNumbers = phoneNumbers).collect {
                when (it) {
                    is NetworkResponse.Error -> {
                        _syncContactsResult.postValue(it)
                    }

                    is NetworkResponse.Loading -> {
                        _syncContactsResult.postValue(it)
                    }

                    is NetworkResponse.Reset -> {
                        _syncContactsResult.postValue(it)
                    }

                    is NetworkResponse.Success -> {
                        _syncContactsResult.postValue(it)
                    }

                    else -> {}
                }
            }
        }
    }

    // ==== READ ALL SYNC CONTACTS FROM LOCAL DATABASE AS FLOW ====
    private val _readAllContactsAsFlowResult =
        MutableLiveData<List<SyncContactItem>>()
    val readAllContactsAsFlowResult: LiveData<List<SyncContactItem>> get() = _readAllContactsAsFlowResult
    fun readAllContactsAsFlow() {
        viewModelScope.launch(Dispatchers.IO) {
            userRepository.readAllContactsAsFlow().collect {
                _readAllContactsAsFlowResult.postValue(it)
            }
        }
    }

}