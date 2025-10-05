package com.nenapiyasa.feemanager.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.text.SimpleDateFormat
import java.util.*

@Entity(tableName = "students")
data class Student(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val phoneNumber: String,
    val monthlyFee: Double = 1200.0,
    val registrationDate: String = getCurrentDate(),
    var paymentHistory: List<PaymentRecord> = emptyList()
) {
    fun getPendingMonths(): List<String> {
        return paymentHistory.filter { !it.isPaid }.map { it.month }
    }
    
    fun getCurrentMonthStatus(): Boolean {
        val currentMonth = SimpleDateFormat("MMM yyyy", Locale.getDefault()).format(Date())
        return paymentHistory.find { it.month == currentMonth }?.isPaid ?: false
    }
    
    companion object {
        private fun getCurrentDate(): String {
            return SimpleDateFormat("dd-MM-yyyy", Locale.getDefault()).format(Date())
        }
    }
}

data class PaymentRecord(
    val month: String,
    val amount: Double,
    val isPaid: Boolean,
    val paymentDate: String? = null
)