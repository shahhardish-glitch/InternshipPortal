package com.example.internshipportal.data.models

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profile")
data class UserProfile(
    @PrimaryKey val id: Int = 1,
    val name: String = "John Doe",
    val email: String = "john.doe@example.com",
    val phone: String = "+91 98765 43210",
    val college: String = "Stanford University",
    val designation: String = "Student", // New field
    val resumePath: String? = null
)

@Entity(tableName = "users")
data class UserAccount(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val fullName: String,
    val email: String,
    val phone: String,
    val password: String,
    val role: String = "student", // "student" or "admin"
    val designation: String = "Student", // New field
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "applied_jobs")
data class AppliedJobEntity(
    @PrimaryKey val internshipId: String,
    val status: String, // "Applied", "Interviewing", "Offer Received", "Hired", "Not Selected"
    val appliedDate: String
)

@Entity(tableName = "notifications")
data class NotificationEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val message: String,
    val time: String,
    val type: String, // "briefcase", "message", "check"
    val isRead: Boolean = false
)

@Entity(tableName = "messages")
data class MessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val conversationId: String,
    val text: String,
    val isMine: Boolean,
    val timestamp: Long = System.currentTimeMillis()
)
