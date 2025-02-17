package com.meradost.viewModels.profile

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.meradost.data.remote.dto.getReels.response.ReelItemResDto
import com.meradost.data.remote.utils.NetworkResponse
import com.meradost.data.repositories.user.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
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


}