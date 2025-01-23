package com.meradost.viewModels.user

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.meradost.data.models.searchUser.SearchUserReqDto
import com.meradost.data.remote.dto.common.UserResDto
import com.meradost.data.remote.dto.createComment.request.CreateCommentReqDto
import com.meradost.data.remote.dto.findByEmail.FindByEmailErrorResDto
import com.meradost.data.remote.dto.findByEmail.FindByEmailResDto
import com.meradost.data.remote.dto.getComments.response.CommentItemResDto
import com.meradost.data.remote.dto.getReels.response.ReelItemResDto
import com.meradost.data.remote.dto.getUserDetails.GetUserDetailsResDto
import com.meradost.data.remote.dto.postLike.response.PostLikeResDto
import com.meradost.data.remote.dto.postReel.PostReelErrorResDto
import com.meradost.data.remote.dto.reelLikes.response.ReelLikeItemResDto
import com.meradost.data.remote.utils.NetworkResponse
import com.meradost.data.repositories.user.UserRepository
import com.meradost.libs.dataStore.DataStoreManager
import com.meradost.ui.root.adapters.syncContactsAdapter.SyncContactItem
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

    // ========== TAG SUGGESTIONS ==========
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

                    is NetworkResponse.Reset -> {
                        _tagSuggestions.postValue(it)
                    }

                    else -> {}
                }
            }
        }
    }

    fun resetTagSuggestions() {
        _tagSuggestions.postValue(NetworkResponse.Reset())
    }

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


    // ========== POST REEL ==========
    private val _postReelResults =
        MutableLiveData<NetworkResponse<ResponseBody, PostReelErrorResDto>>()
    val postReelResults: LiveData<NetworkResponse<ResponseBody, PostReelErrorResDto>> get() = _postReelResults
    fun postReel(
        images: List<MultipartBody.Part>,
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
                images = images,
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
                    }

                    is NetworkResponse.Error -> {
                        _postReelResults.postValue(it)
                    }

                    is NetworkResponse.Reset -> {
                        _postReelResults.postValue(it)
                    }

                    else -> {}
                }
            }
        }
    }

    fun resetPostReel() {
        _postReelResults.postValue(NetworkResponse.Reset())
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

    // ========== GET CURRENT LOGGED IN USER DETAILS ==========
    private val _currentUserDetailsResult =
        MutableLiveData<NetworkResponse<GetUserDetailsResDto, String>>()
    val currentUserDetailsResult: LiveData<NetworkResponse<GetUserDetailsResDto, String>> get() = _currentUserDetailsResult
    fun getCurrentUserDetails() {
        viewModelScope.launch(Dispatchers.IO) {
            userRepository.getCurrentUserDetails().collect {
                when (it) {
                    is NetworkResponse.Loading -> {
                        _currentUserDetailsResult.postValue(it)
                    }

                    is NetworkResponse.Success -> {
                        _currentUserDetailsResult.postValue(it)
                    }

                    is NetworkResponse.Error -> {
                        _currentUserDetailsResult.postValue(it)
                    }

                    is NetworkResponse.Reset -> {
                        _currentUserDetailsResult.postValue(it)
                    }
                }
            }
        }
    }

    fun resetCurrentUser() {
        _currentUserDetailsResult.postValue(NetworkResponse.Reset())
    }


    // ========== UPDATE USER ==========
    private val _userUpdateResult = MutableLiveData<NetworkResponse<UserResDto, String>>()
    val userUpdateResult: LiveData<NetworkResponse<UserResDto, String>> get() = _userUpdateResult
    fun userUpdate(
        photo: MultipartBody.Part?,
        userDetails: Map<String, RequestBody>
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            userRepository.userUpdate(
                photo = photo,
                userDetails = userDetails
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

                    is NetworkResponse.Reset -> {
                        _userUpdateResult.postValue(it)
                    }

                    else -> {}
                }
            }
        }
    }

    fun resetUserUpdate() {
        _userUpdateResult.postValue(NetworkResponse.Reset())
    }

    // ======= UPDATE USER WITH TOKEN =====
    private val _userUpdateWithTokenResult = MutableLiveData<NetworkResponse<UserResDto, String>>()
    val userUpdateWithTokenResult: LiveData<NetworkResponse<UserResDto, String>> get() = _userUpdateWithTokenResult
    fun userUpdateWithToken(
        authToken: String,
        photo: MultipartBody.Part?,
        userDetails: Map<String, RequestBody>
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            userRepository.userUpdateWithAuthToken(
                authToken = authToken,
                photo = photo,
                userDetails = userDetails
            ).collect {
                when (it) {
                    is NetworkResponse.Loading -> {
                        _userUpdateWithTokenResult.postValue(it)
                    }

                    is NetworkResponse.Success -> {
                        _userUpdateWithTokenResult.postValue(it)
                    }

                    is NetworkResponse.Error -> {
                        _userUpdateWithTokenResult.postValue(it)
                    }

                    is NetworkResponse.Reset -> {
                        _userUpdateWithTokenResult.postValue(it)
                    }
                }
            }
        }
    }


    // ========== REEL LIKES ==========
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

                    is NetworkResponse.Reset -> {
                        _reelLikesResult.postValue(it)
                    }

                    else -> {}
                }
            }
        }
    }

    fun resetLikes() {
        _reelLikesResult.postValue(NetworkResponse.Reset())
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

    // ===== SYNC CONTACTS VERIFY =====
    private val _syncContactsResult =
        MutableLiveData<NetworkResponse<Map<String, String>, String>>()
    val syncContactsResult: LiveData<NetworkResponse<Map<String, String>, String>> get() = _syncContactsResult
    fun syncContacts(phoneNumbers: List<String>) {
        viewModelScope.launch(Dispatchers.IO) {
            userRepository.syncContacts(phoneNumbers = phoneNumbers).collect {
                when (it) {
                    is NetworkResponse.Error -> {
                        _syncContactsResult.postValue(it)
                    }

                    is NetworkResponse.Loading -> {
                        _syncContactsResult.postValue(it)
                    }

                    is NetworkResponse.Reset -> {
                        _syncContactsResult.postValue(it)
                    }

                    is NetworkResponse.Success -> {
                        _syncContactsResult.postValue(it)
                    }

                    else -> {}
                }
            }
        }
    }

    // ==== READ ALL SYNC CONTACTS FROM LOCAL DATABASE AS FLOW ====
    private val _readAllContactsAsFlowResult =
        MutableLiveData<List<SyncContactItem>>()
    val readAllContactsAsFlowResult: LiveData<List<SyncContactItem>> get() = _readAllContactsAsFlowResult
    fun readAllContactsAsFlow() {
        viewModelScope.launch(Dispatchers.IO) {
            userRepository.readAllContactsAsFlow().collect {
                _readAllContactsAsFlowResult.postValue(it)
            }
        }
    }

    // FIND USER BY EMAIL
    private val _findByEmailResult =
        MutableLiveData<NetworkResponse<FindByEmailResDto, FindByEmailErrorResDto>>()
    val findByEmailResult: LiveData<NetworkResponse<FindByEmailResDto, FindByEmailErrorResDto>> get() = _findByEmailResult
    fun findByEmail(email: String) {
        viewModelScope.launch(Dispatchers.IO) {
            userRepository.findByEmail(email = email).collect {
                when (it) {
                    is NetworkResponse.Loading -> {
                        _findByEmailResult.postValue(it)
                    }

                    is NetworkResponse.Success -> {
                        _findByEmailResult.postValue(it)
                    }

                    is NetworkResponse.Error -> {
                        _findByEmailResult.postValue(it)
                    }

                    is NetworkResponse.Reset -> {
                        _findByEmailResult.postValue(it)
                    }
                }
            }
        }
    }
}
