package com.example.smartprinter.ui.onBoarding

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.smartprinter.R
import com.example.smartprinter.data.localData.FirstLaunchPrefs
import com.example.smartprinter.data.model.onBoardingModel
import com.example.smartprinter.databinding.FragmentOnBoardingBinding


class OnBoardingFragment : Fragment() {
    private lateinit var binding: FragmentOnBoardingBinding
    private lateinit var onBoardingAdapter: OnBoardingAdapter
    private lateinit var firstLaunchPrefs: FirstLaunchPrefs

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentOnBoardingBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        firstLaunchPrefs = FirstLaunchPrefs(requireContext())

        val obData = listOf(
            onBoardingModel(
                R.drawable.onboarding_one,
                "Print Via Wi-Fi",
                "Print wirelessly from anywhere on the same network."
            ),
            onBoardingModel(
                R.drawable.onboarding_one,
                "Easily Connect Printer",
                "Connect your printer in seconds with simple setup."
            ),
            onBoardingModel(
                R.drawable.onboard_third,
                "Print any document via Wi-fi",
                "Print PDFs, images, and files directly from your phone."
            )

        )
        onBoardingAdapter = OnBoardingAdapter(obData)
        binding.obviewPager.adapter = onBoardingAdapter
        binding.tabIndicator.attachTo(binding.obviewPager)
        binding.obviewPager.setPageTransformer { page, position ->
            page.alpha = 0.25f + (1 - kotlin.math.abs(position))
            page.scaleY = 0.85f + (1 - kotlin.math.abs(position)) * 0.15f
        }
        onBoardingAdapter.onNextClick = {
            val current = binding.obviewPager.currentItem
            if (current < obData.size - 1) {
                binding.obviewPager.setCurrentItem(current + 1, true)

            } else {
                navigateToHome()


            }


        }
        onBoardingAdapter.skipClick = {
            navigateToHome()


        }


    }

    fun navigateToHome() {
        findNavController().navigate(R.id.action_onBoardingFragment_to_homeFragment)
        firstLaunchPrefs.setFirstLaunch(false)


    }


}