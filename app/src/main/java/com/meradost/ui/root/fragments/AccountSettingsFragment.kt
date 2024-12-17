package com.meradost.ui.root.fragments

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.navigation.ui.AppBarConfiguration
import androidx.navigation.ui.setupWithNavController
import com.meradost.databinding.FragmentAccountSettingsBinding
import com.meradost.libs.dataStore.DataStoreManager
import com.meradost.ui.MainActivity
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class AccountSettingsFragment : Fragment() {

    // TAG
    private val TAG = this::class.java.simpleName

    // VIEW BINDING
    private var _binding: FragmentAccountSettingsBinding? = null
    private val binding get() = _binding!!

    @Inject
    lateinit var dataStoreManager: DataStoreManager

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = FragmentAccountSettingsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupAppBar()

        // CLICK LISTENERS
        binding.logoutBtn.setOnClickListener {
            showLogoutConfirmationDialog()
        }
        binding.editProfileBtn.setOnClickListener {
            findNavController().navigate(AccountSettingsFragmentDirections.actionNavigationAccountSettingsToNavigationEditProfile())
        }
    }


    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    // SET UP APP BAR
    private fun setupAppBar() {
        (activity as? AppCompatActivity)?.setSupportActionBar(binding.toolbar)
        // Set up the toolbar
        val navController = findNavController()
        (activity as AppCompatActivity).setSupportActionBar(binding.toolbar)
        val appBarConfiguration = AppBarConfiguration(navController.graph)
        binding.toolbar.setupWithNavController(navController, appBarConfiguration)
    }

    private fun logout() {
        lifecycleScope.launch {
            dataStoreManager.clearPreferences()
            val intent = Intent(requireContext(), MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            }
            requireContext().startActivity(intent)
            requireActivity().finish()
        }
    }

    private fun showLogoutConfirmationDialog() {
        AlertDialog.Builder(requireContext())
            .setTitle("Confirm Logout")
            .setMessage("Are you sure you want to logout?")
            .setPositiveButton("Yes") { dialog, which ->
                logout() // Call the logout function if the user confirms
            }
            .setNegativeButton("No") { dialog, which ->
                dialog.dismiss() // Dismiss the dialog if the user cancels
            }
            .create()
            .show()
    }


}