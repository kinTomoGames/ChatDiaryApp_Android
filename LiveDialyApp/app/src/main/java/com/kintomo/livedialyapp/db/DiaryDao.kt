package com.kintomo.livedialyapp.db

import androidx.annotation.NonNull
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface DiaryDao {
    // データの取得メソッド
    @Query("SELECT * FROM diary_list")
    fun loadAllDiary(): List<DiaryListEntity>

    // 日付から取得メソッド
    @Query("SELECT * FROM diary_list WHERE day = :searchDay")
    fun loadMessageOfDay(@NonNull searchDay: String): List<DiaryListEntity>

    // 日付からyyyyMM形式の日付からリストを取得するメソッド
    @Query("SELECT * FROM diary_list WHERE day LIKE '%' || :searchDay || '%'")
    fun loadYearMonthOfDay(@NonNull searchDay: String): List<DiaryListEntity>

    // 挿入メソッド
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun saveDiary(diaryListEntity: DiaryListEntity)
}