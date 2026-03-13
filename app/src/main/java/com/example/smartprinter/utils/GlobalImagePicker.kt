package com.example.smartprinter.utils

import android.net.Uri
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.example.smartprinter.ui.viewModel.ScanViewModel
import java.io.File
import java.io.FileOutputStream

class GlobalImagePicker(
    private val fragment: Fragment
) {

    private val viewModel: ScanViewModel by fragment.activityViewModels()

    private var navAfterPick: (() -> Unit)? = null

    val pickImagesLauncher: ActivityResultLauncher<String> =
        fragment.registerForActivityResult(ActivityResultContracts.GetMultipleContents()) { uris: List<Uri> ->

            if (uris.isEmpty()) {
                return@registerForActivityResult
            }
            uris.forEach { uri ->
                val path = copyUriToFile(uri)
                path?.let { viewModel.addImage(it) }
            }

            // Navigate if callback set
            navAfterPick?.invoke()
        }

    // Open gallery and set navigation callback
    fun openGallery(navigateAfterPick: (() -> Unit)? = null) {
        navAfterPick = navigateAfterPick
        pickImagesLauncher.launch("image/*")
    }

    private fun copyUriToFile(uri: Uri): String? {
        return try {
            val context = fragment.requireContext()
            val inputStream = context.contentResolver.openInputStream(uri)

            val file = File(
                context.externalMediaDirs.first(),
                "img_${System.currentTimeMillis()}.jpg"
            )
            file.parentFile?.mkdirs()

            inputStream.use { input ->
                FileOutputStream(file).use { output ->
                    input?.copyTo(output)
                }
            }
            file.absolutePath
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}