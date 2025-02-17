package com.meradost.viewModels.home

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.meradost.data.remote.dto.getReels.response.ReelItemResDto
import com.meradost.data.remote.dto.postLike.response.PostLikeResDto
import com.meradost.data.remote.utils.NetworkResponse
import com.meradost.data.repositories.user.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val userRepository: UserRepository
) : ViewModel() {
    // TAG
    private val TAG = this::class.java.simpleName

    // ========== GET REELS ==========
    private val _getReelsResults = MutableLiveData<NetworkResponse<List<ReelItemResDto>, String>>()
    val getReelsResults get():LiveData<NetworkResponse<List<ReelItemResDto>, String>> = _getReelsResults
    fun getReels() {
        Log.d(TAG, "getReels:")
        viewModelScope.launch(Dispatchers.IO) {
            userRepository.getReels().collect {
                when (it) {
                    is NetworkResponse.Error -> {
                        _getReelsResults.postValue(it)
                        Log.d(TAG, "getReels: ${it.error}")
                    }

                    is NetworkResponse.Loading -> {
                        _getReelsResults.postValue(it)
                    }

                    is NetworkResponse.Success -> {
                        _getReelsResults.postValue(it)
                        Log.d(TAG, "getReels: ${it.data}")
                    }

                    is NetworkResponse.Reset -> {
                        _getReelsResults.postValue(it)
                    }

                    else -> {}
                }

            }
        }
    }

    fun resetReels() {
        _getReelsResults.postValue(NetworkResponse.Reset())
    }

    // ========== POST LIKE ==========
    private val _postLikeResult = MutableLiveData<NetworkResponse<PostLikeResDto, String>>()
    val postLikeResults: LiveData<NetworkResponse<PostLikeResDto, String>> get() = _postLikeResult
    fun postLike(reelId: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            userRepository.postLike(reelId = reelId).collect {
                when (it) {
                    is NetworkResponse.Error -> {
                        _postLikeResult.postValue(it)
                    }

                    is NetworkResponse.Loading -> {
                        _postLikeResult.postValue(it)
                    }

                    is NetworkResponse.Success -> {
                        _postLikeResult.postValue(it)
                    }

                    is NetworkResponse.Reset -> {
                        _postLikeResult.postValue(it)
                    }

                    else -> {}
                }
            }
        }
    }

    fun resetPostLike() {
        _postLikeResult.postValue(NetworkResponse.Reset())
    }

    // ======== POST UNLIKE ========
    private val _unlikePostResult = MutableLiveData<NetworkResponse<String, String>>()
    val unlikePostResult: LiveData<NetworkResponse<String, String>> get() = _unlikePostResult
    fun unlikePost(postId: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            userRepository.unlikePost(postId = postId).collect {
                when (it) {
                    is NetworkResponse.Error -> {
                        _unlikePostResult.postValue(it)
                    }

                    is NetworkResponse.Loading -> {
                        _unlikePostResult.postValue(it)
                    }

                    is NetworkResponse.Success -> {
                        _unlikePostResult.postValue(it)
                    }

                    is NetworkResponse.Reset -> {
                        _unlikePostResult.postValue(it)
                    }

                    else -> {}
                }
            }
        }
    }

    fun resetUnlikePost() {
        _unlikePostResult.postValue(NetworkResponse.Reset())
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