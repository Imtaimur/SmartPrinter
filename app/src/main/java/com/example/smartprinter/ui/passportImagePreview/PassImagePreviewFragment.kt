package com.example.smartprinter.ui.passportImagePreview

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.navigation.fragment.findNavController
import com.example.smartprinter.R
import com.example.smartprinter.databinding.FragmentPassImagePreviewBinding

class PassImagePreviewFragment : Fragment() {
    private lateinit var binding: FragmentPassImagePreviewBinding
    private var bitmap: Bitmap? = null



    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding= FragmentPassImagePreviewBinding.inflate(layoutInflater,container,false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)


        val filePath = arguments?.getString("savedPagePath") ?: return
         bitmap = BitmapFactory.decodeFile(filePath)
        binding.previewImage.setImageBitmap(bitmap)

        binding.printButton.setOnClickListener {
            bitmap?.let { bmp ->
                printBitmap(bmp)
            }
        }

        binding.deleteButton.setOnClickListener {
            val file = java.io.File(filePath)
            if (file.exists()) file.delete()
            android.widget.Toast.makeText(requireContext(), "Deleted", android.widget.Toast.LENGTH_SHORT).show()
            findNavController().popBackStack() // go back
        }

    }


    private fun printBitmap(bitmap: Bitmap) {
        val printHelper = androidx.print.PrintHelper(requireContext())
        // Choose scale mode: FIT or FILL
        printHelper.scaleMode = androidx.print.PrintHelper.SCALE_MODE_FIT
        // Print with a name
        printHelper.printBitmap("Passport Page", bitmap)
    }

    }

