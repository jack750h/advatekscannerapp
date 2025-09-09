package com.advatek.scannerapp.models

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(
    tableName = "OrderDetail"
)
data class OrderDetail(
    @PrimaryKey(autoGenerate = false)
    @ColumnInfo(name = "OrderDetailID")var orderDetailID: Int,
    @ColumnInfo(name = "OrderID")var orderID: Int,
    @ColumnInfo(name = "ProductID")var productID: Int,
    @ColumnInfo(name = "Quantity")var quantity: Int,
    @ColumnInfo(name = "RecordDateTime")var recordDateTime: String,
    @ColumnInfo(name = "Sent")var sent: Boolean
)
