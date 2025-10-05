package com.nenapiyasa.feemanager.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageButton
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.nenapiyasa.feemanager.R
import com.nenapiyasa.feemanager.data.Student

class StudentAdapter(private val listener: OnStudentClickListener) : 
    ListAdapter<Student, StudentAdapter.StudentViewHolder>(StudentDiffCallback()) {

    interface OnStudentClickListener {
        fun onStudentClicked(student: Student)
        fun onSendReminder(student: Student)
        fun onStudentDeleted(student: Student)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): StudentViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_student, parent, false)
        return StudentViewHolder(view)
    }

    override fun onBindViewHolder(holder: StudentViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class StudentViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvName: TextView = itemView.findViewById(R.id.tvStudentName)
        private val tvPhone: TextView = itemView.findViewById(R.id.tvStudentPhone)
        private val tvStatus: TextView = itemView.findViewById(R.id.tvPaymentStatus)
        private val tvPendingMonths: TextView = itemView.findViewById(R.id.tvPendingMonths)
        private val btnSendReminder: ImageButton = itemView.findViewById(R.id.btnSendReminder)
        private val btnViewDetails: Button = itemView.findViewById(R.id.btnViewDetails)
        private val btnDelete: Button = itemView.findViewById(R.id.btnDelete)

        fun bind(student: Student) {
            tvName.text = student.name
            tvPhone.text = student.phoneNumber
            
            val currentStatus = student.getCurrentMonthStatus()
            tvStatus.text = if (currentStatus) "Paid" else "Pending"
            tvStatus.setTextColor(
                if (currentStatus) 
                    ContextCompat.getColor(itemView.context, android.R.color.holo_green_dark)
                else 
                    ContextCompat.getColor(itemView.context, android.R.color.holo_red_dark)
            )

            val pendingMonths = student.getPendingMonths()
            tvPendingMonths.text = if (pendingMonths.isNotEmpty()) {
                "Pending: ${pendingMonths.size} months"
            } else {
                "All payments cleared"
            }
            tvPendingMonths.setTextColor(
                if (pendingMonths.isNotEmpty()) 
                    ContextCompat.getColor(itemView.context, android.R.color.holo_red_dark)
                else 
                    ContextCompat.getColor(itemView.context, android.R.color.holo_green_dark)
            )

            btnSendReminder.setOnClickListener {
                listener.onSendReminder(student)
            }

            btnViewDetails.setOnClickListener {
                listener.onStudentClicked(student)
            }

            btnDelete.setOnClickListener {
                listener.onStudentDeleted(student)
            }
        }
    }
}

class StudentDiffCallback : DiffUtil.ItemCallback<Student>() {
    override fun areItemsTheSame(oldItem: Student, newItem: Student): Boolean {
        return oldItem.id == newItem.id
    }

    override fun areContentsTheSame(oldItem: Student, newItem: Student): Boolean {
        return oldItem == newItem
    }
}