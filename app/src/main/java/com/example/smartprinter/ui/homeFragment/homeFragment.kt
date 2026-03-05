package com.example.smartprinter.ui.homeFragment

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.os.postDelayed
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.example.smartprinter.MainActivity
import com.example.smartprinter.R
import com.example.smartprinter.databinding.FragmentHomeBinding
import com.example.smartprinter.ui.viewModel.ScanViewModel
import com.google.android.material.snackbar.Snackbar
import java.io.File
import java.io.FileOutputStream
import java.util.logging.Handler

class homeFragment : Fragment() {
    private lateinit var binding: FragmentHomeBinding
    private val viewModel: ScanViewModel by activityViewModels()
    private val mainActivity: MainActivity
        get() = requireActivity() as MainActivity
    private val pickImages =
        registerForActivityResult(ActivityResultContracts.GetMultipleContents()) { uris: List<Uri> ->

            uris.forEach { uri ->
                val filePath = uri.path
                val file = filePath?.let { File(it) }

                if (file != null && file.exists()) {
                    viewModel.addImage(file.absolutePath)
                } else {
                    try {
                        val inputStream = requireContext().contentResolver.openInputStream(uri)
                        val newFile = File(
                            requireContext().externalMediaDirs.first(),
                            "img_${System.currentTimeMillis()}_${uris.indexOf(uri)}.jpg"
                        )
                        inputStream.use { input ->
                            FileOutputStream(newFile).use { output ->
                                input?.copyTo(output)
                            }
                        }
                        viewModel.addImage(newFile.absolutePath)
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
            }

            findNavController().navigate(R.id.action_homeFragment_to_printListsFragment)
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentHomeBinding.inflate(layoutInflater, container, false)
        return binding.root


    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        if (!mainActivity.permissions.allGranted()) {
            Toast.makeText(
                requireContext(),
                "Please grant all required permissions",
                Toast.LENGTH_SHORT
            ).show()
            mainActivity.requestPermissions()
        }

        binding.documentIcon.setOnClickListener {

            findNavController().navigate(R.id.action_homeFragment_to_printDocumentFragment)


        }


        binding.connectToPrinter.setOnClickListener {
            findNavController().navigate(R.id.action_homeFragment_to_printersFragment)
        }

        binding.imageIcon.setOnClickListener {

            pickImages.launch("image/*")


        }



        binding.scanIcon.setOnClickListener {

            if (!mainActivity.permissions.allGranted()) {
                Snackbar.make(requireView(), "Allow Camera Permission", Snackbar.LENGTH_SHORT)
                    .show()
                mainActivity.requestPermissions()
            } else {

                findNavController().navigate(R.id.action_homeFragment_to_scanFragment)


            }


        }


    }

    override fun onResume() {
        super.onResume()


//


    }
}