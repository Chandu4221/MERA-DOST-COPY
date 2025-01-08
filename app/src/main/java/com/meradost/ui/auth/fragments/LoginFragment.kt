package com.meradost.ui.auth.fragments

import android.accounts.AccountManager
import android.app.Activity
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.NavOptions
import androidx.navigation.fragment.findNavController
import com.google.android.gms.common.AccountPicker
import com.meradost.R
import com.meradost.config.AppConstants
import com.meradost.data.models.login.LoginReqDto
import com.meradost.data.remote.utils.NetworkResponse
import com.meradost.databinding.FragmentLoginBinding
import com.meradost.libs.dataStore.DataStoreManager
import com.meradost.libs.dataValidation.DataValidationManager
import com.meradost.libs.loadingScreen.LoadingScreenManager
import com.meradost.ui.utils.hideKeyboard
import com.meradost.viewModels.AppViewModel
import com.meradost.viewModels.auth.AuthViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

@AndroidEntryPoint
class LoginFragment : Fragment() {
    private val TAG = this::class.java.simpleName

    //  VIEW BINDING
    private var _binding: FragmentLoginBinding? = null
    private val binding get() = _binding!!

    // DATA STORE MANAGER
    @Inject
    lateinit var dataStoreManager: DataStoreManager

    // DATA VALIDATION MANAGER
    @Inject
    lateinit var dataValidationManager: DataValidationManager

    // AUTH VIEW MODEL
    private val authViewModel: AuthViewModel by viewModels()

    // APP VIEW MODEL
    private val appViewModel: AppViewModel by activityViewModels()
    private var fcmToken: String? = null


    // LOADING SCREEN DIALOG
    private lateinit var loadingScreenManager: LoadingScreenManager

    // ACTIVITY RESULT LAUNCHER FOR ACCOUNT PICKER
    private val pickupAccountLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                val accountName = result.data?.getStringExtra(AccountManager.KEY_ACCOUNT_NAME)
                accountName?.let {
                    navigateToRegisterFragment(selectedEmailId = it)
                }
            }
        }

    private val pickupAccountLauncherForgotPassword =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                val accountName = result.data?.getStringExtra(AccountManager.KEY_ACCOUNT_NAME)
                accountName?.let {
                    navigateToForgotPasswordFragment(selectedEmailId = it)
                }
            }
        }


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // INITIALIZE VIEW BINDING
        _binding = FragmentLoginBinding.inflate(inflater, container, false)
        // SETUP LOADING SCREEN MANAGER
        loadingScreenManager = LoadingScreenManager(parentFragmentManager)
        // CHECK FOR THE JWT ACCESS TOKEN
        // IF PRESENT NAVIGATE DIRECTLY TO ROOT FRAGMENT
        viewLifecycleOwner.lifecycleScope.launch {
            val token = withContext(Dispatchers.IO) {
                dataStoreManager.getStringPreferenceKey(AppConstants.ACCESS_TOKEN_KEY)
            }
            if (!token.isNullOrEmpty()) {
                navigateToRootFragment()
                return@launch
            } else {
                binding.tempLoadingScreen.visibility = View.GONE
            }
        }
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        // OBSERVE APP VIEWMODEL FOR FCM TOKEN
        appViewModel.fcmToken.observe(viewLifecycleOwner) {
            fcmToken = it
        }

        // OBSERVE THE CHANGES IN LOGIN RESPONSE
        authViewModel.loginResponse.observe(viewLifecycleOwner) {
            when (it) {
                is NetworkResponse.Loading -> {
                    // IF LOGIN RESPONSE IS LOADING, SHOW LOADING SCREEN
                    loadingScreenManager.showLoadingScreen()
                }

                is NetworkResponse.Success -> {
                    //  IF LOGIN RESPONSE IS SUCCESS, HIDE LOADING SCREEN
                    loadingScreenManager.hideLoadingScreen()
                    // NAVIGATE TO ROOT FRAGMENT
                    navigateToRootFragment()
                }

                is NetworkResponse.Error -> {
                    Log.d(TAG, "${it}")
                    // IF LOGIN RESPONSE IS ERROR, HIDE LOADING SCREEN
                    loadingScreenManager.hideLoadingScreen()
                    Toast.makeText(requireContext(), "${it.errorData}", Toast.LENGTH_SHORT)
                        .show()
                }

                is NetworkResponse.Reset -> {}
            }
        }

        // CLICK LISTENERS
        // LOGIN BUTTON CLICK
        binding.loginBtn.setOnClickListener {
            // VALIDATE INPUT FIELDS
            val usernameLayout = binding.username
            val passwordLayout = binding.password
            val username = usernameLayout.editText?.text.toString().trim()
            val password = passwordLayout.editText?.text.toString().trim()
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

            // IF ANY FIELD IS INVALID RETURN
            if (!isUsernameValid || !isPasswordValid) {
                return@setOnClickListener
            }
            // HIDE KEYBOARD IF OPEN
            requireContext().hideKeyboard(binding.root)

            // LOGIN API CALL
            authViewModel.handleLogin(
                LoginReqDto(
                    username = username,
                    password = password,
                    fcmToken = fcmToken
                )
            )
        }
        // FORGOT PASSWORD BUTTON CLICK
        binding.forgotPassBtn.setOnClickListener {
            launchForgotPasswordAccountPicker()
        }
        // SIGN UP BUTTON CLICK
        binding.signup.setOnClickListener {
            launchAccountPicker()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    // CUSTOM FUNCTIONS
    private fun navigateToRegisterFragment(selectedEmailId: String) {
        findNavController().navigate(
            LoginFragmentDirections.actionLoginFragmentToRegisterFragment(
                email = selectedEmailId
            )
        )
    }

    private fun navigateToForgotPasswordFragment(selectedEmailId: String) {
        findNavController().navigate(
            LoginFragmentDirections.actionLoginFragmentToForgotPasswordFragment(
                email = selectedEmailId
            )
        )
    }

    private fun navigateToRootFragment() {
        // IF USER IS LOGGED IN NAVIGATE TO ROOT FRAGMENT
        val navOptions = NavOptions.Builder()
            .setPopUpTo(R.id.main_nav_graph, true)
            .build()
        findNavController().navigate(
            LoginFragmentDirections.actionLoginFragmentToRootFragment(), navOptions
        )
    }

    private fun launchAccountPicker() {
        val intent = AccountPicker.newChooseAccountIntent(
            AccountPicker.AccountChooserOptions.Builder()
                .setAllowableAccountsTypes(listOf("com.google"))
                .setAlwaysShowAccountPicker(true)
                .build()


        )
        pickupAccountLauncher.launch(intent)
    }

    private fun launchForgotPasswordAccountPicker() {
        val intent = AccountPicker.newChooseAccountIntent(
            AccountPicker.AccountChooserOptions.Builder()
                .setAllowableAccountsTypes(listOf("com.google"))
                .setAlwaysShowAccountPicker(true)
                .build()


        )
        pickupAccountLauncherForgotPassword.launch(intent)
    }

}