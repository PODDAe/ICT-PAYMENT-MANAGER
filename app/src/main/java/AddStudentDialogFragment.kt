package com.nenapiyasa.feemanager

import android.app.AlertDialog
import android.app.Dialog
import android.os.Bundle
import android.widget.EditText
import android.widget.Toast
import androidx.fragment.app.DialogFragment

class AddStudentDialogFragment : DialogFragment() {
    
    var onStudentAdded: ((String, String) -> Unit)? = null
    
    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val builder = AlertDialog.Builder(requireActivity())
        val inflater = requireActivity().layoutInflater
        val view = inflater.inflate(R.layout.dialog_add_student, null)
        
        val etName = view.findViewById<EditText>(R.id.etStudentName)
        val etPhone = view.findViewById<EditText>(R.id.etStudentPhone)
        
        builder.setView(view)
            .setTitle("Add New Student")
            .setPositiveButton("Add") { dialog, which ->
                val name = etName.text.toString().trim()
                val phone = etPhone.text.toString().trim()
                
                if (name.isNotEmpty() && phone.isNotEmpty()) {
                    if (phone.length == 10 && phone.startsWith("07")) {
                        onStudentAdded?.invoke(name, phone)
                    } else {
                        Toast.makeText(requireContext(), "Please enter a valid phone number (07XXXXXXXX)", Toast.LENGTH_SHORT).show()
                    }
                } else {
                    Toast.makeText(requireContext(), "Please fill all fields", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancel") { dialog, which ->
                dialog.dismiss()
            }
        
        return builder.create()
    }
}