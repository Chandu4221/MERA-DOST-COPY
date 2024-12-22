package com.meradost.ui.auth.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.navArgs
import com.meradost.databinding.FragmentForgotPasswordBinding
import com.meradost.libs.loadingScreen.LoadingScreenManager
import com.meradost.viewModels.auth.AuthViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class ForgotPasswordFragment : Fragment() {
    // TAG
    private val TAG = this::class.java.simpleName

    // VIEW BINDING
    private var _binding: FragmentForgotPasswordBinding? = null
    private val binding get() = _binding!!

    // AUTH VIEW MODEL
    private val authViewModel: AuthViewModel by viewModels()

    // LOADING SCREEN MANAGER
    private lateinit var loadingScreenManager: LoadingScreenManager

    // NAV ARGS
    private val args: ForgotPasswordFragmentArgs by navArgs()
    private val email by lazy { args.email }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = FragmentForgotPasswordBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        // SET THE EMAIL ID FROM NAVIGATION ARGS IN TEXT INPUT LAYOUT
        binding.email.editText?.setText(args.email)

        // CLICK LISTENERS
        binding.sendResetLinkButton.setOnClickListener {
            // TODO: call forgot password here
            val email = binding.email.editText?.text.toString().trim()
            // authViewModel.handleForgotPassword(email)
        }

    }


    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}