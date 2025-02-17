package com.meradost.viewModels.userProfile

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.meradost.data.remote.dto.getReels.response.ReelItemResDto
import com.meradost.data.remote.dto.getUserDetails.GetUserDetailsResDto
import com.meradost.data.remote.utils.NetworkResponse
import com.meradost.data.repositories.user.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class UserProfileViewModel @Inject constructor(
    private val userRepository: UserRepository
) : ViewModel() {
    // TAG
    private val TAG = this::class.java.simpleName

    // ========== GET REELS BY USER ==========
    private val _getReelsByUserResults =
        MutableLiveData<NetworkResponse<List<ReelItemResDto>, String>>()
    val getReelsByUserResults: LiveData<NetworkResponse<List<ReelItemResDto>, String>> get() = _getReelsByUserResults
    fun getReelsByUser(userId: Int, reelOwnerId: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            userRepository.getReelsByUser(userId = userId, reelOwnerId = reelOwnerId).collect {
                when (it) {
                    is NetworkResponse.Error -> {
                        _getReelsByUserResults.postValue(it)
                    }

                    is NetworkResponse.Loading -> {
                        _getReelsByUserResults.postValue(it)
                    }

                    is NetworkResponse.Success -> {
                        _getReelsByUserResults.postValue(it)
                    }

                    is NetworkResponse.Reset -> {
                        _getReelsByUserResults.postValue(it)
                    }

                    else -> {}
                }
            }
        }
    }

    fun resetReelsByUser() {
        _getReelsByUserResults.postValue(NetworkResponse.Reset())
    }

    // ========== USER DETAILS ==========
    private val _userDetailsResult =
        MutableLiveData<NetworkResponse<GetUserDetailsResDto, String>>()
    val userDetailsResult: LiveData<NetworkResponse<GetUserDetailsResDto, String>> get() = _userDetailsResult
    fun userDetails(username: String) {
        viewModelScope.launch(Dispatchers.IO) {
            userRepository.userDetails(username).collect {
                Log.d(TAG, "$it")
                when (it) {
                    is NetworkResponse.Loading -> {
                        _userDetailsResult.postValue(it)
                    }

                    is NetworkResponse.Success -> {
                        _userDetailsResult.postValue(it)
                    }

                    is NetworkResponse.Error -> {
                        _userDetailsResult.postValue(it)
                    }

                    is NetworkResponse.Reset -> {
                        _userDetailsResult.postValue(it)
                    }

                    else -> {}
                }
            }
        }
    }

    fun resetUserDetails() {
        _userDetailsResult.postValue(NetworkResponse.Reset())
    }

    // ========== FOLLOW ==========
    private val _followResult = MutableLiveData<NetworkResponse<String, String>>()
    val followResult: LiveData<NetworkResponse<String, String>> get() = _followResult
    fun follow(followUserId: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            userRepository.follow(followUserId).collect {
                when (it) {
                    is NetworkResponse.Loading -> {
                        _followResult.postValue(it)
                    }

                    is NetworkResponse.Success -> {
                        _followResult.postValue(it)
                    }

                    is NetworkResponse.Error -> {
                        _followResult.postValue(it)
                    }

                    is NetworkResponse.Reset -> {
                        _followResult.postValue(it)
                    }

                    else -> {}
                }
            }
        }
    }

    // ========== UNFOLLOW ==========
    private val _unfollowResult = MutableLiveData<NetworkResponse<String, String>>()
    val unfollowResult: LiveData<NetworkResponse<String, String>> get() = _unfollowResult
    fun unfollow(followUserId: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            userRepository.unfollow(followUserId).collect {
                when (it) {
                    is NetworkResponse.Loading -> {
                        _unfollowResult.postValue(it)
                    }

                    is NetworkResponse.Success -> {
                        _unfollowResult.postValue(it)
                    }

                    is NetworkResponse.Error -> {
                        _unfollowResult.postValue(it)
                    }

                    is NetworkResponse.Reset -> {
                        _unfollowResult.postValue(it)
                    }
                }
            }
        }
    }


}