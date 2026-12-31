package com.example.locallore.repo

import com.example.locallore.model.ReportModel

interface ReportRepo {
    fun submitReport(
        report: ReportModel,
        callback: (Boolean, String) -> Unit
    )
}
