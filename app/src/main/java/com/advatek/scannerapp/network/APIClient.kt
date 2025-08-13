package com.advatek.scannerapp.network

import com.advatek.scannerapp.data.ScannerDB

class APIClient(private val db: ScannerDB) {
    private val apiService = RetrofitClient.apiService

    init {
        println("APIClient initialized")

    }

    //API Methods
}