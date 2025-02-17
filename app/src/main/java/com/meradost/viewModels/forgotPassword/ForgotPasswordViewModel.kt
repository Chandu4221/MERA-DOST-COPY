package com.meradost.viewModels.forgotPassword

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.meradost.data.remote.dto.findByEmail.FindByEmailErrorResDto
import com.meradost.data.remote.dto.findByEmail.FindByEmailResDto
import com.meradost.data.remote.utils.NetworkResponse
import com.meradost.data.repositories.user.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ForgotPasswordViewModel @Inject constructor(
    private val userRepository: UserRepository
) : ViewModel() {

    // TAG
    private val TAG = this::class.java.simpleName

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
