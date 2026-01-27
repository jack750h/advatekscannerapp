package com.advatek.scannerapp.network

import android.content.Context
import android.widget.Toast
import com.advatek.scannerapp.data.ScannerDB
import com.advatek.scannerapp.models.CountDetail
import com.advatek.scannerapp.models.CountHeader
import com.advatek.scannerapp.models.Inventory
import com.advatek.scannerapp.models.OrderHeader
import com.advatek.scannerapp.models.OrderPalletDetail
import com.advatek.scannerapp.models.PalletRequest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import retrofit2.Response
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

class APIClient(private val db: ScannerDB) {
    private val apiService = RetrofitClient.apiService

    init {
        println("APIClient initialized")

    }

    //API Methods
    suspend fun <T> safeApiCall(
        context: Context,
        block: suspend () -> Response<T>
    ): Result<T> {
        return try {
            val response = block()
            if (response.isSuccessful) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("Error ${response.code()}: ${response.message()}"))
            }
        } catch (e: ConnectException) {
            withContext(Dispatchers.Main) {
                Toast.makeText(context, "Cannot connect to server.", Toast.LENGTH_LONG).show()
            }
            Result.failure(e)
        } catch (e: SocketTimeoutException) {
            withContext(Dispatchers.Main) {
                Toast.makeText(context, "Server timeout.", Toast.LENGTH_LONG).show()
            }
            Result.failure(e)
        } catch (e: UnknownHostException) {
            withContext(Dispatchers.Main) {
                Toast.makeText(context, "Invalid server address.", Toast.LENGTH_LONG).show()
            }
            Result.failure(e)
        } catch (e: Exception) {
            withContext(Dispatchers.Main) {
                Toast.makeText(context, "Unexpected error: ${e.message}", Toast.LENGTH_LONG).show()
            }
            Result.failure(e)
        }
    }

    suspend fun syncronizeData(context: Context): Boolean = withContext(Dispatchers.IO) {
        val sendSuccess = sendData()
        val loadSuccess = loadData(context)

        // Return true if at least ONE succeeded
        return@withContext sendSuccess || loadSuccess
    }


    // ✅ Wrapper that ensures DB and network work run off the main thread
    suspend fun syncData(context: Context): Boolean = withContext(Dispatchers.IO) {
        val sendSuccess = sendData()
        if (!sendSuccess) {
            println("❌ sendData failed, skipping loadData")
            return@withContext false
        }

        val loadSuccess = loadData(context)
        if (!loadSuccess) {
            println("❌ loadData failed")
            return@withContext false
        }

        return@withContext true
    }

    // ✅ loadData now guaranteed to run off main thread
