package com.kintomo.livedialyapp

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView

class RecyclerAdapter(
    private val context: Context,
    private val itemClickListener: DiaryViewHolder.ItemClickListener,
    private val messageList: ArrayList<String>,
    private val messageTimeList: ArrayList<String>
) : RecyclerView.Adapter<DiaryViewHolder>() {

    private var myRecyclerView: RecyclerView? = null

    override fun onAttachedToRecyclerView(recyclerView: RecyclerView) {
        super.onAttachedToRecyclerView(recyclerView)
        myRecyclerView = recyclerView
    }

    override fun onDetachedFromRecyclerView(recyclerView: RecyclerView) {
        super.onDetachedFromRecyclerView(recyclerView)
        myRecyclerView = null
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DiaryViewHolder {
        val layoutInflater = LayoutInflater.from(context)
        val mView = layoutInflater.inflate(R.layout.list_item, parent, false)

        mView.setOnClickListener { view ->
            myRecyclerView?.let {
                itemClickListener.onItemClick(view, it.getChildAdapterPosition(view))
            }
        }

        return DiaryViewHolder(mView)
    }

    override fun getItemCount(): Int {
        return messageList.size
    }

    override fun onBindViewHolder(holder: DiaryViewHolder, position: Int) {
        holder.let {
            it.diaryMessage.text = messageList[position]
            it.diaryMessageTime.text =
                if (messageTimeList.size > position) messageTimeList[position] else "-"
        }
    }
}