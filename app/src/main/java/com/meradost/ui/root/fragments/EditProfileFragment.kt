package com.meradost.ui.root.fragments

import android.app.DatePickerDialog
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
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.navigation.ui.AppBarConfiguration
import androidx.navigation.ui.setupWithNavController
import com.meradost.BuildConfig
import com.meradost.R
import com.meradost.config.AppConstants
import com.meradost.data.remote.dto.common.UserResDto
import com.meradost.data.remote.dto.getUserDetails.GetUserDetailsResDto
import com.meradost.data.remote.utils.NetworkResponse
import com.meradost.databinding.FragmentEditProfileBinding
import com.meradost.libs.dataStore.DataStoreManager
import com.meradost.libs.dataValidation.DataValidationManager
import com.meradost.libs.imageLoader.ImageLoader
import com.meradost.libs.loadingScreen.LoadingScreenManager
import com.meradost.ui.utils.createInitialsDrawable
import com.meradost.ui.utils.hideKeyboard
import com.meradost.utils.createRequestBody
import com.meradost.viewModels.editProfile.EditProfileViewModel
import com.meradost.viewModels.user.UserViewModel
import dagger.hilt.android.AndroidEntryPoint
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.File
import java.io.FileOutputStream
import java.util.Calendar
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
    private val editProfileViewModel: EditProfileViewModel by viewModels()

    @Inject
    lateinit var imageLoader: ImageLoader

    @Inject
    lateinit var dataStoreManager: DataStoreManager

    @Inject
    lateinit var dataValidationManager: DataValidationManager

    private var userId: String? = null
    private var userName: String? = null
    private var uploadFile: File? = null
    private lateinit var loadingScreenManager: LoadingScreenManager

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
        loadingScreenManager = LoadingScreenManager(parentFragmentManager)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setHasOptionsMenu(true)
        setupGender()
        setupAppBar()
        // GET USER NAME FROM DATA STORE MANAGER
        userName = dataStoreManager.getStringPreferenceKey(AppConstants.USERNAME_KEY)
        userId = dataStoreManager.getStringPreferenceKey(AppConstants.USER_ID_KEY)

        // CURRENT USER DETAILS OBSERVER
        userViewModel.currentUserDetailsResult.observe(viewLifecycleOwner) {
            when (it) {
                is NetworkResponse.Error -> {
                    loadingScreenManager.hideLoadingScreen()
                }

                is NetworkResponse.Loading -> {
                    loadingScreenManager.showLoadingScreen()
                }

                is NetworkResponse.Success -> {
                    loadingScreenManager.hideLoadingScreen()
                    setCurrentUserDetails(it.data)
                }

                else -> {}
            }
        }

        // UPDATE USER OBSERVERS
        editProfileViewModel.userUpdateResult.observe(viewLifecycleOwner) {
            when (it) {
                is NetworkResponse.Error -> {
                    loadingScreenManager.hideLoadingScreen()
                    Toast.makeText(requireContext(), "Error Updating Profile", Toast.LENGTH_SHORT)
                        .show()
                    Log.d(TAG, "${it.error}")
                }

                is NetworkResponse.Loading -> {
                    loadingScreenManager.showLoadingScreen()
                }

                is NetworkResponse.Success -> {
                    loadingScreenManager.hideLoadingScreen()
                    // SHOW SUCCESS
                    Toast.makeText(
                        requireContext(),
                        "Profile Updated Successfully",
                        Toast.LENGTH_SHORT
                    ).show()
                    setupUserInfo(it.data)
                }

                is NetworkResponse.Reset -> {}
            }
        }

        // CLICK LISTENERS
        // PROFILE IMAGE PICKER
        binding.changeProfileImageBtn.setOnClickListener {
            pickMedia.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
        }
        // DATE PICKER
        binding.dateOfBirth.editText?.setOnClickListener {
            showDatePickerDialog()
        }

        // GET CURRENT USER DETAILS
        userViewModel.getCurrentUserDetails()


    }


    override fun onCreateOptionsMenu(menu: Menu, inflater: MenuInflater) {
        inflater.inflate(R.menu.edit_profile_menu, menu)
        super.onCreateOptionsMenu(menu, inflater)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.menu_update_profile -> {
                // HANDLE UPDATE PROFILE ACTION
                updateProfile(uploadFile)
                true
            }

            else -> super.onOptionsItemSelected(item)
        }
    }


    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    // SETUP GENDER DROPDOWN
    private fun setupGender() {
        // dynamic gender items
        val genderItems = listOf("Male", "Female", "Other")
        val adapter =
            ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, genderItems)
        binding.genderAutocomplete.setAdapter(adapter)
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

    // SETUP USER INFO AFTER UPDATE PROFILE
    private fun setupUserInfo(userInfo: UserResDto?) {
        userInfo?.let {
            // LOAD PROFILE IMAGE
            it.photo?.let { photo ->
                val imageUrl = "${BuildConfig.IMAGE_BASE_URL}images/${photo}"
                Log.d(TAG, "IMAGE_URL $imageUrl")
                imageLoader.loadImage(imageUrl, binding.profileImage)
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

    // SETUP USER DETAILS, PRELOAD THE DATA WITH RESPONSE
    private fun setCurrentUserDetails(userDetails: GetUserDetailsResDto?) {
        Log.d(TAG, "setCurrentUserDetails: $userDetails")
        userDetails?.let {
            // LOAD PROFILE IMAGE
            // SET USER IMAGE
            if (userDetails.photo.isNullOrEmpty()) {
                val initials = userDetails.username.first().uppercaseChar().toString()
                val initialsDrawable =
                    createInitialsDrawable(binding.profileImage.context, initials)
                Log.d(TAG, "setCurrentUserDetails: IF BLOCK ${userDetails.photo}")
                binding.profileImage.setImageDrawable(initialsDrawable)
            } else {
                val imageUrl = "${BuildConfig.IMAGE_BASE_URL}images/${userDetails.photo}"
                Log.d(TAG, "setCurrentUserDetails: ELSE BLOCK $imageUrl")
                imageLoader.loadImage(imageUrl, binding.profileImage)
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

    private fun updateProfile(imageFile: File?) {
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
        // GENDER
        val genderLayout = binding.gender
        val gender = genderLayout.editText?.text?.trim().toString()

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
            dataValidationManager.validateOptionalMobileNumber(
                mobile,
                "Mobile Required"
            ) { errMsg ->
                mobileLayout.error = errMsg
            }

        // IF ANY FIELD IS INVALID RETURN
        if (!isUserNameValid || !isFullNameValid || !isEmailValid || !isMobileValid) {
            return
        }

        // HIDE KEYBOARD IF OPEN
        requireContext().hideKeyboard(binding.root)

        val profilePhotoPart = imageFile?.let {
            MultipartBody.Part.createFormData(
                "photo",
                it.name,
                it.asRequestBody("image/*".toMediaTypeOrNull())
            )
        }

        val userIdPart = createRequestBody("id", userId)!!
        val userNamePart = createRequestBody("username", userName)!!
        val emailPart = createRequestBody("email", email)!!
        val fullNamePart = createRequestBody("fullName", fullName)!!
        val mobilePart = createRequestBody("mobile", mobile)!!


        // `PASSWORD` FIELD IS NOT USED
        editProfileViewModel.userUpdate(
            photo = profilePhotoPart,
            userDetails = mapOf(
                "username" to userNamePart,
                "email" to emailPart,
                "fullName" to fullNamePart,
                "mobileNumber" to mobilePart,
                "id" to userIdPart
            )
        )

    }

    private fun showDatePickerDialog() {
        val calendar = Calendar.getInstance()
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH)
        val day = calendar.get(Calendar.DAY_OF_MONTH)
        val datePickerDialog = DatePickerDialog(
            requireContext(),
            { _, selectedYear, selectedMonth, selectedDay ->
                val selectedDate =
                    "$selectedDay/${selectedMonth + 1}/$selectedYear"
                binding.dateOfBirth.editText?.setText(selectedDate)
            },
            year,
            month,
            day
        )
        datePickerDialog.show()
    }

}