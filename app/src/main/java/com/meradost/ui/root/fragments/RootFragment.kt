package com.meradost.ui.root.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.NavController
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.NavigationUI
import androidx.navigation.ui.setupWithNavController
import com.meradost.R
import com.meradost.databinding.FragmentRootBinding
import com.meradost.ui.utils.GetImageVideoContent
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

//    private val imageVideoPicker = registerForActivityResult(GetImageVideoContent()) {
//        switchToPostNavGraph()
//    }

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

        // SETUP POST CREATE CLICK LISTENER
        // setupPostCreateClickListener()

        // LISTEN FOR BACKSTACK CHANGES TO HANDLE BOTTOM NAV BAR VISIBILITY
//        childFragmentManager.addOnBackStackChangedListener {
//            handleBackStackChanged()
//        }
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
                        binding.bottomNavMenu.visibility = View.VISIBLE
                    }
                }

//                R.id.navigation_postUploadPreview -> {
//                    if (binding.bottomNavMenu.visibility == View.VISIBLE) {
//                        binding.bottomNavMenu.visibility = View.GONE
//                    }
//                }

                else -> {
                    if (binding.bottomNavMenu.visibility == View.VISIBLE) {
                        binding.bottomNavMenu.visibility = View.GONE
                    }
                }
            }
        }
    }

    private fun setupPostCreateClickListener() {
        // CUSTOM CLICK LISTENER TO HANDLE POST CREATE BOTTOM MENU ITEM
        binding.bottomNavMenu.setOnItemSelectedListener { menuItem ->
            when (menuItem.itemId) {
                R.id.navigation_post -> {
                    handlePostMenuItemClick()
                    true
                }

                else -> {
                    NavigationUI.onNavDestinationSelected(menuItem, rootNavController)
                    true
                }
            }

        }
    }

    // POST CREATE CLICK HANDLER
    private fun handlePostMenuItemClick() {
        // TODO: CREATE A NEW SCREEN TO HANDLE POST
        Toast.makeText(requireContext(), "Custom Post action", Toast.LENGTH_SHORT).show()
        // imageVideoPicker.launch("")
    }

//    private fun switchToPostNavGraph() {
//        val postNavHostFragment = NavHostFragment.create(R.navigation.post_upload_nav_graph)
//        childFragmentManager.beginTransaction()
//            .replace(binding.rootNavHost.id, postNavHostFragment)
//            .addToBackStack(null)  // Adds to the backstack
//            .commit()
//
//        binding.bottomNavMenu.visibility = View.GONE
//        // Update the rootNavController to the new NavController
//        childFragmentManager.executePendingTransactions()
//        rootNavController = postNavHostFragment.navController
//    }

//    private fun handleBackStackChanged() {
//        val currentFragment = childFragmentManager.findFragmentById(binding.rootNavHost.id)
//        if (currentFragment is NavHostFragment) {
//            when (currentFragment.navController.currentDestination?.id) {
//                R.id.navigation_home,
//                R.id.navigation_search,
//                R.id.navigation_likes,
//                R.id.navigation_profile -> {
//                    binding.bottomNavMenu.visibility = View.VISIBLE
//                }
//                R.id.navigation_postUploadSelect,
//                R.id.navigation_postUploadPreview,
//                R.id.navigation_post -> {
//                    binding.bottomNavMenu.visibility = View.GONE
//                }
//                else -> {
//                    binding.bottomNavMenu.visibility = View.GONE
//                }
//            }
//        }
//    }
}