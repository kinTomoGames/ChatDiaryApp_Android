package com.kintomo.livedialyapp.db

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "diary_list")
data class DiaryListEntity(
    @PrimaryKey
    @ColumnInfo(name = "id")
    val id: Int,

    // yyyyMMdd形式の日付
    @ColumnInfo(name = "day")
    val day: String,

    @ColumnInfo(name = "message")
    val message: String,

    @ColumnInfo(name = "messageTime", defaultValue = "00:00")
    val messageTime: String
)