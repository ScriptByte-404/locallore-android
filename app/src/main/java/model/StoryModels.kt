package model

enum class SubmissionStatus {
    PENDING,
    APPROVED,
    REJECTED
}

/**
 * Firestore-compatible model representing a user's submitted story.
 * Default values allow Firebase Firestore's no-argument deserialization.
 */
data class StorySubmission(
    val id: String = "",
    val title: String = "",
    val category: String = "",
    val body: String = "",
    val author: String = "Claire Bennett",
    val submittedDate: String = "",
    val status: String = SubmissionStatus.PENDING.name,
    val statusDescription: String = "Submitted for review",
    val rejectionNote: String? = null,
    val imageKey: String = "sunday_mornings",
    val createdAt: Long = System.currentTimeMillis()
) {
    fun statusEnum(): SubmissionStatus =
        runCatching { SubmissionStatus.valueOf(status) }.getOrDefault(SubmissionStatus.PENDING)
}

/**
 * Firestore-compatible model representing a bookmarked story.
 */
data class SavedStoryItem(
    val id: String = "",
    val category: String = "",
    val title: String = "",
    val location: String = "",
    val readTime: String = "",
    val imageKey: String = "old_stone_mill"
)
