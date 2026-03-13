package com.example.smartprinter.ui.printListFragment

import android.graphics.BitmapFactory
import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import androidx.print.PrintHelper
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.smartprinter.R
import com.example.smartprinter.data.localData.PrintListData
import com.example.smartprinter.databinding.FragmentPrintListsBinding
import com.example.smartprinter.ui.viewModel.ScanViewModel
import com.google.android.material.snackbar.Snackbar
import java.io.File
import java.io.FileOutputStream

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

        adapters = PrintListAdapters()
        binding.printListRv.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = adapters
        }

        binding.printImages.setOnClickListener {

            val itemsToPrint = viewModel.image.value ?: emptyList()
            if (itemsToPrint.isEmpty()) {
                Snackbar.make(binding.root, "No items to print", Snackbar.LENGTH_SHORT).show()
            } else {
                printAllItemsMultiPage(itemsToPrint)
            }


        }

        viewModel.image.observe(viewLifecycleOwner) { list ->
            adapters.setItems(list.filterNotNull())
        }

        adapters.onDelete = { it ->

            viewModel.removeImage(it)
        }

        adapters.onEdit = { image ->
            val file = File(image.path)
            if (file.exists()) {
                viewModel.selectImage(image)
                findNavController().navigate(R.id.action_printListsFragment_to_imageEditingFragment)
            } else {
                Snackbar.make(binding.root, "Image not ready yet", Snackbar.LENGTH_SHORT).show()
            }
        }


        val itemTouchHelperCallback = object : ItemTouchHelper.SimpleCallback(
            ItemTouchHelper.UP or ItemTouchHelper.DOWN,
            0
        ) {
            override fun onMove(
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder,
                target: RecyclerView.ViewHolder
            ): Boolean {
                val from = viewHolder.bindingAdapterPosition
                val to = target.bindingAdapterPosition

                if (from == RecyclerView.NO_POSITION || to == RecyclerView.NO_POSITION) return false

                // Update ViewModel list
                viewModel.reorderImages(from, to)

                // Move item in adapter
                adapters.moveItem(from, to)

                return true
            }

            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {}
            override fun onSelectedChanged(viewHolder: RecyclerView.ViewHolder?, actionState: Int) {
                super.onSelectedChanged(viewHolder, actionState)
                if (actionState == ItemTouchHelper.ACTION_STATE_DRAG) {
                    viewHolder?.itemView?.alpha = 0.75f
                    viewHolder?.itemView?.elevation = 8f
                } else {
                    viewHolder?.itemView?.alpha = 1f
                    viewHolder?.itemView?.elevation = 0f
                }
            }

            override fun isLongPressDragEnabled(): Boolean = true
        }

        ItemTouchHelper(itemTouchHelperCallback).apply {
            attachToRecyclerView(binding.printListRv)
            adapters.itemTouchHelper = this
        }
    }
    fun printAllItemsMultiPage(items: List<PrintListData>) {
        if(items.isEmpty()) return

        val printManager = requireContext().getSystemService(android.content.Context.PRINT_SERVICE) as android.print.PrintManager
        val jobName = "Print_Images_${System.currentTimeMillis()}"

        val adapter = object : android.print.PrintDocumentAdapter() {
            override fun onLayout(
                oldAttributes: android.print.PrintAttributes?,
                newAttributes: android.print.PrintAttributes?,
                cancellationSignal: android.os.CancellationSignal?,
                callback: LayoutResultCallback?,
                extras: android.os.Bundle?
            ) {
                val pdi = android.print.PrintDocumentInfo.Builder("multi_image_print.pdf")
                    .setContentType(android.print.PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
                    .setPageCount(items.size)
                    .build()
                callback?.onLayoutFinished(pdi, true)
            }

            override fun onWrite(
                pages: Array<out android.print.PageRange>?,
                destination: android.os.ParcelFileDescriptor?,
                cancellationSignal: android.os.CancellationSignal?,
                callback: WriteResultCallback?
            ) {
                try {
                    val pdfDocument = android.graphics.pdf.PdfDocument()

                    items.forEachIndexed { index, item ->
                        val bitmap = BitmapFactory.decodeFile(item.path) ?: return@forEachIndexed
                        val pageInfo = android.graphics.pdf.PdfDocument.PageInfo.Builder(
                            bitmap.width,
                            bitmap.height,
                            index + 1
                        ).create()
                        val page = pdfDocument.startPage(pageInfo)
                        page.canvas.drawBitmap(bitmap, 0f, 0f, null)
                        pdfDocument.finishPage(page)
                    }

                    pdfDocument.writeTo(FileOutputStream(destination?.fileDescriptor))
                    pdfDocument.close()
                    callback?.onWriteFinished(arrayOf(android.print.PageRange.ALL_PAGES))
                } catch (e: Exception) {
                    callback?.onWriteFailed(e.message)
                }
            }
        }

        printManager.print(jobName, adapter, null)
    }

}