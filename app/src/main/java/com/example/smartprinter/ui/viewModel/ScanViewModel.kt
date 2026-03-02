package com.example.smartprinter.ui.viewModel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.smartprinter.data.localData.PrintListData
import java.util.Collections

class ScanViewModel(): ViewModel() {

private val _images= MutableLiveData<List<PrintListData>>(emptyList())

    val image: LiveData<List<PrintListData>> = _images

    fun addImage(path: PrintListData){

        val updatedList=_images.value!!.toMutableList()
        updatedList.add(path)
        _images.value=updatedList
    }
    fun removeImage(position:Int){
        val updatedList=_images.value!!.toMutableList()
        updatedList.removeAt(position)
        _images.value=updatedList
    }

    fun reorderImages(from:Int,to:Int){
        val updatedList=_images.value!!.toMutableList()
        Collections.swap(updatedList,from,to)
        _images.value=updatedList

    }

}