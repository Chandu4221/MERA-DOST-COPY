package com.meradost.viewModels.followers

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.meradost.data.remote.dto.followers.FollowersResDtoItem
import com.meradost.data.remote.utils.NetworkResponse
import com.meradost.data.repositories.user.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class FollowersViewModel @Inject constructor(
    private val userRepository: UserRepository
) : ViewModel() {

    private val TAG = this::class.java.simpleName

    private val _followersListResult =
        MutableLiveData<NetworkResponse<List<FollowersResDtoItem>, String>>()
    val followersListResult get() = _followersListResult

    fun getFollowersList(username: String) {
        viewModelScope.launch(Dispatchers.IO) {
            userRepository.followers(username = username).collect {
                when (it) {
                    is NetworkResponse.Success -> {
                        _followersListResult.postValue(it)
                    }

                    is NetworkResponse.Error -> {
                        _followersListResult.postValue(it)
                    }

                    is NetworkResponse.Loading -> {
                        _followersListResult.postValue(it)
                    }

                    else -> {}
                }
            }
        }
    }

}