package com.meradost.viewModels.search

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.meradost.data.models.searchUser.SearchUserReqDto
import com.meradost.data.remote.dto.common.UserResDto
import com.meradost.data.remote.utils.NetworkResponse
import com.meradost.data.repositories.user.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SearchViewModel @Inject constructor(
    private val userRepository: UserRepository
) : ViewModel() {
    // TAG
    private val TAG = this::class.java.simpleName


    // ========== SEARCH USER ==========
    private val _searchUsersListResult =
        MutableLiveData<NetworkResponse<List<UserResDto>, String>>()
    val searchUserListResult: LiveData<NetworkResponse<List<UserResDto>, String>> get() = _searchUsersListResult
    fun searchUser(searchUserReqDto: SearchUserReqDto) {
        viewModelScope.launch(Dispatchers.IO) {
            userRepository.searchUser(searchUserReqDto).collect {
                when (it) {
                    is NetworkResponse.Loading -> {
                        _searchUsersListResult.postValue(it)
                    }

                    is NetworkResponse.Success -> {
                        _searchUsersListResult.postValue(it)
                    }

                    is NetworkResponse.Error -> {
                        _searchUsersListResult.postValue(it)
                    }

                    is NetworkResponse.Reset -> {
                        _searchUsersListResult.postValue(it)
                    }

                    else -> {}
                }
            }
        }
    }

    fun resetSearchUser() {
        _searchUsersListResult.postValue(NetworkResponse.Reset())
    }

    fun listUsersInitial() {
        viewModelScope.launch(Dispatchers.IO) {
            userRepository.listUsers().collect {
                when (it) {
                    is NetworkResponse.Loading -> {
                        _searchUsersListResult.postValue(it)
                    }

                    is NetworkResponse.Success -> {
                        _searchUsersListResult.postValue(it)
                    }

                    is NetworkResponse.Error -> {
                        _searchUsersListResult.postValue(it)
                    }

                    is NetworkResponse.Reset -> {
                        _searchUsersListResult.postValue(it)
                    }

                    else -> {}
                }
            }
        }
    }

}