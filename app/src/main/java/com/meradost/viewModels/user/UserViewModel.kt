package com.meradost.viewModels.user

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.meradost.data.models.searchUser.SearchUserReqDto
import com.meradost.data.remote.dto.common.UserResDto
import com.meradost.data.remote.dto.createComment.request.CreateCommentReqDto
import com.meradost.data.remote.dto.getComments.response.CommentItemResDto
import com.meradost.data.remote.dto.getReels.response.ReelItemResDto
import com.meradost.data.remote.dto.postLike.response.PostLikeResDto
import com.meradost.data.remote.dto.reelLikes.response.ReelLikeItemResDto
import com.meradost.data.remote.utils.NetworkResponse
import com.meradost.data.repositories.user.UserRepository
import com.meradost.libs.dataStore.DataStoreManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.ResponseBody
import javax.inject.Inject

@HiltViewModel
class UserViewModel @Inject constructor(
    private val userRepository: UserRepository,
    private val dataStoreManager: DataStoreManager
) : ViewModel() {
    // TAG
    private val TAG = this::class.java.simpleName

    // TAG SUGGESTIONS
    private val _tagSuggestions = MutableLiveData<NetworkResponse<List<UserResDto>, String>>()
    val tagSuggestions: LiveData<NetworkResponse<List<UserResDto>, String>> get() = _tagSuggestions
    fun tagSuggestions() {
        viewModelScope.launch(Dispatchers.IO) {
            userRepository.listUsers().collect {
                when (it) {
                    is NetworkResponse.Loading -> {
                        _tagSuggestions.postValue(it)
                    }

                    is NetworkResponse.Success -> {
                        _tagSuggestions.postValue(it)
                    }

                    is NetworkResponse.Error -> {
                        _tagSuggestions.postValue(it)
                    }
                }
            }
        }
    }

    // PEOPLE TAG SELECTED USER IDS
    private val _peopleTagSelectedUserIds = MutableLiveData<MutableList<Int>>(mutableListOf())
    val peopleTagSelectedUserIds: LiveData<MutableList<Int>> get() = _peopleTagSelectedUserIds

    // ADD USER TO PEOPLE TAG SELECTED USER IDS
    fun addPeopleTagSelectedUserId(userId: Int) {
        _peopleTagSelectedUserIds.value?.let {
            it.add(userId)
            _peopleTagSelectedUserIds.value = it // Trigger LiveData observer }
        }
    }

    //  REMOVE USER FROM PEOPLE TAG SELECTED USER IDS
    fun removePeopleTagSelectedUserId(userId: Int) {
        _peopleTagSelectedUserIds.value?.let {
            it.remove(userId)
            _peopleTagSelectedUserIds.value = it // Trigger LiveData observer
        }
    }

    // GET REELS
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
                }

            }
        }
    }

    // GET COMMENTS BY POST ID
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
                }
            }
        }
    }

    // CREATE COMMENTS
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
                }
            }
        }
    }

    // GET REELS BY USER
    private val _getReelsByUserResults =
        MutableLiveData<NetworkResponse<List<ReelItemResDto>, String>>()
    val getReelsByUserResults: LiveData<NetworkResponse<List<ReelItemResDto>, String>> get() = _getReelsByUserResults
    fun getReelsByUser(userId: Int, reelOwnerId: Int) {
        Log.d(TAG, "USER_ID $userId")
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
                }
            }
        }
    }


    // POST REEL
    private val _postReelResults = MutableLiveData<NetworkResponse<ResponseBody, String>>()
    val postReelResults: LiveData<NetworkResponse<ResponseBody, String>> get() = _postReelResults
    fun postReel(
        image: MultipartBody.Part,
        reelName: RequestBody,
        date: RequestBody,
        description: RequestBody,
        sharedOnSocial: RequestBody,
        location: RequestBody,
        tagPeople: RequestBody,
        userId: RequestBody
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            userRepository.postReel(
                image = image,
                reelName = reelName,
                date = date,
                description = description,
                sharedOnSocial = sharedOnSocial,
                location = location,
                tagPeople = tagPeople,
                userId = userId
            ).collect {
                Log.d(TAG, "$it")
                when (it) {
                    is NetworkResponse.Loading -> {
                        _postReelResults.postValue(it)
                    }

                    is NetworkResponse.Success -> {
                        _postReelResults.postValue(it)
                        // CLEAR TAG SUGGESTIONS
                        _peopleTagSelectedUserIds.postValue(mutableListOf())
                    }

                    is NetworkResponse.Error -> {
                        _postReelResults.postValue(it)
                    }
                }
            }
        }
    }

    // POST LIKE
    private val _postLikeResult = MutableLiveData<NetworkResponse<PostLikeResDto, String>>()
    val postLikeResults: LiveData<NetworkResponse<PostLikeResDto, String>> get() = _postLikeResult
    fun postLike(reelId: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            userRepository.postLike(reelId = reelId).collect {
                Log.d(TAG, "POST_LIKE RESPONSE $$it")
                when (it) {
                    is NetworkResponse.Error -> {
                        Log.d(TAG, "POST_LIKE_ERROR ${it.error}")
                        _postLikeResult.postValue(it)
                    }

                    is NetworkResponse.Loading -> {
                        _postLikeResult.postValue(it)
                    }

                    is NetworkResponse.Success -> {
                        Log.d(TAG, "POST_LIKE_SUCCESS ${it.data}")
                        _postLikeResult.postValue(it)
                    }
                }
            }
        }
    }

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
                }
            }
        }
    }


    // LIST USERS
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
                }
            }
        }
    }

    // SEARCH USER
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
                }
            }
        }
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
                }
            }
        }
    }

    // USER DETAILS
    private val _userDetailsResult = MutableLiveData<NetworkResponse<UserResDto, String>>()
    val userDetailsResult: LiveData<NetworkResponse<UserResDto, String>> get() = _userDetailsResult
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
                }
            }
        }
    }

    // UPDATE USER
    private val _userUpdateResult = MutableLiveData<NetworkResponse<UserResDto, String>>()
    val userUpdateResult: LiveData<NetworkResponse<UserResDto, String>> get() = _userUpdateResult
    fun userUpdate(
        photo: MultipartBody.Part?,
        username: RequestBody?,
        email: RequestBody?,
        fullName: RequestBody?,
        mobile: RequestBody?,
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            userRepository.userUpdate(
                photo = photo,
                username = username,
                email = email,
                fullName = fullName,
                mobileNumber = mobile
            ).collect {
                when (it) {
                    is NetworkResponse.Loading -> {
                        _userUpdateResult.postValue(it)
                    }

                    is NetworkResponse.Success -> {
                        _userUpdateResult.postValue(it)
                    }

                    is NetworkResponse.Error -> {
                        _userUpdateResult.postValue(it)
                    }
                }
            }
        }
    }

    // REEL LIKES
    private val _reelLikesResult =
        MutableLiveData<NetworkResponse<List<ReelLikeItemResDto>, String>>()
    val reelLikesResult: LiveData<NetworkResponse<List<ReelLikeItemResDto>, String>> get() = _reelLikesResult
    fun reelLikes() {
        viewModelScope.launch(Dispatchers.IO) {
            userRepository.reelLikes().collect {
                when (it) {
                    is NetworkResponse.Loading -> {
                        _reelLikesResult.postValue(it)
                    }

                    is NetworkResponse.Success -> {
                        _reelLikesResult.postValue(it)
                    }

                    is NetworkResponse.Error -> {
                        _reelLikesResult.postValue(it)
                    }
                }
            }
        }
    }
}