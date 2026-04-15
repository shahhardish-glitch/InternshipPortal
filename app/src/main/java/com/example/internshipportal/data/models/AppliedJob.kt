package com.example.internshipportal.data.models

data class AppliedJob(
    val internship: Internship,
    val status: String, // "Applied", "Interviewing", "Offer Received", "Hired", "Not Selected", "No Longer Interested"
    val appliedDate: String
)
