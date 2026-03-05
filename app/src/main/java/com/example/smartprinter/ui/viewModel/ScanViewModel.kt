package com.example.smartprinter.ui.viewModel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.smartprinter.data.localData.PrintListData
import java.util.Collections

class ScanViewModel() : ViewModel() {

    private val _images = MutableLiveData<List<PrintListData>>(emptyList())

    val image: LiveData<List<PrintListData>> = _images

    private val _selectedImage = MutableLiveData<PrintListData?>()
    val selectedImage: LiveData<PrintListData?> = _selectedImage
    fun addImage(path: String) {

        val updatedList = _images.value!!.toMutableList()
        updatedList.add(PrintListData(path))
        _images.value = updatedList
    }

    fun removeImage(item: PrintListData) {
        val updatedList = _images.value!!.toMutableList()

        // Delete file if exists
        val file = java.io.File(item.path)
        if (file.exists()) file.delete()

        updatedList.remove(item)
        _images.value = updatedList
    }

    fun reorderImages(from: Int, to: Int) {
        val updatedList = _images.value!!.toMutableList()
        Collections.swap(updatedList, from, to)
        _images.value = updatedList

    }

    fun selectImage(image: PrintListData) {
        _selectedImage.value = image
    }
    fun updateSelectedImage(newPath: String) {
        val selected = _selectedImage.value ?: return
        val currentList = _images.value?.toMutableList() ?: return
        val index = currentList.indexOf(selected)
        if (index != -1) {
            // Replace the old image with the edited one
            currentList[index] = PrintListData(newPath)
            _images.value = currentList       // This will automatically notify RecyclerView
            _selectedImage.value = currentList[index] // Update selected image if needed
        }
    }

}