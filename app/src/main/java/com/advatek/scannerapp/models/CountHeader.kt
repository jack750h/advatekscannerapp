package com.advatek.scannerapp.models

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(
    tableName = "CountHeader"
)
data class CountHeader(
    @PrimaryKey(autoGenerate = false)
    @ColumnInfo(name = "CountHeaderID")var countHeaderID: Int,
    @ColumnInfo(name = "CountName")var countName: String,
    @ColumnInfo(name = "RecordDateTime")var recordDateTime: String,
    @ColumnInfo(name = "Sent")var sent: Boolean
)