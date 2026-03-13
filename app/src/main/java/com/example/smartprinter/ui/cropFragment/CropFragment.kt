package com.example.smartprinter.ui.cropFragment

import android.graphics.Bitmap
import android.net.Uri
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.graphics.drawable.toBitmap
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.example.smartprinter.R
import com.example.smartprinter.databinding.FragmentCropBinding
import com.example.smartprinter.ui.viewModel.ScanViewModel

import java.io.File
import java.io.FileOutputStream

class CropFragment : Fragment() {

    private lateinit var binding: FragmentCropBinding
    private val viewModel: ScanViewModel by activityViewModels()
    private var aspectX = 3f
    private var aspectY = 4f

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentCropBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val cropSize = arguments?.getString("cropSize") ?: "3x4"

        when (cropSize) {
            "3x4" -> {
                aspectX = 3f; aspectY = 4f
            }

            "5x3" -> {
                aspectX = 5f; aspectY = 3f
            }

            "4x5" -> {
                aspectX = 4f; aspectY = 5f
            }

            "6x4" -> {
                aspectX = 6f; aspectY = 4f
            }

            "5x6" -> {
                aspectX = 5f; aspectY = 6f
            }

            "7x8" -> {
                aspectX = 7f; aspectY = 8f
            }

            "8x6" -> {
                aspectX = 8f; aspectY = 6f
            }
        }

        viewModel.selectedImage.value?.let {
            val file = File(it.path)
            binding.cropImageView.setImageUriAsync(Uri.fromFile(file))
        }

        binding.cropImageView.setFixedAspectRatio(true)
        binding.cropImageView.setAspectRatio(aspectX.toInt(), aspectY.toInt())

        binding.rotate.setOnClickListener {
            binding.cropImageView.rotateImage(90)
        }

        binding.flip.setOnClickListener {
            binding.cropImageView.flipImageHorizontally()
        }

        binding.printImages.setOnClickListener { cropAndSave() }
    }


    private fun cropAndSave() {
        val croppedBitmap = binding.cropImageView.croppedImage ?: return

        val file = File(
            requireContext().externalMediaDirs.first(),
            "cropped_${System.currentTimeMillis()}.jpg"
        )
        FileOutputStream(file).use { croppedBitmap.compress(Bitmap.CompressFormat.JPEG, 100, it) }

        viewModel.updateSelectedImage(file.absolutePath)

        // Pass the cropSize to the next fragment
        val cropSize = arguments?.getString("cropSize") ?: "3x4"
        val bundle = Bundle().apply { putString("cropSize", cropSize) }

        findNavController().navigate(
            R.id.action_cropFragment_to_passportPhotosFragment,
            bundle
        )
    }
}