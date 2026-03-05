package com.example.smartprinter.ui.editImage

import android.R.attr.progress
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Matrix
import android.graphics.Paint
import android.net.Uri
import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.SeekBar
import androidx.core.graphics.drawable.toBitmap
import androidx.fragment.app.activityViewModels
import com.example.smartprinter.R
import com.example.smartprinter.databinding.FragmentImageEditingBinding
import com.example.smartprinter.ui.viewModel.ScanViewModel
import java.io.File
import java.io.FileOutputStream
import androidx.core.graphics.createBitmap

class ImageEditingFragment : Fragment() {

    private lateinit var binding: FragmentImageEditingBinding
    private val viewModel: ScanViewModel by activityViewModels()

    private var currentRotation = 0f
    private var flipHorizontal = false
    private var flipVertical = false
    private var brightness = 1f

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentImageEditingBinding.inflate(layoutInflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel.selectedImage.observe(viewLifecycleOwner) { image ->
            image?.let { img ->
                val file = File(img.path)
                if (file.exists()) {
                    val bitmap = BitmapFactory.decodeFile(file.absolutePath)
                    Log.d("ImageEditingFragment", "File found: ${img.path}")

                    binding.editingImage.setImageBitmap(bitmap)
                } else {
                    binding.editingImage.setImageResource(R.mipmap.ic_launcher)
                    Log.d("ImageEditingFragment", "File not found: ${img.path}")
                }

                currentRotation = 0f
                flipHorizontal = false
                flipVertical = false
                brightness = 1f
            }
        }

        binding.saveButtons.setOnClickListener {
            val editedFile = saveEditedImage()
            editedFile?.let {
                viewModel.updateSelectedImage(it.absolutePath)
                requireActivity().onBackPressed()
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

            if (binding.brightnessSeekbar.visibility == View.GONE) {
                binding.brightnessSeekbar.visibility = View.VISIBLE
            } else {
                binding.brightnessSeekbar.visibility = View.GONE
            }

        }
        binding.brightnessSeekbar.setOnSeekBarChangeListener(object :
            SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(
                seekBar: SeekBar?,
                progress: Int,
                fromUser: Boolean
            ) {

            }

            override fun onStartTrackingTouch(seekBar: SeekBar?) {
                brightness = progress / 100f
                applyTransformations()
            }

            override fun onStopTrackingTouch(seekBar: SeekBar?) {

            }


        })


    }

    // Apply rotate, flip, brightness on the ImageView
    private fun applyTransformations() {
        val drawable = binding.editingImage.drawable ?: return
        val bitmap = drawable.toBitmap()
        val matrix = Matrix()

        // Flip
        val sx = if (flipHorizontal) -1f else 1f
        val sy = if (flipVertical) -1f else 1f
        matrix.postScale(sx, sy, bitmap.width / 2f, bitmap.height / 2f)

        // Rotate
        matrix.postRotate(currentRotation, bitmap.width / 2f, bitmap.height / 2f)

        val transformedBitmap =
            Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)

        // Apply brightness
        val colorMatrix = ColorMatrix()
        colorMatrix.setScale(brightness, brightness, brightness, 1f)
        val paint = Paint()
        paint.colorFilter = ColorMatrixColorFilter(colorMatrix)

        val finalBitmap = createBitmap(transformedBitmap.width, transformedBitmap.height)
        val canvas = Canvas(finalBitmap)
        canvas.drawBitmap(transformedBitmap, 0f, 0f, paint)

        binding.editingImage.setImageBitmap(finalBitmap)
    }


    fun saveEditedImage(): File? {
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
}