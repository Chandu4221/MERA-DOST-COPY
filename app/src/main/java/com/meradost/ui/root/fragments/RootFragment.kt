package com.meradost.ui.root.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import com.meradost.databinding.FragmentRootBinding
import dagger.hilt.android.AndroidEntryPoint

/**
 * THIS FRAGMENT IS THE ROOT ENTRY FOR THE BOTTOM NAVIGATION MENU
 * IT HOSTS HOME, SEARCH, POST, LIKES  AND PROFILE FRAGMENTS
 * */

@AndroidEntryPoint
class RootFragment : Fragment() {
    private val TAG = this::class.java.simpleName

    // VIEW BINDING
    private var _binding: FragmentRootBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // INITIALIZE VIEW BINDING
        _binding = FragmentRootBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        // NAV HOST FRAGMENT
        val rootNavHost =
            childFragmentManager.findFragmentById(binding.rootNavHost.id) as NavHostFragment
        val rootNavController = rootNavHost.navController

        // SETUP BOTTOM NAVIGATION WITH NAV CONTROLLER
        binding.bottomNavMenu.setupWithNavController(rootNavController)

        // ADJUST WINDOW_SOFT_INPUT_MODE TO ADJUST RESIZE
        activity?.window?.setSoftInputMode(android.view.WindowManager.LayoutParams.SOFT_INPUT_ADJUST_PAN)

        // ADJUST WINDOW_SOFT_INPUT_MODE TO ADJUST PAN
        adjustPan()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private fun adjustResize() {
        activity?.window?.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE)
    }

    private fun adjustPan() {
        // ADJUST WINDOW_SOFT_INPUT_MODE TO ADJUST RESIZE
        activity?.window?.setSoftInputMode(android.view.WindowManager.LayoutParams.SOFT_INPUT_ADJUST_PAN)

    }
}