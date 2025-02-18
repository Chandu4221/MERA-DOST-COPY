package com.meradost.ui.root.adapters.postUploadPreviewAdapter

import android.net.Uri
import com.meradost.ui.utils.diffUtil.Identifiable
import java.util.UUID

data class PostUploadItem(
    val uri: Uri,
    val mediaType: MediaType,
    override val id: String = UUID.randomUUID().toString()
) : Identifiable

enum class MediaType {
    IMAGE, VIDEO
}