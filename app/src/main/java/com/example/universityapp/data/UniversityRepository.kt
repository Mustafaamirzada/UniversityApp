package com.example.universityapp.data

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import java.util.Calendar

class UniversityRepository private constructor(context: Context) {

    private val db: SQLiteDatabase =
        DbHelper(context.applicationContext).writableDatabase

    // ---------- Student ----------

    fun getStudent(): Student {
        db.rawQuery("SELECT * FROM student LIMIT 1", null).use { c ->
            if (c.moveToFirst()) {
                return Student(
                    id = c.getLong(c.getColumnIndexOrThrow("id")),
                    name = c.getString(c.getColumnIndexOrThrow("name")),
                    studentId = c.getString(c.getColumnIndexOrThrow("studentId")),
                    email = c.getString(c.getColumnIndexOrThrow("email")),
                    phone = c.getString(c.getColumnIndexOrThrow("phone")),
                    program = c.getString(c.getColumnIndexOrThrow("program")),
                    faculty = c.getString(c.getColumnIndexOrThrow("faculty")),
                    university = c.getString(c.getColumnIndexOrThrow("university")),
                    year = c.getInt(c.getColumnIndexOrThrow("year")),
                    semester = c.getInt(c.getColumnIndexOrThrow("semester")),
                    gpa = c.getDouble(c.getColumnIndexOrThrow("gpa")),
                    avatarUrl = c.getString(c.getColumnIndexOrThrow("avatarUrl")),
                    bio = c.getString(c.getColumnIndexOrThrow("bio"))
                )
            }
        }
        throw IllegalStateException("Student row missing")
    }

    // ---------- Courses ----------

    fun getCourses(): List<Course> {
        val out = mutableListOf<Course>()
        db.rawQuery("SELECT * FROM courses ORDER BY code", null).use { c ->
            while (c.moveToNext()) out += courseFrom(c)
        }
        return out
    }

    fun getCourse(id: Long): Course? =
        db.rawQuery("SELECT * FROM courses WHERE id = ?", arrayOf(id.toString())).use { c ->
            if (c.moveToFirst()) courseFrom(c) else null
        }

    fun setRegistered(courseId: Long, registered: Boolean) {
        val seatsDelta = if (registered) 1 else -1
        db.execSQL(
            "UPDATE courses SET registered = ?, seatsTaken = MAX(0, MIN(seatsTotal, seatsTaken + ?)) WHERE id = ?",
            arrayOf(if (registered) 1 else 0, seatsDelta, courseId)
        )
    }

    private fun courseFrom(c: android.database.Cursor): Course {
        fun col(name: String) = c.getColumnIndexOrThrow(name)
        return Course(
            id = c.getLong(col("id")),
            code = c.getString(col("code")),
            title = c.getString(col("title")),
            description = c.getString(col("description")),
            instructor = c.getString(col("instructor")),
            instructorTitle = c.getString(col("instructorTitle")),
            credits = c.getInt(col("credits")),
            daysCsv = c.getString(col("daysCsv")),
            time = c.getString(col("time")),
            room = c.getString(col("room")),
            seatsTotal = c.getInt(col("seatsTotal")),
            seatsTaken = c.getInt(col("seatsTaken")),
            imageUrl = c.getString(col("imageUrl")),
            accentHex = c.getString(col("accentHex")),
            registered = c.getInt(col("registered")) == 1
        )
    }

    // ---------- Scores ----------

    fun getScores(courseId: Long): List<ScoreItem> {
        val out = mutableListOf<ScoreItem>()
        db.rawQuery(
            "SELECT * FROM scores WHERE courseId = ? ORDER BY id",
            arrayOf(courseId.toString())
        ).use { c ->
            while (c.moveToNext()) {
                out += ScoreItem(
                    id = c.getLong(c.getColumnIndexOrThrow("id")),
                    courseId = c.getLong(c.getColumnIndexOrThrow("courseId")),
                    title = c.getString(c.getColumnIndexOrThrow("title")),
                    score = c.getInt(c.getColumnIndexOrThrow("score")),
                    max = c.getInt(c.getColumnIndexOrThrow("max")),
                    weight = c.getInt(c.getColumnIndexOrThrow("weight"))
                )
            }
        }
        return out
    }

    // ---------- Attendance ----------

    fun getAttendance(courseId: Long): List<AttendanceRecord> {
        val out = mutableListOf<AttendanceRecord>()
        db.rawQuery(
            "SELECT * FROM attendance WHERE courseId = ? ORDER BY date",
            arrayOf(courseId.toString())
        ).use { c ->
            while (c.moveToNext()) {
                out += AttendanceRecord(
                    id = c.getLong(c.getColumnIndexOrThrow("id")),
                    courseId = c.getLong(c.getColumnIndexOrThrow("courseId")),
                    date = c.getLong(c.getColumnIndexOrThrow("date")),
                    status = if (c.getInt(c.getColumnIndexOrThrow("status")) == 1)
                        AttendanceStatus.PRESENT else AttendanceStatus.ABSENT
                )
            }
        }
        return out
    }

    companion object {
        @Volatile private var instance: UniversityRepository? = null

        fun get(context: Context): UniversityRepository =
            instance ?: synchronized(this) {
                instance ?: UniversityRepository(context).also { instance = it }
            }
    }

