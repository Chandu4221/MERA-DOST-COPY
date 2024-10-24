package com.meradost.ui.auth.fragments

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.NavOptions
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.meradost.R
import com.meradost.data.models.register.RegisterReqDto
import com.meradost.data.remote.utils.Resource
import com.meradost.databinding.FragmentRegisterBinding
import com.meradost.libs.dataValidation.DataValidationManager
import com.meradost.libs.loadingScreen.LoadingScreenManager
import com.meradost.ui.utils.hideKeyboard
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
        // SET THE EMAIL ID FROM NAVIGATION ARGS IN TEXT INPUT LAYOUT
        binding.email.editText?.setText(args.email);

        // OBSERVER THE REGISTER RESPONSE IN AUTH VIEW MODEL
        authViewModel.registerResponse.observe(viewLifecycleOwner) {
            when (it) {
                is Resource.Loading -> {
                    // SHOW LOADING SCREEN
                    loadingScreenManager.showLoadingScreen()
                }

                is Resource.Success -> {
                    // HIDE LOADING SCREEN
                    loadingScreenManager.hideLoadingScreen()
                    // NAVIGATE TO LOGIN FRAGMENT
                    navigateToLoginFragment()
                }

                is Resource.Error -> {
                    Log.d(TAG, "=> ${it.error}")
                    loadingScreenManager.hideLoadingScreen()
                    Toast.makeText(requireContext(), "Something went wrong", Toast.LENGTH_SHORT)
                        .show()

                }
            }
        }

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
            val username = usernameLayout.editText?.text.toString().trim()
            val password = passwordLayout.editText?.text.toString().trim()
            val email = emailLayout.editText?.text.toString().trim()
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
            if (!isUsernameValid || !isPasswordValid || !isEmailValid) {
                return@setOnClickListener
            }
            // HIDE KEYBOARD
            requireContext().hideKeyboard(binding.root)
            // PERFORM REGISTER
            authViewModel.handleRegister(
                RegisterReqDto(
                    username = username,
                    password = password,
                    email = email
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

}