//    private suspend fun loadData(context: Context): Boolean = withContext(Dispatchers.IO) {
//        var allSuccessful = true
//
//        // Order Headers
//        val orderHeaders = safeApiCall(context) { RetrofitClient.apiService.getOrderHeaders() }
//        orderHeaders.onSuccess { headers ->
//            db.orderHeaderDao().deleteEverything()
//            headers.forEach { item ->
//                db.orderHeaderDao().insertOrder(
//                    orderID = item.orderID,
//                    clientID = item.clientID,
//                    trailerNumber = item.trailerNumber,
//                    poNumber = item.pO_Number ?: "",
//                    recordDateTime = item.recordDateTime,
//                    completed = item.completed
//                )
//            }
//        }.onFailure {
//            allSuccessful = false
//        }
//
//        // Order Details
//        val orderDetails = safeApiCall(context) { RetrofitClient.apiService.getOrderDetails() }
//        orderDetails.onSuccess { details ->
//            db.orderDetailDao().deleteEverything()
//            details.forEach {
//                db.orderDetailDao().insertOrderDetail(
//                    it.orderID,
//                    it.productID,
//                    it.quantity,
//                    it.recordDateTime
//                )
//            }
//        }.onFailure {
//            allSuccessful = false
//        }
//
//        // Order Pallets
//        val pallets = safeApiCall(context) { RetrofitClient.apiService.getOrderPalletDetails() }
//        pallets.onSuccess { data ->
//            db.ordePalletDetailDao().deleteEverything()
//            data.forEach {
//                db.ordePalletDetailDao().insertOrderPalletDetail(
//                    it.orderID,
//                    it.palletNumber,
//                    it.inventoryLocationID,
//                    it.scanned
//                )
//            }
//        }.onFailure {
//            allSuccessful = false
//        }
//
//        // Count Headers
//        val countHeaders = safeApiCall(context) { RetrofitClient.apiService.getCountHeaders() }
//        countHeaders.onSuccess { headers ->
//            db.countHeaderDao().deleteEverything()
//            headers.forEach { item ->
//                db.countHeaderDao().insertCountHeader(item)
//            }
//        }.onFailure {
//            allSuccessful = false
//        }
//
//        // Count Details
//        val countDetails = safeApiCall(context) { RetrofitClient.apiService.getCountHeaderDetails() }
//        countDetails.onSuccess { details ->
//            db.countDetailDao().deleteEverything()
//            details.forEach { item ->
//                db.countDetailDao().insertCountHeaderDetails(item)
//            }
//        }.onFailure {
//            allSuccessful = false
//        }
//
//        // Pallet List
//        val palletList = safeApiCall(context) { RetrofitClient.apiService.getPallets() }
//        palletList.onSuccess { pallet ->
//            db.palletDao().deleteEverything()
//            pallet.forEach { item ->
//                item.sent = true
//                db.palletDao().insertPalletData(item)
//            }
//        }.onFailure {
//            allSuccessful = false
//        }
//
//        //Products
//        // Pallet List
//        val products = safeApiCall(context) { RetrofitClient.apiService.getProducts() }
//        products.onSuccess { product ->
//            product.forEach { item ->
//                db.productDao().insertProduct(item)
//            }
//        }.onFailure {
//            allSuccessful = false
//        }
//
//        return@withContext allSuccessful
//    }

    private suspend fun loadData(context: Context): Boolean = withContext(Dispatchers.IO) {
        var allSuccessful = true

        suspend fun <T> fetchAndStore(
            call: suspend () -> Result<T>,
            onSuccess: suspend (T) -> Unit
        ) {
            val result = call()
            if (result.isSuccess) {
                onSuccess(result.getOrThrow())
            } else {
                allSuccessful = false
            }
        }

        // Order Headers
        fetchAndStore(
            { safeApiCall(context) { RetrofitClient.apiService.getOrderHeaders() } }
        ) { headers ->
            db.orderHeaderDao().deleteEverything()
            headers.forEach {
                db.orderHeaderDao().insertOrder(
                    it.orderID, it.clientID, it.trailerNumber,
                    it.pO_Number ?: "", it.recordDateTime, it.completed
                )
            }
        }

        // Order Details
        fetchAndStore(
            { safeApiCall(context) { RetrofitClient.apiService.getOrderDetails() } }
        ) { details ->
            db.orderDetailDao().deleteEverything()
            details.forEach {
                db.orderDetailDao().insertOrderDetail(
                    it.orderID, it.productID, it.quantity, it.recordDateTime
                )
            }
        }

        // Order Pallets
        fetchAndStore(
            { safeApiCall(context) { RetrofitClient.apiService.getOrderPalletDetails() } }
        ) { data ->
            db.ordePalletDetailDao().deleteEverything()
            data.forEach {
                db.ordePalletDetailDao().insertOrderPalletDetail(
                    it.orderID, it.palletNumber, it.inventoryLocationID, it.scanned
                )
            }
        }

        // Count Headers
        fetchAndStore(
            { safeApiCall(context) { RetrofitClient.apiService.getCountHeaders() } }
        ) { headers ->
            db.countHeaderDao().deleteEverything()
            headers.forEach { db.countHeaderDao().insertCountHeader(it) }
        }

        // Count Details
        fetchAndStore(
            { safeApiCall(context) { RetrofitClient.apiService.getCountHeaderDetails() } }
        ) { details ->
            db.countDetailDao().deleteEverything()
            details.forEach { db.countDetailDao().insertCountHeaderDetails(it) }
        }

        // Pallets
        fetchAndStore(
            { safeApiCall(context) { RetrofitClient.apiService.getPallets() } }
        ) { pallet ->
            db.palletDao().deleteEverything()
            pallet.forEach {
                it.sent = true
                db.palletDao().insertPalletData(it)
            }
        }

        // Products
        fetchAndStore(
            { safeApiCall(context) { RetrofitClient.apiService.getProducts() } }
        ) { product ->
            product.forEach { db.productDao().insertProduct(it) }
        }

        return@withContext allSuccessful
    }

