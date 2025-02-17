package com.meradost.viewModels.postDetails

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.meradost.data.remote.dto.postLike.response.PostLikeResDto
import com.meradost.data.remote.utils.NetworkResponse
import com.meradost.data.repositories.user.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PostDetailsViewModel @Inject constructor(
    private val userRepository: UserRepository
) : ViewModel() {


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
}