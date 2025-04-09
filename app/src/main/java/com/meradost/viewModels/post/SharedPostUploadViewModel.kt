package com.meradost.viewModels.post

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import java.util.UUID
import javax.inject.Inject

@HiltViewModel
class SharedPostUploadViewModel @Inject constructor() : ViewModel() {
    private val _uploadWorkRequestId = MutableLiveData<UUID?>()
    val uploadWorkRequestId: LiveData<UUID?> = _uploadWorkRequestId

    fun setUploadWorkRequestId(id: UUID?) {
        _uploadWorkRequestId.value = id
    }

}