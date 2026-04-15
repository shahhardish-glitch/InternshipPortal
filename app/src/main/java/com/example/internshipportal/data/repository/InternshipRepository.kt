package com.example.internshipportal.data.repository

import android.content.Context
import com.example.internshipportal.data.local.AppDatabase
import com.example.internshipportal.data.models.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class InternshipRepository(context: Context) {
    private val database = AppDatabase.getDatabase(context)
    private val internshipDao = database.internshipDao()
    private val userProfileDao = database.userProfileDao()
    private val userAccountDao = database.userAccountDao()
    private val jobApplicationDao = database.jobApplicationDao()
    private val notificationDao = database.notificationDao()
    private val messageDao = database.messageDao()

    val allInternships: Flow<List<Internship>> = internshipDao.getAllInternships()
    val savedInternships: Flow<List<Internship>> = internshipDao.getSavedInternships()
    val appliedJobs: Flow<List<AppliedJobEntity>> = jobApplicationDao.getAppliedJobs()
    val userProfile: Flow<UserProfile?> = userProfileDao.getUserProfile()
    val notifications: Flow<List<NotificationEntity>> = notificationDao.getAllNotifications()
    val allUsers: Flow<List<UserAccount>> = userAccountDao.getAllUsers()

    init {
        CoroutineScope(Dispatchers.IO).launch {
            if (internshipDao.getAllInternships().first().isEmpty()) {
                val jobData = listOf(
                    Triple("Python Developer-AI/ML", "Incipientinfo", "tech"),
                    Triple("Frontend Developer Intern", "Google", "tech"),
                    Triple("UI/UX Designer", "Adobe", "design"),
                    Triple("Digital Marketing", "Meta", "marketing"),
                    Triple("Business Analyst", "Microsoft", "business"),
                    Triple("Finance Intern", "Goldman Sachs", "finance"),
                    Triple("Backend Node.js", "Amazon", "tech"),
                    Triple("Mobile Developer", "Apple", "tech"),
                    Triple("Graphic Designer", "Canva", "design"),
                    Triple("Content Writer", "Medium", "marketing"),
                    Triple("Product Manager", "Uber", "business"),
                    Triple("Audit Intern", "Deloitte", "finance"),
                    Triple("Cloud Architect", "IBM", "tech"),
                    Triple("Cybersecurity Intern", "Cisco", "tech"),
                    Triple("User Researcher", "Airbnb", "design"),
                    Triple("Social Media Manager", "Twitter", "marketing"),
                    Triple("Operations Associate", "FedEx", "business"),
                    Triple("Tax Consultant", "KPMG", "finance"),
                    Triple("Full Stack Developer", "Netflix", "tech"),
                    Triple("Game Developer", "Unity", "tech"),
                    Triple("Brand Identity Designer", "Nike", "design"),
                    Triple("SEO Specialist", "HubSpot", "marketing"),
                    Triple("Human Resources Intern", "LinkedIn", "business"),
                    Triple("Investment Analyst", "J.P. Morgan", "finance"),
                    Triple("Data Scientist", "Spotify", "tech")
                )
                
                val samples = mutableListOf<Internship>()
                for (i in 1..25) {
                    val data = jobData[i-1]
                    samples.add(
                        Internship(
                            id = i.toString(),
                            title = data.first,
                            company = data.second,
                            location = if (i % 2 == 0) "Bangalore, India" else "Mumbai, India",
                            salary = "₹${15000 + (i * 1000)}/mo",
                            category = data.third,
                            description = "Exciting opportunity for a ${data.first} to join our team at ${data.second}.",
                            companyInfo = "${data.second} is a global leader in its industry, focusing on innovation and excellence.",
                            roleOverview = "As a ${data.first}, you will work on impactful projects and grow your skills.",
                            responsibilities = "Contribute to codebase, Collaborate with team, Optimize performance, Write tests",
                            requiredSkills = "Kotlin, Java, Compose, Problem Solving",
                            mustHave = "Relevant education, Portfolio, Learning mindset",
                            benefits = "Insurance, Work-life balance, Mentorship",
                            duration = "6 months",
                            type = "Remote",
                            jobType = "Temporary",
                            pto = true,
                            sickTime = true,
                            pf = i % 3 == 0,
                            education = "Graduation",
                            postedDays = i % 10,
                            isBookmarked = false,
                            gradientStart = "#4A0810",
                            gradientEnd = "#6B0F1A"
                        )
                    )
                }
                internshipDao.insertInternships(samples)
                
                notificationDao.insertNotification(NotificationEntity(title = "Welcome to InternHub! 👋", message = "Start applying to your dream internships today.", time = "Just now", type = "check"))
            }
        }
    }

    suspend fun toggleBookmark(internshipId: String) {
        val internship = internshipDao.getInternshipById(internshipId)
        internship?.let {
            it.isBookmarked = !it.isBookmarked
            internshipDao.updateInternship(it)
        }
    }

    suspend fun registerUser(user: UserAccount) {
        userAccountDao.registerUser(user)
        userProfileDao.insertOrUpdateProfile(
            UserProfile(
                id = 1,
                name = user.fullName,
                email = user.email,
                phone = user.phone,
                college = "",
                designation = user.designation
            )
        )
    }

    suspend fun loginUser(email: String, password: String): Boolean {
        val user = userAccountDao.getUserByEmail(email)
        return if (user != null && user.password == password) {
            userProfileDao.insertOrUpdateProfile(
                UserProfile(
                    id = 1,
                    name = user.fullName,
                    email = user.email,
                    phone = user.phone,
                    college = "",
                    designation = user.designation
                )
            )
            true
        } else {
            false
        }
    }

    suspend fun addInternship(internship: Internship) {
        internshipDao.insertInternship(internship)
    }

    suspend fun updateInternship(internship: Internship) {
        internshipDao.updateInternship(internship)
    }

    suspend fun deleteInternship(internship: Internship) {
        internshipDao.deleteInternship(internship)
    }

    suspend fun deleteUser(user: UserAccount) {
        userAccountDao.deleteUser(user)
    }

    suspend fun applyToJob(internshipId: String) {
        jobApplicationDao.applyToJob(AppliedJobEntity(internshipId, "Applied", "Today"))
        notificationDao.insertNotification(NotificationEntity(
            title = "Application Sent",
            message = "Your application has been successfully sent.",
            time = "Just now",
            type = "briefcase"
        ))
    }

    suspend fun updateJobStatus(internshipId: String, status: String) {
        jobApplicationDao.updateStatus(internshipId, status)
    }

    suspend fun updateProfile(profile: UserProfile) {
        userProfileDao.insertOrUpdateProfile(profile)
    }

    suspend fun markNotificationRead(id: Int) {
        notificationDao.markAsRead(id)
    }

    suspend fun markAllNotificationsRead() {
        notificationDao.markAllAsRead()
    }

    suspend fun deleteNotification(notification: NotificationEntity) {
        notificationDao.deleteNotification(notification)
    }

    fun getMessages(convoId: String): Flow<List<MessageEntity>> = messageDao.getMessagesForConversation(convoId)

    suspend fun sendMessage(convoId: String, text: String) {
        messageDao.insertMessage(MessageEntity(conversationId = convoId, text = text, isMine = true))
    }
}
