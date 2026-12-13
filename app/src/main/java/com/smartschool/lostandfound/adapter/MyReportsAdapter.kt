package com.smartschool.lostandfound.adapter

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.smartschool.lostandfound.R
import com.smartschool.lostandfound.model.Report
import android.widget.Button


class MyReportsAdapter(
    private val reportList: List<Report>,
    private val onItemClick: (Report) -> Unit,
//    private val onEditClick: (Report) -> Unit,
    private val onDeleteClick: (Report) -> Unit

    ) : RecyclerView.Adapter<MyReportsAdapter.ReportViewHolder>() {

    class ReportViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {

        val tvType: TextView = itemView.findViewById(R.id.tvType)
        val tvItemName: TextView = itemView.findViewById(R.id.tvItemName)
        val tvCategory: TextView = itemView.findViewById(R.id.tvCategory)
        val tvLocation: TextView = itemView.findViewById(R.id.tvLocation)
        val tvDate: TextView = itemView.findViewById(R.id.tvDate)
        val tvDescription: TextView = itemView.findViewById(R.id.tvDescription)

//        val btnEdit: Button = itemView.findViewById(R.id.btnEdit)

        val btnDelete: Button = itemView.findViewById(R.id.btnDelete)

    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ReportViewHolder {

        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.my_report_item, parent, false)

        return ReportViewHolder(view)
    }

    override fun onBindViewHolder(holder: ReportViewHolder, position: Int) {

        val report = reportList[position]

        holder.tvItemName.text = report.itemName
        holder.tvCategory.text = "Category: ${report.category}"
        holder.tvLocation.text = "Location: ${report.location}"
        holder.tvDate.text = "Date: ${report.date}"
        holder.tvDescription.text = report.description
        holder.tvType.text = report.type

        if (report.type.equals("Lost", ignoreCase = true)) {
            holder.tvType.setBackgroundColor(Color.parseColor("#E53935"))
        } else {
            holder.tvType.setBackgroundColor(Color.parseColor("#43A047"))
        }
        holder.itemView.setOnClickListener {
            onItemClick(report)
        }

//        holder.btnEdit.setOnClickListener {
//            onEditClick(report)
//        }

        holder.btnDelete.setOnClickListener {
            onDeleteClick(report)
        }


    }

    override fun getItemCount(): Int {
        return reportList.size
    }
}