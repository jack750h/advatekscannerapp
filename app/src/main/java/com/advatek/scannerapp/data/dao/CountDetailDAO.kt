package com.advatek.scannerapp.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.advatek.scannerapp.models.CountDetail
import com.advatek.scannerapp.models.CountHeader

@Dao
interface CountDetailDAO {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertCountHeaderDetails(detail: CountDetail)

    @Query("INSERT INTO CountDetail(CountHeaderID, StorageBarcode, PalletNumber, RecordDateTime, Sent) VALUES (:countHeaderID, :storageBarcode, :palletNumber, :recordDateTime, 0)")
    fun insertCountDetail(countHeaderID: Int, storageBarcode: String, palletNumber: String, recordDateTime: String)

    @Query("SELECT * FROM CountDetail WHERE CountHeaderID = :countHeaderID ORDER BY CountDetailID DESC")
    fun getAllCountDetails(countHeaderID: Int): List<CountDetail>

    @Query("SELECT * FROM CountDetail WHERE Sent = 0 ORDER BY CountDetailID DESC")
    fun getAllForExport(): List<CountDetail>

    @Query("UPDATE CountDetail SET Sent = 1 WHERE CountDetailID = :countDetailID")
    fun updateSentStatus(countDetailID: Int)

    @Query("DELETE FROM CountDetail")
    fun deleteEverything()
}