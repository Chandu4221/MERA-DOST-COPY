package com.meradost.viewModels.comment

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.meradost.data.remote.dto.createComment.request.CreateCommentReqDto
import com.meradost.data.remote.dto.getComments.response.CommentItemResDto
import com.meradost.data.remote.utils.NetworkResponse
import com.meradost.data.repositories.user.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CommentsViewModel @Inject constructor(
    private val userRepository: UserRepository
) : ViewModel() {

    // ========== GET COMMENTS BY POST ID ==========
    private val _getCommentsByPostIdResults =
        MutableLiveData<NetworkResponse<List<CommentItemResDto>, String>>()
    val getCommentsByPostIdResults: LiveData<NetworkResponse<List<CommentItemResDto>, String>>
        get() = _getCommentsByPostIdResults

    fun getCommentsByPostId(postId: String) {
        viewModelScope.launch(Dispatchers.IO) {
            userRepository.getCommentsByPostId(postId).collect {
                when (it) {
                    is NetworkResponse.Error -> {
                        _getCommentsByPostIdResults.postValue(it)
                    }

                    is NetworkResponse.Loading -> {
                        _getCommentsByPostIdResults.postValue(it)
                    }

                    is NetworkResponse.Success -> {
                        _getCommentsByPostIdResults.postValue(it)
                    }

                    is NetworkResponse.Reset -> {
                        _getCommentsByPostIdResults.postValue(it)
                    }

                    else -> {}
                }
            }
        }
    }

    fun resetCommentsByPostId() {
        _getCommentsByPostIdResults.postValue(NetworkResponse.Reset())
    }

    // ========== CREATE COMMENTS ==========
    private val _createCommentResult = MutableLiveData<NetworkResponse<CommentItemResDto, String>>()
    val createCommentResult: LiveData<NetworkResponse<CommentItemResDto, String>> get() = _createCommentResult
    fun createComment(commentReqDto: CreateCommentReqDto) {
        viewModelScope.launch(Dispatchers.IO) {
            userRepository.createComment(commentReqDto).collect {
                when (it) {
                    is NetworkResponse.Error -> {
                        _createCommentResult.postValue(it)
                    }

                    is NetworkResponse.Loading -> {
                        _createCommentResult.postValue(it)
                    }

                    is NetworkResponse.Success -> {
                        _createCommentResult.postValue(it)
                    }

                    is NetworkResponse.Reset -> {
                        _createCommentResult.postValue(it)
                    }

                    else -> {}
                }
            }
        }
    }

    fun resetCreateComment() {
        _createCommentResult.postValue(NetworkResponse.Reset())
    }
}