    private class DbHelper(context: Context) :
        SQLiteOpenHelper(context, "university.db", null, 1) {

        override fun onCreate(db: SQLiteDatabase) = seed(db)

        override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
            db.execSQL("DROP TABLE IF EXISTS student")
            db.execSQL("DROP TABLE IF EXISTS courses")
            db.execSQL("DROP TABLE IF EXISTS scores")
            db.execSQL("DROP TABLE IF EXISTS attendance")
            onCreate(db)
        }

        private fun seed(db: SQLiteDatabase) {
            val s = SeedData.student
            db.execSQL(
                """CREATE TABLE student (
                    id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT, studentId TEXT,
                    email TEXT, phone TEXT, program TEXT, faculty TEXT, university TEXT,
                    year INTEGER, semester INTEGER, gpa REAL, avatarUrl TEXT, bio TEXT)"""
            )
            db.execSQL(
                """CREATE TABLE courses (
                    id INTEGER PRIMARY KEY, code TEXT, title TEXT, description TEXT,
                    instructor TEXT, instructorTitle TEXT, credits INTEGER, daysCsv TEXT,
                    time TEXT, room TEXT, seatsTotal INTEGER, seatsTaken INTEGER,
                    imageUrl TEXT, accentHex TEXT, registered INTEGER)"""
            )
            db.execSQL(
                """CREATE TABLE scores (
                    id INTEGER PRIMARY KEY, courseId INTEGER, title TEXT,
                    score INTEGER, max INTEGER, weight INTEGER)"""
            )
            db.execSQL(
                """CREATE TABLE attendance (
                    id INTEGER PRIMARY KEY AUTOINCREMENT, courseId INTEGER,
                    date INTEGER, status INTEGER)"""
            )

            db.insert(
                "student", null,
                ContentValues().apply {
                    put("name", s.name); put("studentId", s.studentId)
                    put("email", s.email); put("phone", s.phone)
                    put("program", s.program); put("faculty", s.faculty)
                    put("university", s.university); put("year", s.year)
                    put("semester", s.semester); put("gpa", s.gpa)
                    put("avatarUrl", s.avatarUrl); put("bio", s.bio)
                }
            )

            SeedData.courses.forEach { course ->
                db.insert(
                    "courses", null,
                    ContentValues().apply {
                        put("id", course.id); put("code", course.code); put("title", course.title)
                        put("description", course.description); put("instructor", course.instructor)
                        put("instructorTitle", course.instructorTitle); put("credits", course.credits)
                        put("daysCsv", course.daysCsv); put("time", course.time); put("room", course.room)
                        put("seatsTotal", course.seatsTotal); put("seatsTaken", course.seatsTaken)
                        put("imageUrl", course.imageUrl); put("accentHex", course.accentHex)
                        put("registered", if (course.registered) 1 else 0)
                    }
                )
                course.let {
                    SeedData.scoresFor(course.id).forEach { sc ->
                        db.insert(
                            "scores", null,
                            ContentValues().apply {
                                put("id", sc.id); put("courseId", sc.courseId)
                                put("title", sc.title); put("score", sc.score)
                                put("max", sc.max); put("weight", sc.weight)
                            }
                        )
                    }
                }
                generateAttendance(db, course)
            }
        }

        // Deterministic semester attendance: sessions on the course days for the
        // last 12 weeks, with a stable pattern of absences.
        private fun generateAttendance(db: SQLiteDatabase, course: Course) {
            val days = course.daysCsv.split(",")
                .mapNotNull { dayNameToCalendar(it.trim()) }
            if (days.isEmpty()) return
            val cal = Calendar.getInstance()
            cal.set(Calendar.HOUR_OF_DAY, 9)
            cal.set(Calendar.MINUTE, 0)
            cal.set(Calendar.SECOND, 0)
            cal.set(Calendar.MILLISECOND, 0)
            var id = course.id * 10_000L
            for (week in 12 downTo 0) {
                for (day in days) {
                    val probe = cal.clone() as Calendar
                    probe.add(Calendar.WEEK_OF_YEAR, -week)
                    probe.set(Calendar.DAY_OF_WEEK, day)
                    if (probe.timeInMillis > System.currentTimeMillis()) continue
                    // Stable pseudo-random absence pattern (~15% absent)
                    val seedVal = (probe.get(Calendar.DAY_OF_YEAR) * 7 + course.id.toInt() * 13)
                    val absent = seedVal % 13 == 0
                    db.insert(
                        "attendance", null,
                        ContentValues().apply {
                            put("id", id++)
                            put("courseId", course.id)
                            put("date", probe.timeInMillis)
                            put("status", if (absent) 0 else 1)
                        }
                    )
                }
            }
        }

        private fun dayNameToCalendar(name: String): Int? = when (name.uppercase()) {
            "SUN" -> Calendar.SUNDAY
            "MON" -> Calendar.MONDAY
            "TUE" -> Calendar.TUESDAY
            "WED" -> Calendar.WEDNESDAY
            "THU" -> Calendar.THURSDAY
            "FRI" -> Calendar.FRIDAY
            "SAT" -> Calendar.SATURDAY
            else -> null
        }
    }
}
