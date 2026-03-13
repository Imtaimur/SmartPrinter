package com.example.smartprinter.ui.passportFragment

import android.app.AlertDialog
import android.graphics.Bitmap
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.smartprinter.R
import com.example.smartprinter.data.localData.PassportSize
import com.example.smartprinter.databinding.FragmentPassportBinding
import com.example.smartprinter.ui.viewModel.ScanViewModel
import com.example.smartprinter.utils.GlobalImagePicker
import java.io.File
import java.io.FileOutputStream

class PassportFragment : Fragment() {

    private lateinit var binding: FragmentPassportBinding
    private lateinit var adapter: PassportSizeAdapter
    private val viewModel: ScanViewModel by activityViewModels()
    private lateinit var imagePicker: GlobalImagePicker
    private var lastSelectedSize: PassportSize? = null

    private val cameraLauncher =
        registerForActivityResult(ActivityResultContracts.TakePicturePreview()) { bitmap ->
            bitmap?.let {
                val path = saveBitmap(it)
                viewModel.addImage(path)
                viewModel.selectImage(viewModel.image.value!!.last())
                val bundle =
                    Bundle().apply { putString("cropSize", lastSelectedSize?.label ?: "3x4") }
                findNavController().navigate(R.id.action_passportFragment_to_cropFragment, bundle)
            }
        }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentPassportBinding.inflate(layoutInflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        imagePicker = GlobalImagePicker(this)

        val list = listOf(
            PassportSize(getString(R.string._3x4), R.drawable._3x4),
            PassportSize(getString(R.string._5x3), R.drawable._5x3),
            PassportSize(getString(R.string._4x5), R.drawable._4x5),
            PassportSize(getString(R.string._6x4), R.drawable._6x4),
            PassportSize(getString(R.string._5x6), R.drawable._5x6),
            PassportSize(getString(R.string._7x8), R.drawable._7x8),
            PassportSize(getString(R.string._8x6), R.drawable._8x6)
        )

        adapter = PassportSizeAdapter(list) { size ->
            lastSelectedSize = size
            showImageOptionDialog(size)
        }

        binding.sizeRv.layoutManager = LinearLayoutManager(requireContext())
        binding.sizeRv.adapter = adapter
    }

    private fun showImageOptionDialog(size: PassportSize) {
        val options = arrayOf(
            getString(R.string.take_photo),
            getString(R.string.choose_from_gallery), getString(R.string.cancel)
        )
        AlertDialog.Builder(requireContext())
            .setTitle(getString(R.string.select_image_for, size.label))
            .setItems(options) { dialog, which ->
                when (which) {
                    0 -> openCamera()
                    1 -> imagePicker.openGallery {
                        viewModel.selectImage(viewModel.image.value!!.last())
                        val bundle = Bundle().apply { putString("cropSize", size.label) }
                        findNavController().navigate(
                            R.id.action_passportFragment_to_cropFragment,
                            bundle
                        )
                    }

                    2 -> dialog.dismiss()
                }
            }
            .show()
    }

    private fun openCamera() = cameraLauncher.launch(null)

    private fun saveBitmap(bitmap: Bitmap): String {
        val file = File(
            requireContext().externalMediaDirs.first(),
            "passport_${System.currentTimeMillis()}.jpg"
        )
        file.parentFile?.mkdirs()
        FileOutputStream(file).use { bitmap.compress(Bitmap.CompressFormat.JPEG, 100, it) }
        return file.absolutePath
    }
}