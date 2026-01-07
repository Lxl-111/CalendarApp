package com.example.calendarapp
import android.view.Gravity
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.calendarapp.data.EventEntity
import java.text.SimpleDateFormat
import java.util.*
class SimpleEventAdapter(
    private val onItemClick: (EventEntity) -> Unit,
    private val onItemLongClick: ((EventEntity) -> Unit) ?= null
) : RecyclerView.Adapter<SimpleEventAdapter.VH>() {
    private val items = mutableListOf<EventEntity>()
    private val timeFmt = SimpleDateFormat("HH:mm", Locale.getDefault())
    class VH(val tv: TextView) : RecyclerView.ViewHolder(tv)
    fun submit(list: List<EventEntity>) {
        items.clear()
        items.addAll(list)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val tv = TextView(parent.context)
        tv.layoutParams = ViewGroup.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
        tv.setPadding(24, 24, 24, 24)
        tv.gravity = Gravity.START
        return VH(tv)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val e = items[position]
        holder.tv.text = "${timeFmt.format(Date(e.startTime))} ${e.title}"
        holder.tv.setOnClickListener { onItemClick(e) }
        holder.tv.setOnLongClickListener {
            onItemLongClick?.invoke(e)
            true
        }
    }

    override fun getItemCount() = items.size
}