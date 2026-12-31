package com.example.locallore.model

import com.google.firebase.database.IgnoreExtraProperties

@IgnoreExtraProperties
data class ReportModel(
    val contentTitle: String = "",
    val reason: String = "",
    val details: String = "",
    val reportedBy: String = "",
    val createdAt: Long = 0L
)