package com.meradost.viewModels.post

import android.net.Uri
import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.meradost.data.models.login.LoginResDto
import com.meradost.data.remote.dto.common.UserResDto
import com.meradost.data.remote.dto.postReel.PostReelErrorResDto
import com.meradost.data.remote.utils.NetworkResponse
import com.meradost.data.repositories.user.UserRepository
import com.meradost.ui.root.adapters.postUploadPreviewAdapter.PostUploadItem
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.ResponseBody
import javax.inject.Inject

@HiltViewModel
class PostViewModel @Inject constructor(
    private val userRepository: UserRepository,
) : ViewModel() {
    // TAG
    private val TAG = this::class.java.simpleName

    // ====== PICKED UP MEDIA ITEMS =======
    private val _pickedUpMediaItems = MutableLiveData<List<PostUploadItem>>()
    val pickedUpMediaItems: LiveData<List<PostUploadItem>> get() = _pickedUpMediaItems
    fun setPickedMedia(items: List<PostUploadItem>) {
        _pickedUpMediaItems.value = items
    }

    fun clearPickedMedia() {
        _pickedUpMediaItems.value = emptyList()
    }

    // New function to update a specific item after cropping
    fun updateCroppedMediaItem(originalItemId: String, newUri: Uri) {
        val currentItems = _pickedUpMediaItems.value.orEmpty()
        val updatedItems = currentItems.map { item ->
            if (item.id == originalItemId) {
                item.copy(uri = newUri)
            } else {
                item
            }
        }
        _pickedUpMediaItems.value = updatedItems
        Log.d(TAG, "UPDATED ITEMS: $updatedItems")
    }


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


}