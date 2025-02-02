package com.meradost.viewModels.following

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.meradost.data.remote.dto.following.FollowingResDtoItem
import com.meradost.data.remote.utils.NetworkResponse
import com.meradost.data.repositories.user.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class FollowingViewModel @Inject constructor(
    private val userRepository: UserRepository
) : ViewModel() {
    // TAG
    private val TAG = this::class.java.simpleName

    private val _followingListResult =
        MutableLiveData<NetworkResponse<List<FollowingResDtoItem>, String>>()
    val followingListResult get() = _followingListResult

    fun getFollowingList(username: String) {
        viewModelScope.launch(Dispatchers.IO) {
            userRepository.following(username = username).collect {
                when (it) {
                    is NetworkResponse.Success -> {
                        _followingListResult.postValue(it)
                    }

                    is NetworkResponse.Error -> {
                        _followingListResult.postValue(it)
                    }

                    is NetworkResponse.Loading -> {
                        _followingListResult.postValue(it)
                    }

                    else -> {}
                }

            }
        }
    }
}