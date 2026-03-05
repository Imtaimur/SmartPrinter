package com.example.smartprinter.ui.printDocsFragment

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.contract.ActivityResultContracts
import com.example.smartprinter.R
import com.example.smartprinter.databinding.FragmentPrintDocumentBinding

class PrintDocumentFragment : Fragment() {
    private lateinit var binding: FragmentPrintDocumentBinding
    val pickDocument = registerForActivityResult(ActivityResultContracts.GetContent()) {

            uri ->
        uri?.let {
            printDocument(uri)


        }


    }


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentPrintDocumentBinding.inflate(layoutInflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.selectPdf.setOnClickListener {
            // Launch file picker for PDFs
            pickDocument.launch("application/pdf")
        }


    }

    private fun printDocument(uri: android.net.Uri) {
        val printManager =
            requireContext().getSystemService(android.content.Context.PRINT_SERVICE) as android.print.PrintManager
        val jobName = "Print_Document_${System.currentTimeMillis()}"

        val adapter = object : android.print.PrintDocumentAdapter() {
            override fun onLayout(
                oldAttributes: android.print.PrintAttributes?,
                newAttributes: android.print.PrintAttributes?,
                cancellationSignal: android.os.CancellationSignal?,
                callback: LayoutResultCallback?,
                extras: Bundle?
            ) {
                val info = android.print.PrintDocumentInfo.Builder("SelectedDocument.pdf")
                    .setContentType(android.print.PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
                    .setPageCount(android.print.PrintDocumentInfo.PAGE_COUNT_UNKNOWN)
                    .build()
                callback?.onLayoutFinished(info, true)
            }

            override fun onWrite(
                pages: Array<out android.print.PageRange>?,
                destination: android.os.ParcelFileDescriptor?,
                cancellationSignal: android.os.CancellationSignal?,
                callback: WriteResultCallback?
            ) {
                try {
                    requireContext().contentResolver.openInputStream(uri)?.use { input ->
                        java.io.FileOutputStream(destination?.fileDescriptor).use { output ->
                            input.copyTo(output)
                        }
                    }
                    callback?.onWriteFinished(arrayOf(android.print.PageRange.ALL_PAGES))
                } catch (e: Exception) {
                    callback?.onWriteFailed(e.message)
                }
            }
        }

        printManager.print(jobName, adapter, null)
    }

}