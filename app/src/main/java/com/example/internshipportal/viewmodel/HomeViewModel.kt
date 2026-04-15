package com.example.internshipportal.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.internshipportal.data.models.*
import com.example.internshipportal.data.repository.InternshipRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class HomeViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = InternshipRepository(application)

    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    private val _locationQuery = MutableStateFlow("")
    val locationQuery = _locationQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow("All")
    val selectedCategory = _selectedCategory.asStateFlow()

    private val _showNotifications = MutableStateFlow(false)
    val showNotifications = _showNotifications.asStateFlow()

    val notifications: StateFlow<List<NotificationEntity>> = repository.notifications
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val unreadNotifCount = notifications.map { list -> list.count { !it.isRead } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val allInternships: StateFlow<List<Internship>> = repository.allInternships
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val filteredInternships = combine(
        allInternships, _searchQuery, _locationQuery, _selectedCategory
    ) { internships, search, location, category ->
        internships.filter { internship ->
            val categoryMatch = category == "All" || internship.category.equals(category, ignoreCase = true)
            val searchMatch = internship.title.contains(search, ignoreCase = true) ||
                    internship.company.contains(search, ignoreCase = true)
            val locationMatch = internship.location.contains(location, ignoreCase = true)
            categoryMatch && searchMatch && locationMatch
        }
    }.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val appliedJobs: StateFlow<List<AppliedJobEntity>> = repository.appliedJobs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val userProfile: StateFlow<UserProfile?> = repository.userProfile
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    // Admin functionality
    val allUsers: StateFlow<List<UserAccount>> = repository.allUsers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun addInternship(internship: Internship) {
        viewModelScope.launch {
            repository.addInternship(internship)
        }
    }

    fun updateInternship(internship: Internship) {
        viewModelScope.launch {
            repository.updateInternship(internship)
        }
    }

    fun deleteInternship(internship: Internship) {
        viewModelScope.launch {
            repository.deleteInternship(internship)
        }
    }

    fun deleteUser(user: UserAccount) {
        viewModelScope.launch {
            repository.deleteUser(user)
        }
    }

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
    }

    fun onLocationQueryChange(query: String) {
        _locationQuery.value = query
    }

    fun onCategorySelected(category: String) {
        _selectedCategory.value = category
    }

    fun onNotificationClick() {
        _showNotifications.value = !_showNotifications.value
    }

    fun onBookmarkClick(internshipId: String) {
        viewModelScope.launch {
            repository.toggleBookmark(internshipId)
        }
    }

    suspend fun loginUser(email: String, password: String): Boolean {
        return repository.loginUser(email, password)
    }

    fun registerUser(fullName: String, email: String, phone: String, password: String, designation: String = "Student") {
        viewModelScope.launch {
            repository.registerUser(UserAccount(fullName = fullName, email = email, phone = phone, password = password, designation = designation))
        }
    }

    fun applyToJob(internshipId: String) {
        viewModelScope.launch {
            repository.applyToJob(internshipId)
        }
    }

    fun updateJobStatus(internshipId: String, status: String) {
        viewModelScope.launch {
            repository.updateJobStatus(internshipId, status)
        }
    }

    fun updateProfile(profile: UserProfile) {
        viewModelScope.launch {
            repository.updateProfile(profile)
        }
    }

    fun markAsRead(id: Int) {
        viewModelScope.launch {
            repository.markNotificationRead(id)
        }
    }

    fun markAllRead() {
        viewModelScope.launch {
            repository.markAllNotificationsRead()
        }
    }

    fun deleteNotification(notification: NotificationEntity) {
        viewModelScope.launch {
            repository.deleteNotification(notification)
        }
    }

    fun getMessages(convoId: String) = repository.getMessages(convoId)

    fun sendMessage(convoId: String, text: String) {
        viewModelScope.launch {
            repository.sendMessage(convoId, text)
        }
    }
}
