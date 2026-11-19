package com.example.universityapp.data

data class Student(
    val id: Long = 0,
    val name: String,
    val studentId: String,
    val email: String,
    val phone: String,
    val program: String,
    val faculty: String,
    val university: String,
    val year: Int,
    val semester: Int,
    val gpa: Double,
    val avatarUrl: String,
    val bio: String
)

data class Course(
    val id: Long,
    val code: String,
    val title: String,
    val description: String,
    val instructor: String,
    val instructorTitle: String,
    val credits: Int,
    val daysCsv: String,
    val time: String,
    val room: String,
    val seatsTotal: Int,
    val seatsTaken: Int,
    val imageUrl: String,
    val accentHex: String,
    val registered: Boolean
)

data class ScoreItem(
    val id: Long,
    val courseId: Long,
    val title: String,
    val score: Int,
    val max: Int,
    val weight: Int
)

enum class AttendanceStatus { PRESENT, ABSENT }

data class AttendanceRecord(
    val id: Long,
    val courseId: Long,
    val date: Long,
    val status: AttendanceStatus
)

data class Quote(val text: String, val author: String)
