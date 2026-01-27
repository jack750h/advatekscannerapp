package com.advatek.scannerapp.models

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(
    tableName = "CountDetail"
)
data class CountDetail(
    @PrimaryKey(autoGenerate = false)
    @ColumnInfo(name = "CountDetailID")var countDetailID: Int,
    @ColumnInfo(name = "CountHeaderID")var countHeaderID: Int,
    @ColumnInfo(name = "StorageBarcode")var storageBarcode: String,
    @ColumnInfo(name = "PalletNumber")var palletNumber: String,
    @ColumnInfo(name = "RecordDateTime")var recordDateTime: String,
    @ColumnInfo(name = "Sent")var sent: Boolean
)