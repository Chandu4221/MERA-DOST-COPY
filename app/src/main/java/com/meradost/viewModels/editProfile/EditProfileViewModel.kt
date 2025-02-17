package com.meradost.viewModels.editProfile

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.meradost.data.remote.dto.common.UserResDto
import com.meradost.data.remote.utils.NetworkResponse
import com.meradost.data.repositories.user.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import okhttp3.MultipartBody
import okhttp3.RequestBody
import javax.inject.Inject

@HiltViewModel
class EditProfileViewModel @Inject constructor(
    private val userRepository: UserRepository
) : ViewModel() {
    // TAG
    private val TAG = this::class.java.simpleName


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


}