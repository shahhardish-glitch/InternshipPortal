package com.example.internshipportal.data.local

import androidx.room.*
import com.example.internshipportal.data.models.*
import kotlinx.coroutines.flow.Flow

@Dao
interface InternshipDao {
    @Query("SELECT * FROM internships")
    fun getAllInternships(): Flow<List<Internship>>

    @Query("SELECT * FROM internships WHERE id = :id")
    suspend fun getInternshipById(id: String): Internship?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertInternships(internships: List<Internship>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertInternship(internship: Internship)

    @Update
    suspend fun updateInternship(internship: Internship)

    @Delete
    suspend fun deleteInternship(internship: Internship)

    @Query("SELECT * FROM internships WHERE isBookmarked = 1")
    fun getSavedInternships(): Flow<List<Internship>>
}

@Dao
interface UserProfileDao {
    @Query("SELECT * FROM user_profile WHERE id = 1")
    fun getUserProfile(): Flow<UserProfile?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateProfile(profile: UserProfile)
}

@Dao
interface UserAccountDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun registerUser(user: UserAccount)

    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    suspend fun getUserByEmail(email: String): UserAccount?

    @Query("SELECT * FROM users")
    fun getAllUsers(): Flow<List<UserAccount>>

    @Delete
    suspend fun deleteUser(user: UserAccount)
}

@Dao
interface JobApplicationDao {
    @Query("SELECT * FROM applied_jobs")
    fun getAppliedJobs(): Flow<List<AppliedJobEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun applyToJob(application: AppliedJobEntity)

    @Query("UPDATE applied_jobs SET status = :status WHERE internshipId = :id")
    suspend fun updateStatus(id: String, status: String)
}

@Dao
interface NotificationDao {
    @Query("SELECT * FROM notifications ORDER BY id DESC")
    fun getAllNotifications(): Flow<List<NotificationEntity>>

    @Query("UPDATE notifications SET isRead = 1 WHERE id = :id")
    suspend fun markAsRead(id: Int)

    @Query("UPDATE notifications SET isRead = 1")
    suspend fun markAllAsRead()

    @Delete
    suspend fun deleteNotification(notification: NotificationEntity)

    @Insert
    suspend fun insertNotification(notification: NotificationEntity)
}

@Dao
interface MessageDao {
    @Query("SELECT * FROM messages WHERE conversationId = :convoId ORDER BY timestamp ASC")
    fun getMessagesForConversation(convoId: String): Flow<List<MessageEntity>>

    @Insert
    suspend fun insertMessage(message: MessageEntity)
}
