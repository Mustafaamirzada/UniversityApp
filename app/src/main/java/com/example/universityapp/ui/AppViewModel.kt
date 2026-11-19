package com.example.universityapp.ui

import android.app.Application
import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import androidx.lifecycle.AndroidViewModel
import com.example.universityapp.data.AttendanceRecord
import com.example.universityapp.data.Course
import com.example.universityapp.data.ScoreItem
import com.example.universityapp.data.SeedData
import com.example.universityapp.data.Student
import com.example.universityapp.data.UniversityRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import androidx.lifecycle.viewModelScope

class AppViewModel(application: Application) : AndroidViewModel(application) {

    private val repo = UniversityRepository.get(application)
    private val prefs = application.getSharedPreferences("university_prefs", Context.MODE_PRIVATE)

    private val _student = MutableStateFlow<Student?>(null)
    val student: StateFlow<Student?> = _student
    private val _courses = MutableStateFlow<List<Course>>(emptyList())
    val courses: StateFlow<List<Course>> = _courses
    private val _isOnline = MutableStateFlow(true)
    val isOnline: StateFlow<Boolean> = _isOnline
    private val _darkMode = MutableStateFlow<Boolean?>(false)
    val darkMode: StateFlow<Boolean?> = _darkMode
    val onboardingDone: Boolean get() = prefs.getBoolean("onboarding_done", false)

    private val _scores = MutableStateFlow<Map<Long, List<ScoreItem>>>(emptyMap())
    val scores: StateFlow<Map<Long, List<ScoreItem>>> = _scores

    private val _attendance = MutableStateFlow<Map<Long, List<AttendanceRecord>>>(emptyMap())
    val attendance: StateFlow<Map<Long, List<AttendanceRecord>>> = _attendance

    init {
        _student.value = runCatching { repo.getStudent() }.getOrNull()
        _courses.value = runCatching { repo.getCourses() }.getOrDefault(emptyList())
        _isOnline.value = isNetworkAvailable()
        watchNetwork()
        viewModelScope.launch {
            val ids = _courses.value.map { it.id }
            val sc = ids.associateWith { id ->
                runCatching { repo.getScores(id) }.getOrDefault(emptyList())
            }
            val at = ids.associateWith { id ->
                runCatching { repo.getAttendance(id) }.getOrDefault(emptyList())
            }
            _scores.value = sc
            _attendance.value = at
        }
    }

    fun toggleRegister(course: Course) {
        viewModelScope.launch(Dispatchers.IO) {
            runCatching { repo.setRegistered(course.id, !course.registered) }
            val fresh = runCatching { repo.getCourses() }.getOrDefault(courses.value)
            withContext(Dispatchers.Main) {
                _courses.value = fresh
            }
        }
    }

    fun refreshCourses() {
        viewModelScope.launch(Dispatchers.IO) {
            val fresh = runCatching { repo.getCourses() }.getOrDefault(courses.value)
            withContext(Dispatchers.Main) {
                _courses.value = fresh
            }
        }
    }

    fun setDarkMode(enabled: Boolean) {
        _darkMode.value = enabled
        prefs.edit().putBoolean("dark_mode", enabled).apply()
    }

    fun markOnboardingDone() {
        prefs.edit().putBoolean("onboarding_done", true).apply()
    }

    private fun isNetworkAvailable(): Boolean = try {
        val cm = getApplication<Application>()
            .getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val network = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(network) ?: return false
        caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    } catch (_: Exception) {
        false
    }

    private fun watchNetwork() {
        try {
            val cm = getApplication<Application>()
                .getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
            val request = NetworkRequest.Builder()
                .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                .build()
            val callback = object : ConnectivityManager.NetworkCallback() {
                override fun onAvailable(network: Network) {
                    _isOnline.value = true
                }
                override fun onLost(network: Network) {
                    _isOnline.value = isNetworkAvailable()
                }
            }
            cm.registerNetworkCallback(request, callback)
        } catch (_: Exception) {
            // Connectivity monitoring is best-effort only; never crash the app.
        }
    }

    companion object {
        val quotes = SeedData.quotes
        val sliderImages = SeedData.sliderImages
        val universityName = SeedData.UNIVERSITY_NAME
        val campus = SeedData.CAMPUS
    }
}
