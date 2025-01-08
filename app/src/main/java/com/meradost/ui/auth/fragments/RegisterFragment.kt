package com.meradost.ui.auth.fragments

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.navigation.NavOptions
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.meradost.R
import com.meradost.data.models.register.RegisterReqDto
import com.meradost.data.remote.utils.NetworkResponse
import com.meradost.databinding.FragmentRegisterBinding
import com.meradost.libs.dataValidation.DataValidationManager
import com.meradost.libs.loadingScreen.LoadingScreenManager
import com.meradost.ui.utils.hideKeyboard
import com.meradost.viewModels.AppViewModel
import com.meradost.viewModels.auth.AuthViewModel
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class RegisterFragment : Fragment() {
    private val TAG = this::class.java.simpleName

    // NAVIGATION ARGS
    private val args: RegisterFragmentArgs by navArgs()

    // VIEW BINDING
    private var _binding: FragmentRegisterBinding? = null
    private val binding get() = _binding!!

    // DATA VALIDATION MANAGER
    @Inject
    lateinit var dataValidationManager: DataValidationManager

    // AUTH VIEW MODEL
    private val authViewModel: AuthViewModel by viewModels()

    // APP VIEW MODEL
    private val appViewModel: AppViewModel by activityViewModels()
    private var fcmToken: String? = null



    // LOADING SCREEN MANAGER
    private lateinit var loadingScreenManager: LoadingScreenManager

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // INITIALIZE VIEW BINDING
        _binding = FragmentRegisterBinding.inflate(inflater, container, false)
        // SETUP LOADING SCREEN MANAGER
        loadingScreenManager = LoadingScreenManager(parentFragmentManager)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // OBSERVE APP VIEWMODEL FOR FCM TOKEN
        appViewModel.fcmToken.observe(viewLifecycleOwner) {
            fcmToken = it
        }

        // SET THE EMAIL ID FROM NAVIGATION ARGS IN TEXT INPUT LAYOUT
        binding.email.editText?.setText(args.email);

        // OBSERVER THE REGISTER RESPONSE IN AUTH VIEW MODEL
        authViewModel.registerResponse.observe(viewLifecycleOwner) {
            when (it) {
                is NetworkResponse.Loading -> {
                    // SHOW LOADING SCREEN
                    loadingScreenManager.showLoadingScreen()
                }

                is NetworkResponse.Success -> {
                    // HIDE LOADING SCREEN
                    loadingScreenManager.hideLoadingScreen()
                    // NAVIGATE TO LOGIN FRAGMENT
                    // navigateToLoginFragment()
                    // NAVIGATE TO ROOT FRAGMENT
                    navigateToRootFragment()
                }

                is NetworkResponse.Error -> {
                    Log.d(TAG, "=> ${it.error}")
                    loadingScreenManager.hideLoadingScreen()
                    Toast.makeText(requireContext(), "Something went wrong", Toast.LENGTH_SHORT)
                        .show()

                }

                is NetworkResponse.Reset -> {}
            }
        }

        // EMAIL TEXT WATCHER
        binding.email.editText?.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {}
            override fun onTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {
                if (binding.email.error != null) {
                    binding.email.error = null
                }
            }

            override fun afterTextChanged(p0: Editable?) {}
        })

        // FULL NAME TEXT WATCHER
        binding.fullName.editText?.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {}

            override fun onTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {
                if (binding.fullName.error != null) {
                    binding.fullName.error = null
                }
            }

            override fun afterTextChanged(p0: Editable?) {}
        })

        // USERNAME TEXT WATCHER
        binding.username.editText?.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {}

            override fun onTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {
                if (binding.username.error != null) {
                    binding.username.error = null
                }
            }

            override fun afterTextChanged(p0: Editable?) {}
        })

        // PASSWORD TEXT WATCHER
        binding.password.editText?.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {}
            override fun onTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {
                if (binding.password.error != null) {
                    binding.password.error = null
                }
            }

            override fun afterTextChanged(p0: Editable?) {}
        })

        // MOBILE NUMBER TEXT WATCHER
        binding.mobile.editText?.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {}
            override fun onTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {
                if (binding.mobile.error != null) {
                    binding.mobile.error = null
                }
            }

            override fun afterTextChanged(p0: Editable?) {}
        })

        // ON LOGIN CLICK
        binding.loginBtn.setOnClickListener {
            navigateToLoginFragment()
        }

        // ON REGISTER CLICK
        binding.signupButton.setOnClickListener {
            // VALIDATE INPUT FIELDS
            // VALIDATE INPUT FIELDS
            val usernameLayout = binding.username
            val passwordLayout = binding.password
            val emailLayout = binding.email
            val mobileNumberLayout = binding.mobile
            val fullNameLayout = binding.fullName
            val username = usernameLayout.editText?.text.toString().trim()
            val password = passwordLayout.editText?.text.toString().trim()
            val email = emailLayout.editText?.text.toString().trim()
            val mobile = mobileNumberLayout.editText?.text.toString().trim()
            val fullName = fullNameLayout.editText?.text.toString().trim()
            // VALIDATE USERNAME
            val isUsernameValid =
                dataValidationManager.validateNotEmpty(username, "Username Required") { errMsg ->
                    usernameLayout.error = errMsg
                }
            // VALIDATE PASSWORD
            val isPasswordValid =
                dataValidationManager.validateNotEmpty(password, "Password Required") { errMsg ->
                    passwordLayout.error = errMsg
                }
            // VALIDATE EMAIL ADDRESS
            val isEmailValid =
                dataValidationManager.validateEmail(email, "Email Required") { errMsg ->
                    emailLayout.error = errMsg
                }

            val isMobileValid = if (mobile.isNotEmpty()) {
                dataValidationManager.validateMobileNumber(
                    mobile,
                    "Enter Valid Mobile Number"
                ) { errMsg ->
                    mobileNumberLayout.error = errMsg
                }
            } else {
                true
            }
            val isFullNameValid =
                dataValidationManager.validateNotEmpty(fullName, "Full Name Required") { errMsg ->
                    fullNameLayout.error = errMsg
                }

            if (!isUsernameValid || !isPasswordValid || !isEmailValid || !isMobileValid || !isFullNameValid) {
                return@setOnClickListener
            }
            // HIDE KEYBOARD
            requireContext().hideKeyboard(binding.root)
            // PERFORM REGISTER
            authViewModel.handleRegister(
                RegisterReqDto(
                    username = username,
                    password = password,
                    email = email,
                    mobile = mobile,
                    fullName = fullName,
                    fcmToken = fcmToken
                )
            )
        }

    }


    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private fun navigateToLoginFragment() {
        val navOptions = NavOptions.Builder()
            .setPopUpTo(R.id.registerFragment, true) // Clear back stack up to the current fragment
            .build()
        findNavController().navigate(
            RegisterFragmentDirections.actionRegisterFragmentToLoginFragment(),
            navOptions
        )
    }

    private fun navigateToRootFragment() {
        // IF USER IS LOGGED IN NAVIGATE TO ROOT FRAGMENT
        val navOptions = NavOptions.Builder()
            .setPopUpTo(R.id.main_nav_graph, true)
            .build()
        findNavController().navigate(
            RegisterFragmentDirections.actionRegisterFragmentToRootFragment(), navOptions
        )
    }

}