package com.advatek.scannerapp.data.dao

import androidx.room.Dao
import androidx.room.Query
import com.advatek.scannerapp.models.OrderPalletDetail
import com.advatek.scannerapp.models.OrderPalletWithProduct
import com.advatek.scannerapp.models.Pallet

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

    @Query("SELECT * FROM Pallet WHERE OrderID = :orderID")
    fun getPalletsByOrder(orderID: Int): List<Pallet>

//    @Query("""
//    SELECT
//        p.ProductID AS productID,
//        opd.PalletNumber AS palletNumber,
//        opd.InventoryLocationID AS inventoryLocationID,
//        opd.Scanned AS scanned,
//        opd.Sent AS sent
//    FROM OrderPalletDetail opd
//    INNER JOIN Pallet p
//        ON TRIM(LOWER(p.PalletNumber)) = TRIM(LOWER(opd.PalletNumber))
//    WHERE opd.OrderID = :orderID
//""")
//    fun getOrderPalletsWithProduct(orderID: Int): List<OrderPalletWithProduct>


    @Query("""
        SELECT 
            pr.ProductID AS productID,
            pr.ProductCode AS productCode,
            pr.ProductName AS productName,
            pr.CasesPerPallet AS casesPerPallet,
            pr.DaysBestBefore AS daysBestBefore,
            pr.Enabled AS enabled,

            p.PalletNumber AS palletNumber,
            p.CaseQuantity AS caseQuantity,
            opd.InventoryLocationID AS inventoryLocationID,
            opd.Scanned AS scanned,
            opd.Sent AS sent
        FROM OrderPalletDetail opd
        INNER JOIN Pallet p 
            ON TRIM(LOWER(p.PalletNumber)) = TRIM(LOWER(opd.PalletNumber))
        INNER JOIN Product pr 
            ON pr.ProductID = p.ProductID
        WHERE opd.OrderID = :orderID
    """)
    fun getOrderPalletsWithProduct(orderID: Int): List<OrderPalletWithProduct>

    @Query("SELECT PalletNumber FROM OrderPalletDetail WHERE OrderID = :orderID")
    fun getOrderPalletNumbers(orderID: Int): List<String>




}
