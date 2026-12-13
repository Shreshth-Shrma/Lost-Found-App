package com.smartschool.lostandfound.adapter

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.smartschool.lostandfound.R
import com.smartschool.lostandfound.model.Report
import android.graphics.BitmapFactory
import android.widget.ImageView
import com.google.firebase.storage.FirebaseStorage


class ReportAdapter(
    private val reportList: List<Report>,
    private val onItemClick: (Report) -> Unit,

) : RecyclerView.Adapter<ReportAdapter.ReportViewHolder>() {

    class ReportViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {

        val tvType: TextView = itemView.findViewById(R.id.tvType)
        val imgReport: ImageView = itemView.findViewById(R.id.imgReport)
        val tvItemName: TextView = itemView.findViewById(R.id.tvItemName)
        val tvCategory: TextView = itemView.findViewById(R.id.tvCategory)
        val tvLocation: TextView = itemView.findViewById(R.id.tvLocation)
        val tvDate: TextView = itemView.findViewById(R.id.tvDate)
        val tvDescription: TextView = itemView.findViewById(R.id.tvDescription)

    }
//Creates a row view by ussing report_item.xml ccreates a card
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ReportViewHolder {

        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.report_item, parent, false)

        return ReportViewHolder(view)
    }
//Fills the card with a report's name, category, location, date, description, type and image.
    override fun onBindViewHolder(holder: ReportViewHolder, position: Int) {

        val report = reportList[position]

        holder.tvItemName.text = report.itemName
        holder.tvCategory.text = "Category: ${report.category}"
        holder.tvLocation.text = "Location: ${report.location}"
        holder.tvDate.text = "Date: ${report.date}"
        holder.tvDescription.text = report.description
        holder.tvType.text = report.type
        holder.imgReport.setImageResource(android.R.drawable.ic_menu_gallery)

        if (!report.imageUrl.isNullOrBlank()) {

            val imageReference = FirebaseStorage
                .getInstance()
                .getReferenceFromUrl(report.imageUrl)
//requests the image bytes
            imageReference.getBytes(5 * 1024 * 1024)
                .addOnSuccessListener { bytes ->
//bytes are decoded into a bitmap
                    val bitmap = BitmapFactory.decodeByteArray(
                        bytes,
                        0,
                        bytes.size
                    )

                    if (bitmap != null) {
                        holder.imgReport.setImageBitmap(bitmap)
                    }
                }
        }
//label color for lost n found reports
        if (report.type.equals("Lost", ignoreCase = true)) {
            holder.tvType.setBackgroundColor(Color.parseColor("#E53935"))
        } else {
            holder.tvType.setBackgroundColor(Color.parseColor("#43A047"))
        }
        holder.itemView.setOnClickListener {
            onItemClick(report)
        }


    }
//Returns the number of reports in the adapter's list.
    override fun getItemCount(): Int {
        return reportList.size
    }
}