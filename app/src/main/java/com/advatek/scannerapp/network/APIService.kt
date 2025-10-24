package com.advatek.scannerapp.network

import com.advatek.scannerapp.models.CountDetail
import com.advatek.scannerapp.models.CountHeader
import com.advatek.scannerapp.models.Inventory
import com.advatek.scannerapp.models.OrderDetail
import com.advatek.scannerapp.models.OrderHeader
import com.advatek.scannerapp.models.OrderPalletDetail
import com.advatek.scannerapp.models.Pallet
import com.advatek.scannerapp.models.PalletRequest
import com.advatek.scannerapp.models.Product
import retrofit2.Call
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Headers
import retrofit2.http.POST
import retrofit2.http.Query

interface APIService {
    @GET("api/orderHeaders")
    suspend fun getOrderHeaders(): Response<List<OrderHeader>>

    @GET("api/orderDetails")
    suspend fun getOrderDetails(): Response<List<OrderDetail>>

    @GET("api/countHeaders")
    suspend fun getCountHeaders(): Response<List<CountHeader>>

    @GET("api/countHeaderDetails")
    suspend fun getCountHeaderDetails(): Response<List<CountDetail>>

    @GET("api/orderPalletDetails")
    suspend fun getOrderPalletDetails(): Response<List<OrderPalletDetail>>

    @POST("api/insertCountDetail")
    suspend fun insertCountDetail(@Body detail: CountDetail): Response<Unit>

    @POST("api/insertCountHeader")
    suspend fun insertCountHeader(@Body header: CountHeader): Response<Unit>

    @POST("api/insertInventory")
    suspend fun insertInventory(@Body inventory: Inventory): Response<Unit>

    @POST("api/updateOrderHeader")
    suspend fun updateOrderHeader(@Body header: OrderHeader): Response<Unit>

    @POST("api/updateOrderPalletDetail")
    suspend fun updateOrderPalletDetail(@Body detail: OrderPalletDetail): Response<Unit>

    @Headers("Content-Type: application/json")
    @POST("api/insertBreakPallet")
    suspend fun insertBreakPallet(@Body pallet: PalletRequest): Response<Unit>

    @GET("api/getPallets")
    suspend fun getPallets(): Response<List<Pallet>>

    @GET("api/orderHeaders")
    suspend fun testConnection(): Response<Unit>

    @GET("api/getProducts")
    suspend fun getProducts(): Response<List<Product>>

}