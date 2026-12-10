package com.kintomo.livedialyapp

import android.view.View
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

/**
 * RecyclerViewのHolder
 */
class DiaryViewHolder(view: View) : RecyclerView.ViewHolder(view) {

    /**
     * クリックイベント用のインターフェース
     */
    interface ItemClickListener {
        // クリックイベント押下時
        fun onItemClick(view: View, position: Int)
    }

    val diaryMessage: TextView = view.findViewById(R.id.diary_message)
    val diaryMessageTime: TextView = view.findViewById(R.id.diary_time)

    init {
        // レイアウトの初期設定
    }
}