//    // ✅ sendData also guaranteed to run off main thread
//    private suspend fun sendData(): Boolean = withContext(Dispatchers.IO) {
//        var allSuccessful = true
//
//        // Send CountDetails
//        val details = db.countDetailDao().getAllForExport()
//        for (local in details) {
//            val apiModel = CountDetail(
//                countHeaderID = local.countHeaderID,
//                storageBarcode = local.storageBarcode,
//                palletNumber = local.palletNumber,
//                recordDateTime = local.recordDateTime,
//                countDetailID = local.countDetailID,
//                sent = local.sent
//            )
//            val response = RetrofitClient.apiService.insertCountDetail(apiModel)
//            if (response.isSuccessful) {
//                db.countDetailDao().updateSentStatus(local.countDetailID)
//            } else {
//                allSuccessful = false
//            }
//        }
//
//        // Send CountHeaders
//        val headers = db.countHeaderDao().getAllForExport()
//        for (local in headers) {
//            val apiModel = CountHeader(
//                countName = local.countName,
//                recordDateTime = local.recordDateTime,
//                countHeaderID = local.countHeaderID,
//                sent = local.sent
//            )
//            val response = RetrofitClient.apiService.insertCountHeader(apiModel)
//            if (response.isSuccessful) {
//                db.countHeaderDao().updateSentStatus(local.countHeaderID)
//            } else {
//                allSuccessful = false
//            }
//        }
//
//        // Send Inventory
//        val inventory = db.inventoryDao().getAllForExport()
//        for (local in inventory) {
//            val apiModel = Inventory(
//                palletNumber = local.palletNumber,
//                inventoryLocationID = local.inventoryLocationID,
//                recordDateTime = local.recordDateTime,
//                sent = local.sent
//            )
//            val response = RetrofitClient.apiService.insertInventory(apiModel)
//            if (response.isSuccessful) {
//                db.inventoryDao().updateSentStatus(local.palletNumber)
//            } else {
//                allSuccessful = false
//            }
//        }
//
//        // Send OrderHeaders
//        val orderHeaders = db.orderHeaderDao().getAllForExport()
//        for (local in orderHeaders) {
//            val apiModel = OrderHeader(
//                orderID = local.orderID,
//                clientID = local.clientID,
//                trailerNumber = local.trailerNumber,
//                pO_Number = local.pO_Number,
//                completed = local.completed,
//                recordDateTime = local.recordDateTime,
//                sent = local.sent
//            )
//            val response = RetrofitClient.apiService.updateOrderHeader(apiModel)
//            if (response.isSuccessful) {
//                db.orderHeaderDao().updateSentStatus(local.orderID)
//            } else {
//                allSuccessful = false
//            }
//        }
//
//        // Send OrderPalletDetails
//        val orderPallets = db.ordePalletDetailDao().getAllForExport()
//        for (local in orderPallets) {
//            val apiModel = OrderPalletDetail(
//                orderPalletDetailID = local.orderPalletDetailID,
//                orderID = local.orderID,
//                palletNumber = local.palletNumber,
//                inventoryLocationID = local.inventoryLocationID,
//                scanned = local.scanned,
//                sent = local.sent
//            )
//            val response = RetrofitClient.apiService.updateOrderPalletDetail(apiModel)
//            if (response.isSuccessful) {
//                db.ordePalletDetailDao().updateSentStatus(local.orderPalletDetailID)
//            } else {
//                allSuccessful = false
//            }
//        }
//
//        // Send Pallet Data
//        val palletList = db.palletDao().getAllForExport()
//        for (pallet in palletList) {
//            val response = RetrofitClient.apiService.insertBreakPallet(PalletRequest(
//                pallet.palletID,
//                pallet.palletNumber,
//                pallet.caseQuantity,
//                pallet.reprint
//            ))
//            if (response.isSuccessful) {
//                db.palletDao().updatePalletSentStatus(pallet.palletNumber)
//            } else {
//                allSuccessful = false
//            }
//        }
//
//        return@withContext allSuccessful
//    }

    private suspend fun sendData(): Boolean = withContext(Dispatchers.IO) {
        var allSuccessful = true

        suspend fun <T> sendLoop(
            data: List<T>,
            send: suspend (T) -> Boolean
        ) {
            data.forEach {
                val ok = send(it)
                if (!ok) allSuccessful = false
            }
        }
//        local.countHeaderID, local.storageBarcode, local.palletNumber,
//        local.recordDateTime, local.countDetailID, local.sent
        // Count Details
        sendLoop(db.countDetailDao().getAllForExport()) { local ->
            val response = RetrofitClient.apiService.insertCountDetail(
                CountDetail(
                    countHeaderID = local.countHeaderID,
                    storageBarcode = local.storageBarcode,
                    palletNumber = local.palletNumber,
                    recordDateTime = local.recordDateTime,
                    countDetailID = local.countDetailID,
                    sent = local.sent
                )
            )
            if (response.isSuccessful) {
                db.countDetailDao().updateSentStatus(local.countDetailID)
            }
            response.isSuccessful
        }

        // Count Headers
        sendLoop(db.countHeaderDao().getAllForExport()) { local ->
            val response = RetrofitClient.apiService.insertCountHeader(
                CountHeader(
                    countName = local.countName,
                    recordDateTime = local.recordDateTime,
                    countHeaderID = local.countHeaderID,
                    sent = local.sent
                )
            )
            if (response.isSuccessful) {
                db.countHeaderDao().updateSentStatus(local.countHeaderID)
            }
            response.isSuccessful
        }

        // Inventory
        sendLoop(db.inventoryDao().getAllForExport()) { local ->
            val response = RetrofitClient.apiService.insertInventory(
                Inventory(
                    local.palletNumber, local.inventoryLocationID,
                    local.recordDateTime, local.sent
                )
            )
            if (response.isSuccessful) {
                db.inventoryDao().updateSentStatus(local.palletNumber)
            }
            response.isSuccessful
        }

        // Order Headers
        sendLoop(db.orderHeaderDao().getAllForExport()) { local ->
            val response = RetrofitClient.apiService.updateOrderHeader(
                OrderHeader(
                    orderID = local.orderID,
                    clientID = local.clientID,
                    trailerNumber = local.trailerNumber,
                    pO_Number = local.pO_Number,
                    completed = local.completed,
                    recordDateTime = local.recordDateTime,
                    sent = local.sent
                )
            )
            if (response.isSuccessful) {
                db.orderHeaderDao().updateSentStatus(local.orderID)
            }
            response.isSuccessful
        }

        // Order Pallet Details
        sendLoop(db.ordePalletDetailDao().getAllForExport()) { local ->
            val response = RetrofitClient.apiService.updateOrderPalletDetail(
                OrderPalletDetail(
                    local.orderPalletDetailID, local.orderID,
                    local.palletNumber, local.inventoryLocationID,
                    local.scanned, local.sent
                )
            )
            if (response.isSuccessful) {
                db.ordePalletDetailDao().updateSentStatus(local.orderPalletDetailID)
            }
            response.isSuccessful
        }

        // Pallet List
        sendLoop(db.palletDao().getAllForExport()) { pallet ->
            val response = RetrofitClient.apiService.insertBreakPallet(
                PalletRequest(
                    pallet.palletID, pallet.palletNumber,
                    pallet.caseQuantity, pallet.reprint
                )
            )
            if (response.isSuccessful) {
                db.palletDao().updatePalletSentStatus(pallet.palletNumber)
            }
            response.isSuccessful
        }

        return@withContext allSuccessful
    }


    suspend fun addCycleCount(context: Context, header: CountHeader): Boolean {
        return try {
            val result = safeApiCall(context) { RetrofitClient.apiService.insertCountHeader(header) }

            result.onSuccess {
                // Save locally only if API succeeded
                db.countHeaderDao().newCountHeader(header.countName, header.recordDateTime, true)
                return true
            }.onFailure {
                db.countHeaderDao().newCountHeader(header.countName, header.recordDateTime, false)
                return false
            }

            false // fallback in case result doesn't trigger either
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }


    suspend fun breakPallet(context: Context, pallet: PalletRequest): Boolean {
        return try {
            val result = safeApiCall(context) { RetrofitClient.apiService.insertBreakPallet(pallet) }

            result.onSuccess {
                // Save locally only if API succeeded
                //db.inventoryDao().newCountHeader(header.countName, header.recordDateTime, true)
                return true
            }.onFailure {
                return false
            }

            false // fallback in case result doesn't trigger either
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

}