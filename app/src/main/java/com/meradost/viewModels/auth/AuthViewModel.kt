package com.meradost.viewModels.auth

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.meradost.data.models.login.LoginReqDto
import com.meradost.data.models.login.LoginResDto
import com.meradost.data.models.register.RegisterReqDto
import com.meradost.data.models.token.TokenReqDto
import com.meradost.data.remote.utils.Resource
import com.meradost.data.repositories.auth.AuthRepository
import com.meradost.libs.logger.LoggerManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val loggerManager: LoggerManager,
    private val authRepository: AuthRepository
) : ViewModel() {

    // CLASS NAME TAG USED FOR LOGGING PURPOSE
    private val TAG = this::class.java.simpleName

    // ======= REGISTER ==========
    // REGISTER RESPONSE LIVE DATA
    private val _registerResponse = MutableLiveData<Resource<String, String>>()
    val registerResponse: LiveData<Resource<String, String>> get() = _registerResponse

    // HANDLE REGISTER
    fun handleRegister(registerReqDto: RegisterReqDto) {
        viewModelScope.launch(Dispatchers.IO) {
            authRepository.register(registerReqDto).collect {
                when (it) {
                    is Resource.Loading -> {
                        _registerResponse.postValue(Resource.Loading())
                    }

                    is Resource.Success -> {
                        _registerResponse.postValue(Resource.Success(data = it.data))
                    }

                    is Resource.Error -> {
                        _registerResponse.postValue(Resource.Error(error = it.error))
                    }
                }
            }
        }
    }

    // ========== TOKEN =========
    // TOKEN RESPONSE LIVE DATA
    private val _tokenResponse = MutableLiveData<Resource<String, String>>()
    val tokenResponse: LiveData<Resource<String, String>> get() = _tokenResponse

    // HANDLE TOKEN
    fun handleToken(tokenReqDto: TokenReqDto) {
        viewModelScope.launch(Dispatchers.IO) {
            authRepository.token(tokenReqDto).collect {
                when (it) {
                    is Resource.Loading -> {
                        _tokenResponse.postValue(Resource.Loading())
                    }

                    is Resource.Success -> {
                        _tokenResponse.postValue(Resource.Success(data = it.data))
                    }

                    is Resource.Error -> {
                        _tokenResponse.postValue(Resource.Error(error = it.error))
                    }
                }
            }
        }
    }

    // ========== LOGIN =========
    // LOGIN RESPONSE LIVE DATA
    private val _loginResponse = MutableLiveData<Resource<LoginResDto, String>>()
    val loginResponse: LiveData<Resource<LoginResDto, String>> get() = _loginResponse

    // HANDLE LOGIN
    fun handleLogin(loginReqDto: LoginReqDto) {
        // METHOD NAME USED FOR LOGGING PURPOSE
        val METHOD_NAME = object {}.javaClass.enclosingMethod?.name.toString()

        Log.d(TAG, "handleLogin: $loginReqDto")

        viewModelScope.launch(Dispatchers.IO) {
            authRepository.login(loginReqDto).collect {

                when (it) {
                    is Resource.Loading -> {
                        _loginResponse.postValue(Resource.Loading())
                    }

                    is Resource.Success -> {
                        _loginResponse.postValue(Resource.Success(data = it.data))
                    }

                    is Resource.Error -> {
                        loggerManager.logException(TAG, METHOD_NAME, it.error)
                        _loginResponse.postValue(Resource.Error(error = it.error))
                    }
                }
            }
        }
    }
}