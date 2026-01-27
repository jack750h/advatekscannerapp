package com.advatek.scannerapp.data.dao

import androidx.room.Dao
import androidx.room.Query
import com.advatek.scannerapp.models.Inventory

@Dao
interface InventoryDAO {
    @Query("INSERT INTO Inventory VALUES (:inventoryLocationID, :palletNumber, :recordDateTime, 0)")
    fun insertPalletInventoryRecord(inventoryLocationID: String, palletNumber: String, recordDateTime: String)

    @Query("SELECT COUNT(*) AS RecCount FROM Inventory WHERE PalletNumber = :palletNumber")
    fun getPalletNumberCount(palletNumber: String): Int

    @Query("UPDATE Inventory SET Sent = 1 WHERE PalletNumber = :palletNumber")
    fun updateSentStatus(palletNumber: String)

    @Query("SELECT * FROM Inventory WHERE Sent = 0")
    fun getAllForExport() : List<Inventory>

    @Query("""
    UPDATE Inventory
    SET inventoryLocationID = :inventoryLocationID,
        recordDateTime = :recordDateTime
    WHERE palletNumber = :palletNumber
""")
    suspend  fun updatePalletLocation(
        inventoryLocationID: String,
        palletNumber: String,
        recordDateTime: String
    ): Int
}