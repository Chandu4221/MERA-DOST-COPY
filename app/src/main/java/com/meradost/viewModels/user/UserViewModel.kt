package com.meradost.viewModels.user

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.meradost.data.remote.dto.common.UserResDto
import com.meradost.data.remote.dto.getUserDetails.GetUserDetailsResDto
import com.meradost.data.remote.utils.NetworkResponse
import com.meradost.data.repositories.user.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import okhttp3.MultipartBody
import okhttp3.RequestBody
import javax.inject.Inject

@HiltViewModel
class UserViewModel @Inject constructor(
    private val userRepository: UserRepository,
) : ViewModel() {
    // TAG
    private val TAG = this::class.java.simpleName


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


}
