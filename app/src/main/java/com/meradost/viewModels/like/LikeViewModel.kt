package com.meradost.viewModels.like

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.meradost.data.remote.dto.reelLikes.response.ReelLikeItemResDto
import com.meradost.data.remote.utils.NetworkResponse
import com.meradost.data.repositories.user.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LikeViewModel @Inject constructor(
    private val userRepository: UserRepository
) : ViewModel() {

    // TAG
    private val TAG = this::class.java.simpleName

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

}