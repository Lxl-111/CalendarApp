package com.example.calendarapp
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import android.widget.LinearLayout
class MonthAdapter(
    private val days: List<DayItem>,
    private val onDayClick: (DayItem) -> Unit
):RecyclerView.Adapter<MonthAdapter.DayViewHolder>(){
    class DayViewHolder(
        val root: View,
        val solarTv: TextView,
        val lunarTv: TextView
    ) : RecyclerView.ViewHolder(root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DayViewHolder {
        val root = LinearLayout(parent.context).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                150
            )
            gravity = Gravity.CENTER
        }
        val solar = TextView(parent.context).apply {
            gravity = Gravity.CENTER
            textSize = 16f
        }
        val lunar = TextView(parent.context).apply {
            gravity = Gravity.CENTER
            textSize = 12f
        }
        root.addView(solar)
        root.addView(lunar)
        return DayViewHolder(root, solar, lunar)
    }
    override fun onBindViewHolder(holder: DayViewHolder, position: Int) {
        val item = days[position]
        holder.solarTv.text = item.day.toString()
        holder.lunarTv.text = LunarUtil.lunarShort(item.year, item.month, item.day)
        holder.root.alpha = if (item.inCurrentMonth) 1f else 0.35f
        holder.root.setOnClickListener {
            if (item.inCurrentMonth){
                onDayClick(item)
            }
        }
    }
    override fun getItemCount() = days.size
    }