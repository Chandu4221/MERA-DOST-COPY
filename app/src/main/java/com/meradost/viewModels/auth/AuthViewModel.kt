package com.meradost.viewModels.auth

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.google.gson.reflect.TypeToken
import com.meradost.config.AppConstants
import com.meradost.data.models.login.LoginReqDto
import com.meradost.data.models.login.LoginResDto
import com.meradost.data.models.register.RegisterReqDto
import com.meradost.data.models.register.RegisterResDto
import com.meradost.data.models.token.TokenReqDto
import com.meradost.data.remote.utils.NetworkResponse
import com.meradost.data.repositories.auth.AuthRepository
import com.meradost.libs.dataStore.DataStoreManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val dataStoreManager: DataStoreManager
) : ViewModel() {

    // CLASS NAME TAG USED FOR LOGGING PURPOSE
    private val TAG = this::class.java.simpleName

    // ======= REGISTER ==========
    // REGISTER RESPONSE LIVE DATA
    private val _registerResponse = MutableLiveData<NetworkResponse<RegisterResDto, String>>()
    val registerResponse: LiveData<NetworkResponse<RegisterResDto, String>> get() = _registerResponse

    // HANDLE REGISTER
    fun handleRegister(registerReqDto: RegisterReqDto) {
        viewModelScope.launch(Dispatchers.IO) {
            authRepository.register(registerReqDto).collect {
                when (it) {
                    is NetworkResponse.Loading -> {
                        _registerResponse.postValue(NetworkResponse.Loading())
                    }

                    is NetworkResponse.Success -> {
                        _registerResponse.postValue(NetworkResponse.Success(data = it.data))
                    }

                    is NetworkResponse.Error -> {
                        _registerResponse.postValue(
                            NetworkResponse.Error(
                                error = it.error,
                                errorData = it.errorData
                            )
                        )
                    }

                    is NetworkResponse.Reset -> {
                        _registerResponse.postValue(NetworkResponse.Reset())
                    }
                }
            }
        }
    }

    fun resetRegister() {
        _registerResponse.postValue(NetworkResponse.Reset())
    }

    // ========== TOKEN =========
    // TOKEN RESPONSE LIVE DATA
    private val _tokenResponse = MutableLiveData<NetworkResponse<String, String>>()
    val tokenResponse: LiveData<NetworkResponse<String, String>> get() = _tokenResponse

    // HANDLE TOKEN
    fun handleToken(tokenReqDto: TokenReqDto) {
        viewModelScope.launch(Dispatchers.IO) {
            authRepository.token(tokenReqDto).collect {
                when (it) {
                    is NetworkResponse.Loading -> {
                        _tokenResponse.postValue(NetworkResponse.Loading())
                    }

                    is NetworkResponse.Success -> {
                        _tokenResponse.postValue(NetworkResponse.Success(data = it.data))
                    }

                    is NetworkResponse.Error -> {
                        _tokenResponse.postValue(NetworkResponse.Error(error = it.error))
                    }

                    is NetworkResponse.Reset -> {
                        _tokenResponse.postValue(NetworkResponse.Reset())
                    }
                }
            }
        }
    }

    fun resetToken() {
        _tokenResponse.postValue(NetworkResponse.Reset())
    }

    // ========== LOGIN =========
    // LOGIN RESPONSE LIVE DATA
    private val _loginResponse = MutableLiveData<NetworkResponse<LoginResDto, String>>()
    val loginResponse: LiveData<NetworkResponse<LoginResDto, String>> get() = _loginResponse

    // HANDLE LOGIN
    fun handleLogin(loginReqDto: LoginReqDto) {
        viewModelScope.launch(Dispatchers.IO) {
            authRepository.login(loginReqDto).collect {

                when (it) {
                    is NetworkResponse.Loading -> {
                        _loginResponse.postValue(NetworkResponse.Loading())
                    }

                    is NetworkResponse.Success -> {
                        _loginResponse.postValue(NetworkResponse.Success(data = it.data))
                    }

                    is NetworkResponse.Error -> {
                        _loginResponse.postValue(
                            NetworkResponse.Error(
                                error = it.error,
                                errorData = it.errorData
                            )
                        )
                    }

                    is NetworkResponse.Reset -> {
                        _loginResponse.postValue(NetworkResponse.Reset())
                    }
                }
            }
        }
    }

    fun resetLogin() {
        _loginResponse.postValue(NetworkResponse.Reset())
    }

    // OBSERVE THE FOLLOWERS FROM DATA STORE
    val followerIds: LiveData<List<Int>?> = dataStoreManager.getPojoAsFlow<List<Int>>(
        AppConstants.FOLLOWERS_IDS_KEY,
        object : TypeToken<List<Int>>() {}.type
    ).asLiveData()




}