package com.example.smartprinter.ui.printListFragment

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.activityViewModels
import com.example.smartprinter.R
import com.example.smartprinter.data.localData.PrintListData
import com.example.smartprinter.databinding.FragmentPrintListsBinding
import com.example.smartprinter.ui.viewModel.ScanViewModel

class PrintListsFragment : Fragment() {
    private lateinit var binding: FragmentPrintListsBinding
    private val viewModel: ScanViewModel by activityViewModels()
    private lateinit var adapters: PrintListAdapters


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentPrintListsBinding.inflate(layoutInflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        adapters= PrintListAdapters()
         viewModel.image.observe(viewLifecycleOwner){
             adapters.differ.submitList(it.toList() as List<PrintListData?>?)
         }
    }


}