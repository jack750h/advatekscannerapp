package com.advatek.scannerapp.data.dao

import androidx.room.Dao
import androidx.room.*
import androidx.room.OnConflictStrategy
import com.advatek.scannerapp.models.OrderHeader
import com.advatek.scannerapp.models.Pallet

@Dao
interface PalletDAO {

    @Query("SELECT * FROM Pallet")
    suspend fun getAllPallets(): List<Pallet>

    @Query("SELECT * FROM Pallet WHERE palletID = :id LIMIT 1")
    suspend fun getPalletById(id: Int): Pallet?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPallet(pallet: Pallet): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPalletData(pallet: Pallet)

    @Update
    suspend fun updatePallet(pallet: Pallet): Int

    @Delete
    suspend fun deletePallet(pallet: Pallet): Int

    @Query("DELETE FROM Pallet")
    fun deleteEverything()

    @Query("""
        UPDATE Pallet 
        SET CaseQuantity = :caseQuantity, 
            Reprint = :reprint,
            Sent = 0
        WHERE PalletID = :palletId AND PalletNumber = :palletNumber
    """)
    suspend fun breakPallet(
        palletId: Int,
        palletNumber: String,
        caseQuantity: Int,
        reprint: Boolean
    ): Int

    @Query(
        """
        UPDATE Pallet 
        SET Sent = 1
        WHERE PalletNumber = :palletNumber
        """
    )
    suspend fun updatePalletSentStatus(palletNumber: String): Int

    @Query("SELECT * FROM Pallet WHERE PalletNumber = :pallet LIMIT 1")
    suspend fun getPalletByPalletNumber(pallet: String): Pallet?

    @Query("SELECT * FROM Pallet WHERE Sent = 0")
    fun getAllForExport() : List<Pallet>

    @Query("SELECT PalletNumber FROM Pallet WHERE OrderID = :orderID")
    fun getPalletNumbers(orderID: Int): List<String>
}