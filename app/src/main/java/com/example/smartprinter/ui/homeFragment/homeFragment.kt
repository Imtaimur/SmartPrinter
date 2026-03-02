package com.example.smartprinter.ui.homeFragment

import android.os.Bundle
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.os.postDelayed
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.smartprinter.MainActivity
import com.example.smartprinter.R
import com.example.smartprinter.databinding.FragmentHomeBinding
import com.google.android.material.snackbar.Snackbar
import java.util.logging.Handler

class homeFragment : Fragment() {
    private lateinit var binding: FragmentHomeBinding
    private val mainActivity: MainActivity
        get() = requireActivity() as MainActivity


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


        binding.connectToPrinter.setOnClickListener {
            findNavController().navigate(R.id.action_homeFragment_to_printersFragment)
        }



        binding.scanIcon.setOnClickListener {

            if (!mainActivity.permissions.allGranted()){
                Snackbar.make(requireView(),"Allow Camera Permission", Snackbar.LENGTH_SHORT).show()
                mainActivity.requestPermissions()
            }

            else{

                findNavController().navigate(R.id.action_homeFragment_to_scanFragment)


            }


        }


    }

    override fun onResume() {
        super.onResume()




//


}
}