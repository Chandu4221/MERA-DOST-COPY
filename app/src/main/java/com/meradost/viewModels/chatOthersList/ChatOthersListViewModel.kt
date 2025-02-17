package com.meradost.viewModels.chatOthersList

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.meradost.data.remote.dto.common.UserResDto
import com.meradost.data.remote.utils.NetworkResponse
import com.meradost.data.repositories.user.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ChatOthersListViewModel @Inject constructor(
    private val userRepository: UserRepository
) : ViewModel() {
    // TAG
    private val TAG = this::class.java.simpleName

    // ========== LIST USERS ==========
    private val _usersListResult = MutableLiveData<NetworkResponse<List<UserResDto>, String>>()
    val userListResult: LiveData<NetworkResponse<List<UserResDto>, String>> get() = _usersListResult
    fun listUser() {
        viewModelScope.launch(Dispatchers.IO) {
            userRepository.listUsers().collect {
                when (it) {
                    is NetworkResponse.Error -> {
                        _usersListResult.postValue(it)
                    }

                    is NetworkResponse.Loading -> {
                        _usersListResult.postValue(it)
                    }

                    is NetworkResponse.Success -> {
                        _usersListResult.postValue(it)
                    }

                    is NetworkResponse.Reset -> {
                        _usersListResult.postValue(it)
                    }

                    else -> {}
                }
            }
        }
    }

    fun resetUsersList() {
        _usersListResult.postValue(NetworkResponse.Reset())
    }


}