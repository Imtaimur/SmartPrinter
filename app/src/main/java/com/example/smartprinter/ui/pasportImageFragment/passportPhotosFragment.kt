package com.example.smartprinter.ui.pasportImageFragment

import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.SeekBar
import androidx.core.graphics.createBitmap
import androidx.core.graphics.scale
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.example.smartprinter.R
import com.example.smartprinter.databinding.FragmentPassportPhotosBinding
import com.example.smartprinter.ui.viewModel.ScanViewModel

class passportPhotosFragment : Fragment() {

    private lateinit var binding: FragmentPassportPhotosBinding
    private val viewModel: ScanViewModel by activityViewModels()

    private var originalBitmap: android.graphics.Bitmap? = null

    private var maxRows = 3
    private var maxCols = 4

    private var borderFraction: Float = 0.05f
    private var imageScaleFraction: Float = 1.0f

    private var userInteracted = false

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentPassportPhotosBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val cropSize = arguments?.getString("cropSize") ?: "3x4"
        val parts = cropSize.split("x")
        if (parts.size == 2) {
            maxRows = parts[0].toIntOrNull() ?: maxRows
            maxCols = parts[1].toIntOrNull() ?: maxCols
        }

        // Observe selected image
        viewModel.selectedImage.observe(viewLifecycleOwner) { path ->
            path?.let {
                originalBitmap = BitmapFactory.decodeFile(it.path)
                drawPage()
            }
        }
        binding.saveButtons.setOnClickListener {
            val bmp =
                (binding.pagePreview.drawable as? android.graphics.drawable.BitmapDrawable)?.bitmap
            if (bmp == null) return@setOnClickListener

            // Show confirmation dialog
            androidx.appcompat.app.AlertDialog.Builder(requireContext())
                .setTitle("Save Page")
                .setMessage("Do you want to save this page?")
                .setPositiveButton("Save") { dialog, _ ->
                    // Save bitmap
                    val filePath = saveBitmapToInternalStorage(bmp)
                    dialog.dismiss()

                    // Navigate to Preview Fragment with saved file path
                    val bundle = Bundle()
                    bundle.putString("savedPagePath", filePath)
                    findNavController().navigate(
                        R.id.action_passportPhotosFragment_to_passImagePreviewFragment,
                        bundle
                    )
                }
                .setNegativeButton("Cancel") { dialog, _ -> dialog.dismiss() }
                .show()
        }

        // Size SeekBar
        binding.sizeSeekBar.max = 100
        binding.sizeSeekBar.progress = 100
        binding.sizeSeekBar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                if (fromUser) userInteracted = true
                imageScaleFraction = (progress / 100f).coerceAtLeast(0.1f)
                drawPage()
            }

            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })

        // Border SeekBar
        binding.borderSeekBar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                if (fromUser) userInteracted = true
                borderFraction = (progress.coerceAtMost(50)) / 100f
                drawPage()
            }

            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })
    }

    private fun drawPage() {
        val bmp = originalBitmap ?: return

        val pageWidth = 1200
        val pageHeight = 1800
        val resultBitmap = createBitmap(pageWidth, pageHeight)
        val canvas = Canvas(resultBitmap)

        val ratio = bmp.width.toFloat() / bmp.height

        // Max number of images based on selected crop
        val maxCols = this.maxCols
        val maxRows = this.maxRows

        // Base cell size if full grid is used
        val baseCellWidth = pageWidth / maxCols
        val baseCellHeight = pageHeight / maxRows

        // Apply border fraction
        val spacingX = (baseCellWidth * borderFraction).toInt()
        val spacingY = (baseCellHeight * borderFraction).toInt()

        // Calculate scaled image size based on SeekBar
        // imageScaleFraction = 1f → full grid
        // imageScaleFraction < 1 → bigger images → fewer rows/cols
        val targetWidth = ((baseCellWidth - spacingX) / imageScaleFraction).toInt()
        val targetHeight = ((baseCellHeight - spacingY) / imageScaleFraction).toInt()

        // Preserve aspect ratio
        val finalWidth: Int
        val finalHeight: Int
        if (targetWidth / targetHeight.toFloat() > ratio) {
            finalHeight = targetHeight
            finalWidth = (finalHeight * ratio).toInt()
        } else {
            finalWidth = targetWidth
            finalHeight = (finalWidth / ratio).toInt()
        }

        // Compute how many rows/cols fit dynamically
        val currentCols = (pageWidth / (finalWidth + spacingX)).coerceAtLeast(1)
        val currentRows = (pageHeight / (finalHeight + spacingY)).coerceAtLeast(1)

        for (r in 0 until currentRows) {
            for (c in 0 until currentCols) {
                val x = c * (finalWidth + spacingX) + spacingX / 2
                val y = r * (finalHeight + spacingY) + spacingY / 2
                canvas.drawBitmap(
                    bmp.scale(finalWidth, finalHeight),
                    x.toFloat(),
                    y.toFloat(),
                    null
                )
            }
        }

        binding.pagePreview.setImageBitmap(resultBitmap)
    }

    private fun saveBitmapToInternalStorage(bitmap: android.graphics.Bitmap): String {
        val filename = "passport_page_${System.currentTimeMillis()}.png"
        val file = java.io.File(requireContext().filesDir, filename)
        val fos = java.io.FileOutputStream(file)
        bitmap.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, fos)
        fos.flush()
        fos.close()
        return file.absolutePath
    }

}