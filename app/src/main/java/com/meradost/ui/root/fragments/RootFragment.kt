package com.meradost.ui.root.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.view.animation.AnimationUtils
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment
import androidx.navigation.NavController
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import com.meradost.R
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

    private lateinit var rootNavHost: NavHostFragment
    private lateinit var rootNavController: NavController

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
        rootNavHost =
            childFragmentManager.findFragmentById(binding.rootNavHost.id) as NavHostFragment
        rootNavController = rootNavHost.navController

        // SETUP BOTTOM NAVIGATION WITH NAV CONTROLLER
        binding.bottomNavMenu.setupWithNavController(rootNavController)

        // SETUP FRAGMENT LISTENERS TO SHOW OR HIDE BOTTOM NAVIGATION
        setupFragmentListeners()

    }

    // TODO: REMOVE THIS CODE IF NOT NEEDED
    private fun handleSystemInsets() {
        // Adjust insets for the root navigation host
        ViewCompat.setOnApplyWindowInsetsListener(binding.rootNavHost) { v, insets ->
            val systemBars =
                insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(
                systemBars.left, 0, systemBars.right, 0
            ) // Top, left, right for rootNavHost
            insets
        }
        // Adjust insets for the bottom navigation menu
        ViewCompat.setOnApplyWindowInsetsListener(binding.bottomNavMenu) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, 0, systemBars.right, systemBars.bottom)
            // Bottom padding for BottomNavigationView
            insets
        }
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

    private fun setupFragmentListeners() {
        rootNavController.addOnDestinationChangedListener { _, destination, _ ->
            when (destination.id) {
                R.id.navigation_home,
                R.id.navigation_search,
                R.id.navigation_post,
                R.id.navigation_likes,
                R.id.navigation_profile
                -> {
                    if (binding.bottomNavMenu.visibility == View.GONE) {
                        val moveUp = AnimationUtils.loadAnimation(requireContext(), R.anim.move_up)
                        // binding.bottomNavMenu.startAnimation(moveUp)
                        binding.bottomNavMenu.visibility = View.VISIBLE
                    }
                }

                else -> {
                    if (binding.bottomNavMenu.visibility == View.VISIBLE) {
                        val moveDown =
                            AnimationUtils.loadAnimation(requireContext(), R.anim.move_down)
                        // binding.bottomNavMenu.startAnimation(moveDown)
                        binding.bottomNavMenu.visibility = View.GONE
                    }
                }
            }

//            when (destination.id) {
//                R.id.navigation_comments,
//                R.id.navigation_user_profile,
//                R.id.navigation_chat,
//                R.id.navigation_account_settings,
//                R.id.navigation_edit_profile,
//                R.id.navigation_chat_messages -> {
//                    if (binding.bottomNavMenu.visibility == View.VISIBLE) {
//                        val moveDown =
//                            AnimationUtils.loadAnimation(requireContext(), R.anim.move_down)
//                        binding.bottomNavMenu.startAnimation(moveDown)
//                        binding.bottomNavMenu.visibility = View.GONE
//                    }
//                }
//
//                else -> {
//                    if (binding.bottomNavMenu.visibility == View.GONE) {
//                        val moveUp = AnimationUtils.loadAnimation(requireContext(), R.anim.move_up)
//                        binding.bottomNavMenu.startAnimation(moveUp)
//                        binding.bottomNavMenu.visibility = View.VISIBLE
//                    }
//                }
//            }
        }
    }


}