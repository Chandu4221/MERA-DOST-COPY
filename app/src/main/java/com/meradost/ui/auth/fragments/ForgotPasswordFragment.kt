package com.meradost.ui.auth.fragments

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.meradost.data.remote.utils.NetworkResponse
import com.meradost.databinding.FragmentForgotPasswordBinding
import com.meradost.libs.dataStore.DataStoreManager
import com.meradost.libs.dataValidation.DataValidationManager
import com.meradost.libs.loadingScreen.LoadingScreenManager
import com.meradost.utils.createRequestBody
import com.meradost.viewModels.forgotPassword.ForgotPasswordViewModel
import com.meradost.viewModels.user.UserViewModel
import dagger.hilt.android.AndroidEntryPoint
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import javax.inject.Inject

@AndroidEntryPoint
class ForgotPasswordFragment : Fragment() {
    // TAG
    private val TAG = this::class.java.simpleName

    // VIEW BINDING
    private var _binding: FragmentForgotPasswordBinding? = null
    private val binding get() = _binding!!

    // AUTH VIEW MODEL
    private val userViewModel: UserViewModel by viewModels()
    private val forgotPasswordViewModel: ForgotPasswordViewModel by viewModels()

    // LOADING SCREEN MANAGER
    private lateinit var loadingScreenManager: LoadingScreenManager

    // DATA VALIDATION MANAGER
    @Inject
    lateinit var dataValidationManager: DataValidationManager

    @Inject
    lateinit var dataStoreManager: DataStoreManager


    // NAV ARGS
    private val args: ForgotPasswordFragmentArgs by navArgs()
    private val email by lazy { args.email }
    private var userId: Int? = null
    private var username: String? = null
    private var authToken: String? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = FragmentForgotPasswordBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        loadingScreenManager = LoadingScreenManager(parentFragmentManager)
        // SET THE EMAIL ID FROM NAVIGATION ARGS IN TEXT INPUT LAYOUT
        binding.email.editText?.setText(email)

        // ====== VIEW MODEL OBSERVERS =====
        // FIND BY EMAIL OBSERVER
        forgotPasswordViewModel.findByEmailResult.observe(viewLifecycleOwner) {
            when (it) {
                is NetworkResponse.Error -> {
                    Log.d(TAG, "FIND_BY_EMAIL ${it.error} ${it.errorData} ${it.data}")
                    loadingScreenManager.hideLoadingScreen()
                    Toast.makeText(requireContext(), "${it.errorData?.message}", Toast.LENGTH_LONG)
                        .show()
                }

                is NetworkResponse.Loading -> {
                    loadingScreenManager.showLoadingScreen()
                }

                is NetworkResponse.Success -> {
                    loadingScreenManager.hideLoadingScreen()
                    binding.email.error = null
                    // SHOW PASSWORD AND CONFIRM PASSWORD FIELDS
                    binding.password.visibility = View.VISIBLE
                    binding.confirmPassword.visibility = View.VISIBLE
                    binding.updateBtn.visibility = View.VISIBLE
                    // HIDE VERIFY BTN
                    binding.verifyBtn.visibility = View.GONE
                    // SET USERNAME AND USERID
                    username = it.data?.username
                    userId = it.data?.userId
                    authToken = it.data?.token
                }

                is NetworkResponse.Reset -> {
                }
            }
        }

        // USER UPDATE OBSERVER
        userViewModel.userUpdateWithTokenResult.observe(viewLifecycleOwner) {
            when (it) {
                is NetworkResponse.Error -> {
                    loadingScreenManager.hideLoadingScreen()
                    Toast.makeText(
                        requireContext(),
                        "Error Updating Password",
                        Toast.LENGTH_SHORT
                    ).show()

                }

                is NetworkResponse.Loading -> {
                    loadingScreenManager.showLoadingScreen()
                }

                is NetworkResponse.Reset -> {}
                is NetworkResponse.Success -> {
                    loadingScreenManager.hideLoadingScreen()
                    Toast.makeText(
                        requireContext(),
                        "Password Updated Successfully",
                        Toast.LENGTH_SHORT
                    ).show()
                    findNavController().navigate(ForgotPasswordFragmentDirections.actionForgotPasswordFragmentToLoginFragment())
                }
            }
        }

        // ======= CLICK LISTENERS =====
        // VERIFY BTN CLICK
        binding.verifyBtn.setOnClickListener {
            val email = binding.email.editText?.text.toString().trim()
            forgotPasswordViewModel.findByEmail(email = email)
        }
        // UPDATE BTN CLICK
        binding.updateBtn.setOnClickListener {
            val passwordLayout = binding.password
            val confirmPasswordLayout = binding.confirmPassword
            val password = passwordLayout.editText?.text.toString().trim()
            val confirmPassword = confirmPasswordLayout.editText?.text.toString().trim()
            // PASSWORD AND CONFIRM PASSWORD VALIDATIONS
            val isPasswordValid =
                dataValidationManager.validateNotEmpty(password, "Password Required") { errMsg ->
                    passwordLayout.error = errMsg
                }
            val isConfirmPasswordValid = dataValidationManager.validateNotEmpty(
                confirmPassword,
                "Confirm Password Required"
            ) { errMsg ->
                confirmPasswordLayout.error = errMsg
            }

            if (isPasswordValid && isConfirmPasswordValid && password == confirmPassword) {
                binding.password.error = null
                updateUserPassword(
                    password = password,
                    confirmPassword = confirmPassword
                )
            } else {
                binding.password.error = "Password does not match"
            }
        }

    }


    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private fun updateUserPassword(
        password: String,
        confirmPassword: String
    ) {
        if (userId == null && username == null) {
            return
        }
        val passwordPart = createRequestBody("password", password)!!
        val userIdPart = userId.toString().toRequestBody(MultipartBody.FORM)
        if (!authToken.isNullOrEmpty()) {
            userViewModel.userUpdateWithToken(
                authToken = authToken!!,
                photo = null,
                userDetails = mapOf(
                    "password" to passwordPart,
                    "id" to userIdPart
                )
            )
        }

    }

}