package com.example.smartprinter.ui.editImage

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Matrix
import android.graphics.Paint
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.SeekBar
import androidx.activity.addCallback
import androidx.core.graphics.drawable.toBitmap
import androidx.core.graphics.createBitmap
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.example.smartprinter.R
import com.example.smartprinter.databinding.FragmentImageEditingBinding
import com.example.smartprinter.ui.viewModel.ScanViewModel
import java.io.File
import java.io.FileOutputStream

class ImageEditingFragment : Fragment() {

    private lateinit var binding: FragmentImageEditingBinding
    private val viewModel: ScanViewModel by activityViewModels()

    private var currentRotation = 0f
    private var flipHorizontal = false
    private var flipVertical = false
    private var brightness = 1f

    private var originalBitmap: Bitmap? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentImageEditingBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)


        viewModel.selectedImage.observe(viewLifecycleOwner) { image ->
            image?.let { img ->
                val file = File(img.path)
                if (file.exists()) {
                    originalBitmap = BitmapFactory.decodeFile(file.absolutePath)
                    binding.editingImage.setImageBitmap(originalBitmap)
                } else {
                    binding.editingImage.setImageResource(R.mipmap.ic_launcher)
                }

                currentRotation = 0f
                flipHorizontal = false
                flipVertical = false
                brightness = 1f
            }
        }

        binding.rotate.setOnClickListener {
            currentRotation += 90f
            applyTransformations()
        }

        binding.flipImage.setOnClickListener {
            flipHorizontal = !flipHorizontal
            applyTransformations()
        }

        binding.brightness.setOnClickListener {
            binding.brightnessSeekbar.visibility =
                if (binding.brightnessSeekbar.visibility == View.GONE) View.VISIBLE else View.GONE
        }

        binding.brightnessSeekbar.max = 200
        binding.brightnessSeekbar.progress = 100
        binding.brightnessSeekbar.setOnSeekBarChangeListener(object :
            SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                brightness = progress / 100f
                applyTransformations()
            }

            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })


        binding.saveButtons.setOnClickListener {
            saveEditedImage()?.let { file ->
                viewModel.updateSelectedImage(file.absolutePath)
                findNavController().popBackStack()
            }
        }

        requireActivity().onBackPressedDispatcher.addCallback(viewLifecycleOwner) {
            showDiscardDialog()
        }
    }


    private fun applyTransformations() {
        val bitmap = originalBitmap ?: return

        val matrix = Matrix()

        val sx = if (flipHorizontal) -1f else 1f
        val sy = if (flipVertical) -1f else 1f
        matrix.postScale(sx, sy, bitmap.width / 2f, bitmap.height / 2f)

        matrix.postRotate(currentRotation, bitmap.width / 2f, bitmap.height / 2f)

        val transformedBitmap = Bitmap.createBitmap(
            bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true
        )

        val colorMatrix = ColorMatrix().apply {
            setScale(brightness, brightness, brightness, 1f)
        }
        val paint = Paint().apply {
            colorFilter = ColorMatrixColorFilter(colorMatrix)
        }

        val finalBitmap = createBitmap(transformedBitmap.width, transformedBitmap.height)
        val canvas = Canvas(finalBitmap)
        canvas.drawBitmap(transformedBitmap, 0f, 0f, paint)

        binding.editingImage.setImageBitmap(finalBitmap)
    }

    private fun saveEditedImage(): File? {
        val drawable = binding.editingImage.drawable ?: return null
        val bitmap = drawable.toBitmap()
        val fileName = "edited_${System.currentTimeMillis()}.jpg"
        val file = File(requireContext().externalMediaDirs.first(), fileName)

        return try {
            FileOutputStream(file).use { out ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, 100, out)
            }
            file
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }


    }

    private fun showDiscardDialog() {
        androidx.appcompat.app.AlertDialog.Builder(requireContext())
            .setTitle("Discard Changes?")
            .setMessage("Are you sure you want to leave? All changes will be lost.")
            .setPositiveButton("Yes") { dialog, _ ->
                dialog.dismiss()
                clearAllChanges()


                findNavController().popBackStack()


            }
            .setNegativeButton("No") { dialog, _ ->
                dialog.dismiss()
            }
            .setCancelable(false)
            .show()
    }

    private fun clearAllChanges() {
        currentRotation = 0f
        flipHorizontal = false
        flipVertical = false
        brightness = 1f
        binding.brightnessSeekbar.progress = 100
        binding.brightnessSeekbar.visibility = View.GONE
        originalBitmap = null
        binding.editingImage.setImageResource(R.mipmap.ic_launcher)
    }

}