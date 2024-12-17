package com.meradost.ui.root.fragments

import android.net.Uri
import android.os.Bundle
import android.provider.OpenableColumns
import android.util.Log
import android.view.LayoutInflater
import android.view.Menu
import android.view.MenuInflater
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.navigation.ui.AppBarConfiguration
import androidx.navigation.ui.setupWithNavController
import com.meradost.R
import com.meradost.config.AppConstants
import com.meradost.data.remote.dto.common.UserResDto
import com.meradost.data.remote.utils.NetworkResponse
import com.meradost.databinding.FragmentEditProfileBinding
import com.meradost.libs.dataStore.DataStoreManager
import com.meradost.libs.dataValidation.DataValidationManager
import com.meradost.libs.imageLoader.ImageLoader
import com.meradost.ui.utils.hideKeyboard
import com.meradost.viewModels.user.UserViewModel
import dagger.hilt.android.AndroidEntryPoint
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File
import java.io.FileOutputStream
import javax.inject.Inject

@AndroidEntryPoint
class EditProfileFragment : Fragment() {
    // TAG
    private val TAG = this::class.java.simpleName

    // VIEW BINDING
    private var _binding: FragmentEditProfileBinding? = null
    private val binding get() = _binding!!

    // USER VIEW MODEL
    private val userViewModel: UserViewModel by viewModels()

    @Inject
    lateinit var imageLoader: ImageLoader

    @Inject
    lateinit var dataStoreManager: DataStoreManager

    @Inject
    lateinit var dataValidationManager: DataValidationManager

    private var userName: String? = null
    private var uploadFile: File? = null

