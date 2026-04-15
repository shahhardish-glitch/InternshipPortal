package com.example.internshipportal.data.models

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "internships")
data class Internship(
    @PrimaryKey val id: String,
    val title: String,
    val company: String,
    val location: String,
    val salary: String,
    val category: String,
    val description: String,
    val companyInfo: String,
    val roleOverview: String,
    val responsibilities: String, // Room doesn't support lists directly, will use simple string joining for now
    val requiredSkills: String,
    val mustHave: String,
    val benefits: String,
    val duration: String,
    val type: String,
    val jobType: String,
    val pto: Boolean,
    val sickTime: Boolean,
    val pf: Boolean,
    val education: String,
    val postedDays: Int,
    var isBookmarked: Boolean,
    val gradientStart: String,
    val gradientEnd: String
)
