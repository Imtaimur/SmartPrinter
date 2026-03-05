package com.example.smartprinter.ui.scan

import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.core.content.ContextCompat
import androidx.fragment.app.activityViewModels
import androidx.navigation.NavOptions
import androidx.navigation.fragment.findNavController
import com.example.smartprinter.R
import com.example.smartprinter.databinding.FragmentScanBinding
import com.example.smartprinter.ui.viewModel.ScanViewModel
import java.io.File

class ScanFragment : Fragment() {
    private lateinit var binding: FragmentScanBinding
    private var imageCapture: ImageCapture? = null
    private val viewModel: ScanViewModel by activityViewModels()


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentScanBinding.inflate(layoutInflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        startCamera()
        binding.captureImage.setOnClickListener {
            captureImage()


        }
        binding.previewView.setOnClickListener {

            goToPrintList()

        }
        binding.doneBtn.setOnClickListener {
            goToPrintList()

        }

    }

    private fun startCamera() {
        val cameraProviderFuture = ProcessCameraProvider.getInstance(requireContext())
        cameraProviderFuture.addListener({
            val cameraProvider = cameraProviderFuture.get()

            val preview = Preview.Builder().build().also {
                it.setSurfaceProvider(binding.previewView.surfaceProvider)
            }

            imageCapture = ImageCapture.Builder().build()

            val cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA

            try {
                cameraProvider.unbindAll()
                cameraProvider.bindToLifecycle(this, cameraSelector, preview, imageCapture)
            } catch (e: Exception) {
                Log.e("Camera", "Use case binding failed", e)
            }

        }, ContextCompat.getMainExecutor(requireContext()))
    }

    fun captureImage() {
        val imageCapture = imageCapture ?: return

        val fileName = "scan_${System.currentTimeMillis()}.jpg"


        val file = File(requireContext().externalMediaDirs.first(), fileName)


        val outputOptions = ImageCapture.OutputFileOptions.Builder(file).build()
        imageCapture?.takePicture(
            outputOptions,
            ContextCompat.getMainExecutor(requireContext()),
            object : ImageCapture.OnImageSavedCallback {
                override fun onImageSaved(outputFileResults: ImageCapture.OutputFileResults) {
                    Log.d("Camera", "Image saved successfully: ${file.absolutePath}")

                    viewModel.addImage(file.absolutePath)

                    binding.imagePreview.setImageURI(
                        android.net.Uri.fromFile(file)
                    )
                    binding.imagePreview.visibility = View.VISIBLE
                    binding.doneBtn.visibility = View.VISIBLE
                }

                override fun onError(exception: ImageCaptureException) {
                    Log.e("Camera", "Image capture failed", exception)
                }


            }
        )


    }

    fun goToPrintList() {
        val navOptions = NavOptions.Builder()
            .setPopUpTo(R.id.scanFragment, true)
            .build()

        findNavController().navigate(
            R.id.action_scanFragment_to_printListsFragment,
            null,
            navOptions
        )
    }


}