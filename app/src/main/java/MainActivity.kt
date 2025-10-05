package com.nenapiyasa.feemanager

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.nenapiyasa.feemanager.adapter.StudentAdapter
import com.nenapiyasa.feemanager.data.PaymentRecord
import com.nenapiyasa.feemanager.data.Student
import com.nenapiyasa.feemanager.data.StudentDatabase
import com.nenapiyasa.feemanager.databinding.ActivityMainBinding
import com.nenapiyasa.feemanager.repository.StudentRepository
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class MainActivity : AppCompatActivity(), StudentAdapter.OnStudentClickListener {
    
    private lateinit var binding: ActivityMainBinding
    private lateinit var studentRepository: StudentRepository
    private lateinit var adapter: StudentAdapter
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        // Initialize database
        val database = StudentDatabase.getInstance(this)
        studentRepository = StudentRepository(database.studentDao())
        
        setupRecyclerView()
        setupClickListeners()
        loadStudents()
    }
    
    private fun setupRecyclerView() {
        adapter = StudentAdapter(this)
        binding.recyclerViewStudents.adapter = adapter
        binding.recyclerViewStudents.layoutManager = LinearLayoutManager(this)
    }
    
    private fun setupClickListeners() {
        binding.btnAddStudent.setOnClickListener {
            showAddStudentDialog()
        }
        
        binding.btnSendReminders.setOnClickListener {
            sendBulkWhatsAppReminders()
        }
    }
    
    private fun showAddStudentDialog() {
        val dialog = AddStudentDialogFragment()
        dialog.onStudentAdded = { name, phone ->
            lifecycleScope.launch {
                val newStudent = Student(
                    name = name,
                    phoneNumber = phone,
                    paymentHistory = generatePaymentHistory()
                )
                studentRepository.addStudent(newStudent)
                Toast.makeText(this@MainActivity, "Student added successfully", Toast.LENGTH_SHORT).show()
            }
        }
        dialog.show(supportFragmentManager, "AddStudentDialog")
    }
    
    private fun generatePaymentHistory(): List<PaymentRecord> {
        val history = mutableListOf<PaymentRecord>()
        val calendar = Calendar.getInstance()
        val dateFormat = SimpleDateFormat("MMM yyyy", Locale.getDefault())
        
        // Generate last 6 months history
        for (i in 5 downTo 0) {
            calendar.time = Date()
            calendar.add(Calendar.MONTH, -i)
            val month = dateFormat.format(calendar.time)
            history.add(PaymentRecord(month, 1200.0, false))
        }
        
        return history
    }
    
    private fun sendBulkWhatsAppReminders() {
        lifecycleScope.launch {
            studentRepository.getAllStudents().collect { students ->
                val pendingStudents = students.filter { !it.getCurrentMonthStatus() }
                if (pendingStudents.isEmpty()) {
                    Toast.makeText(this@MainActivity, "No pending payments found", Toast.LENGTH_SHORT).show()
                } else {
                    var sentCount = 0
                    pendingStudents.forEach { student ->
                        sendIndividualWhatsAppMessage(student)
                        sentCount++
                        // Small delay to avoid overwhelming the system
                        kotlinx.coroutines.delay(500)
                    }
                    Toast.makeText(this@MainActivity, "Reminders sent to $sentCount students", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
    
    private fun sendIndividualWhatsAppMessage(student: Student) {
        val pendingMonths = student.getPendingMonths()
        val pendingText = if (pendingMonths.isNotEmpty()) {
            " for months: ${pendingMonths.joinToString(", ")}"
        } else {
            " for this month"
        }
        
        val message = "This is to notify you that your payment of LKR.${student.monthlyFee} is pending${pendingText}. Please make it clear as soon as possible. Regards - [Nena Piyasa Higher Education Institute]"
        
        try {
            // Format phone number for Sri Lanka (remove leading 0, add country code)
            val formattedPhone = if (student.phoneNumber.startsWith("0")) {
                "94${student.phoneNumber.substring(1)}"
            } else {
                student.phoneNumber
            }
            
            val intent = Intent(Intent.ACTION_VIEW)
            intent.data = Uri.parse("https://api.whatsapp.com/send?phone=$formattedPhone&text=${Uri.encode(message)}")
            startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(this, "WhatsApp not installed for ${student.name}", Toast.LENGTH_SHORT).show()
        }
    }
    
    private fun loadStudents() {
        lifecycleScope.launch {
            studentRepository.getAllStudents().collect { students ->
                adapter.submitList(students)
            }
        }
    }
    
    // StudentAdapter callbacks
    override fun onStudentClicked(student: Student) {
        Toast.makeText(this, "View details for ${student.name} - Coming Soon!", Toast.LENGTH_SHORT).show()
    }
    
    override fun onSendReminder(student: Student) {
        sendIndividualWhatsAppMessage(student)
    }
    
    override fun onStudentDeleted(student: Student) {
        lifecycleScope.launch {
            studentRepository.deleteStudent(student)
            Toast.makeText(this@MainActivity, "${student.name} deleted", Toast.LENGTH_SHORT).show()
        }
    }
}