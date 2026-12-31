
package com.example.locallore.repo

import com.example.locallore.model.ReportModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase

class ReportRepoImpl(
    private val database: FirebaseDatabase = FirebaseDatabase.getInstance(),
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
) : ReportRepo {

    override fun submitReport(
        report: ReportModel,
        callback: (Boolean, String) -> Unit
    ) {
        val userId = auth.currentUser?.uid

        if (userId == null) {
            callback(false, "Please log in before submitting a report.")
            return
        }

        val reportId = database.getReference("reports").push().key

        if (reportId == null) {
            callback(false, "Unable to create report. Please try again.")
            return
        }

        val reportToSave = report.copy(
            reportedBy = userId,
            createdAt = System.currentTimeMillis()
        )

        database.getReference("reports")
            .child(reportId)
            .setValue(reportToSave)
            .addOnSuccessListener {
                callback(true, "Report submitted successfully.")
            }
            .addOnFailureListener { error ->
                callback(false, error.message ?: "Report submission failed.")
            }
    }
}
