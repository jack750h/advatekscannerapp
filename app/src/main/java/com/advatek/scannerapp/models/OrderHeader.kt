package com.advatek.scannerapp.models

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(
    tableName = "OrderHeader"
)
data class OrderHeader(
    @PrimaryKey(autoGenerate = false)
    @ColumnInfo(name = "OrderID")var orderID: Int,
    @ColumnInfo(name = "ClientID")var clientID: Int,
    @ColumnInfo(name = "TrailerNumber")var trailerNumber: String,
    @ColumnInfo(name = "PO_Number")var pO_Number: String?,
    @ColumnInfo(name = "RecordDateTime")var recordDateTime: String,
    @ColumnInfo(name = "Completed")var completed: Boolean,
    @ColumnInfo(name = "Sent")var sent: Boolean
)
