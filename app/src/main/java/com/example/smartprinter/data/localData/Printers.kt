package com.example.smartprinter.data.localData

data class Printers(
    val name:String,
    val ip:String,
    val port:Int,
    var isConnected: Boolean=false


)