    private val pickMedia =
        registerForActivityResult(ActivityResultContracts.PickVisualMedia()) { imageUri ->
            if (imageUri != null) {
                binding.profileImage.setImageURI(imageUri)
                uploadFile = getFileFromUri(imageUri)
            }
        }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = FragmentEditProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setHasOptionsMenu(true)
        setupAppBar()
        // GET USER NAME FROM DATA STORE MANAGER
        userName = dataStoreManager.getStringPreferenceKey(AppConstants.USERNAME_KEY)
        // VIEW MODEL OBSERVERS
        userViewModel.userDetailsResult.observe(viewLifecycleOwner) {
            when (it) {
                is NetworkResponse.Error -> {
                    // SHOW ERROR
                }

                is NetworkResponse.Loading -> {
                    // SHOW LOADING
                }

                is NetworkResponse.Success -> {
                    setupUserInfo(it.data)
                }
            }
        }
        // UPDATE USER OBSERVERS
        userViewModel.userUpdateResult.observe(viewLifecycleOwner) {
            when (it) {
                is NetworkResponse.Error -> {
                    Log.d(TAG, "UPDATE RESULT ${it.error}")
                    Toast.makeText(requireContext(), "Error Updating Profile", Toast.LENGTH_SHORT)
                        .show()
                }

                is NetworkResponse.Loading -> {}
                is NetworkResponse.Success -> {
                    // SHOW SUCCESS
                    Toast.makeText(
                        requireContext(),
                        "Profile Updated Successfully",
                        Toast.LENGTH_SHORT
                    ).show()
                    setupUserInfo(it.data)
                }
            }
        }
        //  CALL USER DETAILS API
        userName?.let {
            userViewModel.userDetails(it)
        }
        // CLICK LISTENERS
        binding.changeProfileImageBtn.setOnClickListener {
            pickMedia.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
        }
    }

    override fun onCreateOptionsMenu(menu: Menu, inflater: MenuInflater) {
        inflater.inflate(R.menu.edit_profile_menu, menu)
        super.onCreateOptionsMenu(menu, inflater)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.menu_update_profile -> {
                // HANDLE UPDATE PROFILE ACTION
                if (uploadFile == null) {
                    Toast.makeText(
                        requireContext(),
                        "Please select Profile image",
                        Toast.LENGTH_SHORT
                    ).show()
                    return false
                }
                uploadFile?.let {
                    updateProfile(it)
                }
                true
            }

            else -> super.onOptionsItemSelected(item)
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

    private fun setupUserInfo(userInfo: UserResDto?) {
        userInfo?.let {
            // LOAD PROFILE IMAGE
            it.photo?.let { photo ->
                imageLoader.loadImage(photo, binding.profileImage)
            }
            // LOAD FULL NAME
            binding.fullName.editText?.setText(it.fullName)
            // LOAD USERNAME
            binding.username.editText?.setText(it.username)
            // LOAD MOBILE
            binding.mobile.editText?.setText(it.mobile)
            // LOAD EMAIL
            binding.email.editText?.setText(it.email)

            //=== LOAD DETAILS INTO TEXT VIEWS ===
            // LOAD USERNAME
            binding.usernameTv.text = it.username
            // LOAD FULL NAME
            binding.fullNameTv.text = it.fullName
            // LOAD EMAIL
            binding.emailTv.text = it.email
            // LOAD MOBILE NUMBER
            binding.mobileTv.text = it.mobile

        }
    }

    private fun getFileFromUri(uri: Uri): File? {
        val fileName = getFileName(uri)
        val file = File(requireContext().cacheDir, fileName)
        val inputStream = requireContext().contentResolver.openInputStream(uri) ?: return null
        val outputStream = FileOutputStream(file)
        inputStream.use { input ->
            outputStream.use { output ->
                input.copyTo(output)
            }
        }
        return file
    }

    private fun getFileName(uri: Uri): String {
        var name = "unknown"
        val cursor = requireContext().contentResolver.query(
            uri,
            null,
            null,
            null,
            null
        )
        cursor?.use {
            if (it.moveToFirst()) {
                val columnIndex = it.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (columnIndex >= 0) {
                    name = it.getString(columnIndex)
                }
            }
        }
        return name
    }

    private fun updateProfile(imageFile: File) {
        // USERNAME
        val userNameLayout = binding.username
        val userName = userNameLayout.editText?.text?.trim().toString()
        // FULL NAME
        val fullNameLayout = binding.fullName
        val fullName = binding.fullName.editText?.text?.trim().toString()
        // EMAIL
        val emailLayout = binding.email
        val email = emailLayout.editText?.text?.trim().toString()
        // MOBILE
        val mobileLayout = binding.mobile
        val mobile = mobileLayout.editText?.text?.trim().toString()
        // PASSWORD
        val passwordLayout = binding.password
        val password = passwordLayout.editText?.text?.trim().toString()

        // VALIDATE USERNAME
        val isUserNameValid =
            dataValidationManager.validateNotEmpty(userName, "Username Required") { errMsg ->
                userNameLayout.error = errMsg
            }
        // VALIDATE FULL NAME
        val isFullNameValid =
            dataValidationManager.validateNotEmpty(fullName, "Full Name Required") { errMsg ->
                fullNameLayout.error = errMsg
            }
        // VALIDATE EMAIL
        val isEmailValid =
            dataValidationManager.validateEmail(email, "Email Required") { errMsg ->
                emailLayout.error = errMsg
            }
        // VALIDATE MOBILE
        val isMobileValid =
            dataValidationManager.validateMobileNumber(mobile, "Mobile Required") { errMsg ->
                mobileLayout.error = errMsg
            }

        // VALIDATE PASSWORD
        val isPasswordValid =
            dataValidationManager.validateNotEmpty(password, "Password Required") { errMsg ->
                passwordLayout.error = errMsg
            }


        // IF ANY FIELD IS INVALID RETURN
        if (!isUserNameValid || !isFullNameValid || !isEmailValid || !isMobileValid || !isPasswordValid) {
            return
        }

        // HIDE KEYBOARD IF OPEN
        requireContext().hideKeyboard(binding.root)

        val profilePhotoPart = MultipartBody.Part.createFormData(
            "photo",
            imageFile.name,
            RequestBody.create("image/*".toMediaTypeOrNull(), imageFile)
        )
        val userNamePart = userName.toRequestBody("text/plain".toMediaTypeOrNull())
        val fullNamePart = fullName.toRequestBody("text/plain".toMediaTypeOrNull())
        val emailPart = email.toRequestBody("text/plain".toMediaTypeOrNull())
        val mobilePart = mobile.toRequestBody("text/plain".toMediaTypeOrNull())
        val passwordPart = password.toRequestBody("text/plain".toMediaTypeOrNull())

        userViewModel.userUpdate(
            username = userNamePart,
            fullName = fullNamePart,
            photo = profilePhotoPart,
            password = passwordPart,
            mobile = mobilePart,
            email = emailPart
        )
    }

}