package com.meradost.ui.root.fragments

import android.net.Uri
import android.os.Bundle
import android.provider.OpenableColumns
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
import com.meradost.data.remote.utils.NetworkResponse
import com.meradost.databinding.FragmentPostBinding
import com.meradost.libs.dataStore.DataStoreManager
import com.meradost.libs.loadingScreen.LoadingScreenManager
import com.meradost.ui.utils.getDate
import com.meradost.viewModels.user.UserViewModel
import dagger.hilt.android.AndroidEntryPoint
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File
import java.io.FileOutputStream
import java.util.Date
import javax.inject.Inject

@AndroidEntryPoint
class PostFragment : Fragment() {
    private val TAG = this::class.java.simpleName

    // VIEW MODEL
    private val userViewModel: UserViewModel by viewModels()

    private lateinit var loadingScreenManager: LoadingScreenManager

    @Inject
    lateinit var dataStoreManager: DataStoreManager

    // VIEW BINDING
    private var _binding: FragmentPostBinding? = null
    private val binding get() = _binding!!

    private var uploadFile: File? = null

    private val pickMedia =
        registerForActivityResult(ActivityResultContracts.PickVisualMedia()) { imageUri ->
            if (imageUri != null) {
                binding.postImagePreview.setImageURI(imageUri)
                uploadFile = getFileFromUri(imageUri)
            }
        }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // INITIALIZE VIEW BINDING
        _binding = FragmentPostBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        loadingScreenManager = LoadingScreenManager(parentFragmentManager)
        setHasOptionsMenu(true)
        setupAppBar()

        // VIEWMODEL OBSERVERS
        userViewModel.postReelResults.observe(viewLifecycleOwner) {
            when (it) {
                is NetworkResponse.Loading -> {
                    loadingScreenManager.showLoadingScreen()
                }

                is NetworkResponse.Error -> {
                    loadingScreenManager.hideLoadingScreen()
                }

                is NetworkResponse.Success -> {
                    Toast.makeText(
                        requireContext(),
                        "Post Uploaded Successfully",
                        Toast.LENGTH_SHORT
                    ).show()
                    uploadFile = null
                    loadingScreenManager.hideLoadingScreen()
                    binding.postImagePreview.setImageResource(R.drawable.post_add_image_icon)
                    binding.postCaption.editText?.text?.clear()
                    binding.postDescription.editText?.text?.clear()
                }
            }
        }


        // CLICK LISTENERS
        binding.postImagePreview.setOnClickListener {
            pickMedia.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
        }

    }

    override fun onCreateOptionsMenu(menu: Menu, inflater: MenuInflater) {
        inflater.inflate(R.menu.post_screen_menu, menu)
        super.onCreateOptionsMenu(menu, inflater)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.menu_post_create -> {
                // HANDLE POST CREATE ACTION
                if (uploadFile != null) {
                    uploadReel(uploadFile!!)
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

    private fun uploadReel(imageFile: File) {
        val imagePart = MultipartBody.Part.createFormData(
            "image",
            imageFile.name,
            RequestBody.create("image/*".toMediaTypeOrNull(), imageFile)
        )

        val reelName = binding.postCaption.editText?.text?.trim().toString()
        val description = binding.postDescription.editText?.text?.trim().toString()
        val reelNamePart = reelName.toRequestBody("text/plain".toMediaTypeOrNull())
        val descriptionPart = description.toRequestBody("text/plain".toMediaTypeOrNull())
        val sharedOnSocialPart = true.toString().toRequestBody("text/plain".toMediaTypeOrNull())
        val datePart = getDate(Date()).toRequestBody("text/plain".toMediaTypeOrNull())
        val locationPart = "".toRequestBody("text/plain".toMediaTypeOrNull())
        val tagPeoplePart = 1.toString().toRequestBody("text/plain".toMediaTypeOrNull())
        val userId = dataStoreManager.getStringPreferenceKey(AppConstants.USER_ID_KEY).toString()
        val userIdPart = userId.toRequestBody("text/plain".toMediaTypeOrNull())
        userViewModel.postReel(
            image = imagePart,
            reelName = reelNamePart,
            date = datePart,
            description = descriptionPart,
            sharedOnSocial = sharedOnSocialPart,
            location = locationPart,
            tagPeople = tagPeoplePart,
            userId = userIdPart
        )
    }

}