package com.meradost.viewModels.user

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.meradost.data.models.searchUser.SearchUserReqDto
import com.meradost.data.models.searchUser.SearchUserResDto
import com.meradost.data.remote.utils.NetworkResponse
import com.meradost.data.repositories.user.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class UserViewModel @Inject constructor(
    private val userRepository: UserRepository
) : ViewModel() {

    private val _searchUserResults = MutableLiveData<NetworkResponse<SearchUserResDto, String>>()
    val searchUserResults: LiveData<NetworkResponse<SearchUserResDto, String>> get() = _searchUserResults

    // USER SEARCH
    fun searchUser(searchUserReqDto: SearchUserReqDto) {
        viewModelScope.launch(Dispatchers.IO) {
            userRepository.searchUser(searchUserReqDto).collect {
                when (it) {
                    is NetworkResponse.Loading -> {
                        _searchUserResults.postValue(it)
                    }

                    is NetworkResponse.Success -> {
                        _searchUserResults.postValue(it)
                    }

                    is NetworkResponse.Error -> {
                        _searchUserResults.postValue(it)
                    }
                }
            }
        }
    }

}