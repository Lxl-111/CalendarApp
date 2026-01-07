package com.example.calendarapp
import android.media.metrics.Event
import android.view.Gravity
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.calendarapp.data.EventEntity
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
class WeekEventAdapter (
    private val onItemClick: (EventEntity) -> Unit,
    private val onItemLongClick: (EventEntity) -> Unit
) : RecyclerView.Adapter<WeekEventAdapter.VH>() {
    private val items = mutableListOf<EventEntity>()
    private val fmt = SimpleDateFormat("MM-dd HH:mm", Locale.getDefault())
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
        val e= items[position]
        holder.tv.text = "${fmt.format(Date(e.startTime))} ${e.title}"
        holder.tv.setOnClickListener { onItemClick(e) }
        holder.tv.setOnLongClickListener { onItemLongClick(e); true }
    }

    override fun getItemCount() = items.size
}