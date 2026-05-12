package com.example.startupcollabapp.ui.chat

import android.view.*
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.startupcollabapp.R
import com.example.startupcollabapp.model.Message

class MessageAdapter(private val list: List<Message>) :
    RecyclerView.Adapter<MessageAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val msg: TextView = view.findViewById(android.R.id.text1)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(android.R.layout.simple_list_item_1, parent, false)
        return ViewHolder(view)
    }

    override fun getItemCount() = list.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.msg.text = list[position].text
    }
}