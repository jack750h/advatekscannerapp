package com.advatek.scannerapp.data.dao

import androidx.room.Dao
import androidx.room.Query
import com.advatek.scannerapp.models.OrderPalletDetail

@Dao
interface OrderPalletDetailDAO {
    @Query("INSERT INTO OrderPalletDetail(OrderID, PalletNumber, InventoryLocationID, Scanned, Sent) VALUES (:orderID, :palletNumber, :inventoryLocationID, :scanned, 0)")
    fun insertOrderPalletDetail(orderID: Int, palletNumber: String, inventoryLocationID: String, scanned: Boolean)

    @Query("SELECT * FROM OrderPalletDetail WHERE OrderID = :orderID")
    fun getAllOrderPalletDetails(orderID: Int): List<OrderPalletDetail>

    @Query("DELETE FROM OrderPalletDetail")
    fun deleteEverything()

    @Query("SELECT COUNT(*) FROM OrderPalletDetail WHERE PalletNumber = :palletNumber AND OrderID = :orderID")
    fun doesPalletBelongToOrder(palletNumber: String, orderID: Int) : Int

    @Query("SELECT COUNT(*) FROM OrderPalletDetail WHERE PalletNumber = :palletNumber AND OrderID = :orderID AND Scanned = 1")
    fun hasPalletBeenScanned(palletNumber: String, orderID: Int) : Int

    @Query("UPDATE OrderPalletDetail SET Scanned = 1 WHERE PalletNumber = :palletNumber AND OrderID = :orderID")
    fun updateScannedStatus(palletNumber: String, orderID: Int)

    @Query("UPDATE OrderPalletDetail SET Sent = 1 WHERE OrderPalletDetailID = :orderPalletDetailID")
    fun updateSentStatus(orderPalletDetailID: Int)

    @Query("SELECT * FROM OrderPalletDetail WHERE Sent = 0")
    fun getAllForExport() : List<OrderPalletDetail>
}