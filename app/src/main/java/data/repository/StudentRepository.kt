package com.nenapiyasa.feemanager.repository

import com.nenapiyasa.feemanager.data.Student
import com.nenapiyasa.feemanager.data.StudentDao
import kotlinx.coroutines.flow.Flow

class StudentRepository(private val studentDao: StudentDao) {
    fun getAllStudents(): Flow<List<Student>> = studentDao.getAllStudents()
    
    suspend fun addStudent(student: Student) {
        studentDao.insertStudent(student)
    }

    suspend fun updateStudent(student: Student) {
        studentDao.updateStudent(student)
    }

    suspend fun deleteStudent(student: Student) {
        studentDao.deleteStudent(student)
    }
    
    fun getStudentById(studentId: Long): Flow<Student?> {
        return studentDao.getStudentById(studentId)
    }
}