package com.advatek.scannerapp.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.advatek.scannerapp.models.OrderHeader

@Dao
interface OrderHeaderDAO {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrderHeader(order: OrderHeader)

    @Query("INSERT INTO OrderHeader(OrderID, ClientID, TrailerNumber, PO_Number, RecordDateTime, Completed, Sent) VALUES (:orderID, :clientID, :trailerNumber, :poNumber, :recordDateTime, :completed, 0)")
    fun insertOrder(orderID: Int, clientID: Int, trailerNumber: String, poNumber: String, recordDateTime: String, completed: Boolean)

    @Query("SELECT * FROM OrderHeader WHERE Completed = 0")
    suspend fun getAllOrderHeaders(): List<OrderHeader>

    @Query("DELETE FROM OrderHeader")
    fun deleteEverything()

    @Query("SELECT TrailerNumber FROM OrderHeader WHERE OrderID = :orderID")
    suspend fun getTrailerNumber(orderID: Int): String

    @Query("UPDATE OrderHeader SET TrailerNumber = :trailerNumber WHERE OrderID = :orderID")
    fun updateTrailerNumber(orderID: Int, trailerNumber: String)

    @Query("UPDATE OrderHeader SET TrailerNumber = :trailerNumber WHERE OrderID = :orderID")
    suspend fun updateOrderTrailerNumber(orderID: Int, trailerNumber: String): Int

    @Query("UPDATE OrderHeader SET Sent = 1 WHERE OrderID = :orderID")
    fun updateSentStatus(orderID: Int)

    @Query("SELECT * FROM OrderHeader WHERE Sent = 0")
    fun getAllForExport() : List<OrderHeader>

    @Query("UPDATE OrderHeader SET Completed = 1 WHERE OrderID = :orderID")
    suspend fun markAsComplete(orderID: Int) : Int

    @Query("SELECT * FROM OrderHeader WHERE OrderID = :orderID")
    suspend fun getOrderHeader(orderID: Int): OrderHeader
}