package com.advatek.scannerapp.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.advatek.scannerapp.models.CountHeader
import com.advatek.scannerapp.models.OrderHeader

@Dao
interface CountHeaderDAO {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertCountHeader(count: CountHeader)

    @Query("INSERT INTO CountHeader(CountName, RecordDateTime, Sent) VALUES (:countName, :recordDateTime, 0)")
    fun insertCountHeader(countName: String, recordDateTime: String)

    @Query("INSERT INTO CountHeader(CountName, RecordDateTime, Sent) VALUES (:countName, :recordDateTime, :sent)")
    fun newCountHeader(countName: String, recordDateTime: String, sent: Boolean)

    @Query("SELECT * FROM CountHeader")
    suspend fun getAllCountHeaders(): List<CountHeader>

    @Query("UPDATE CountHeader SET Sent = 1 WHERE CountHeaderID = :countHeaderID")
    fun updateSentStatus(countHeaderID: Int)

    @Query("SELECT * FROM CountHeader WHERE Sent = 0")
    fun getAllForExport() : List<CountHeader>

    @Query("DELETE FROM CountHeader")
    fun deleteEverything()
}