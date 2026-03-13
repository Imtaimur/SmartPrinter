package com.example.smartprinter.ui.homeFragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.example.smartprinter.MainActivity
import com.example.smartprinter.R
import com.example.smartprinter.ads.AdManager
import com.example.smartprinter.ads.NativeAdType
import com.example.smartprinter.databinding.FragmentHomeBinding
import com.example.smartprinter.utils.GlobalImagePicker
import com.google.android.material.snackbar.Snackbar

class homeFragment : Fragment() {
    private lateinit var binding: FragmentHomeBinding
    private val mainActivity: MainActivity
        get() = requireActivity() as MainActivity
    private lateinit var imagePicker: GlobalImagePicker

    private var isAdLoaded = false

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Prevent double loading by checking a flag and the container
        if (!isAdLoaded && binding.nativeAdContainer.childCount == 0) {
            loadBanner()
            AdManager.showNativeAd(binding.nativeAdContainer, NativeAdType.MEDIUM)
            isAdLoaded = true
        }

        imagePicker = GlobalImagePicker(this)

        if (!mainActivity.permissions.allGranted()) {
            Toast.makeText(
                requireContext(),
                "Please grant all required permissions",
                Toast.LENGTH_SHORT
            ).show()
            mainActivity.requestPermissions()
        }

        binding.quizIcon.setOnClickListener {
            findNavController().navigate(R.id.action_homeFragment_to_quizFragment)
        }

        binding.passportIcon.setOnClickListener {
            findNavController().navigate(R.id.action_homeFragment_to_passportFragment)
        }

        binding.documentIcon.setOnClickListener {
            findNavController().navigate(R.id.action_homeFragment_to_printDocumentFragment)
        }

        binding.connectToPrinter.setOnClickListener {
            findNavController().navigate(R.id.action_homeFragment_to_printersFragment)
        }

        binding.imageIcon.setOnClickListener {
            imagePicker.openGallery {
                findNavController().navigate(R.id.action_homeFragment_to_printListsFragment)
            }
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

    private fun loadBanner() {
        // Only load if not already loaded or if it's the first time
        AdManager.loadBannerAd(binding.bannerAd)
    }
}
