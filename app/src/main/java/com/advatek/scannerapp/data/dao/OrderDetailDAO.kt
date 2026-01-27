package com.advatek.scannerapp.data.dao

import androidx.room.Dao
import androidx.room.Query
import com.advatek.scannerapp.models.OrderDetail

@Dao
interface OrderDetailDAO {
    @Query("INSERT INTO OrderDetail(OrderID, ProductID, Quantity, RecordDateTime, Sent) VALUES (:orderID, :productID, :quantity, :recordDateTime, 0)")
    fun insertOrderDetail(orderID: Int, productID: Int, quantity: Int, recordDateTime: String)

    @Query("SELECT * FROM OrderDetail WHERE OrderID = :orderID")
    fun getAllOrderDetails(orderID: Int): List<OrderDetail>

    @Query("DELETE FROM OrderDetail")
    fun deleteEverything()

    @Query("UPDATE OrderDetail SET Sent = 1 WHERE OrderDetailID = :orderDetailID")
    fun updateSentStatus(orderDetailID: Int)

    @Query("SELECT * FROM OrderDetail WHERE Sent = 0")
    fun getAllForExport() : List<OrderDetail>
}