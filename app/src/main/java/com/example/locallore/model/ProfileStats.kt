package com.example.locallore.model

import androidx.annotation.DrawableRes
import kotlinx.coroutines.delay

/** Data class representing profile statistics for a user. */
data class ProfileStats(
    val userId: String = "",
    val submittedCount: Int = 0,
    val savedCount: Int = 0,
    val commentsCount: Int = 0
)

/** User profile model containing personal info, role, and stats. */
data class UserProfile(
    val id: String,
    val name: String,
    val email: String,
    val role: String,
    @DrawableRes val avatarRes: Int? = null,
    val avatarUrl: String? = null,
    val isAdmin: Boolean = false,
    val stats: ProfileStats = ProfileStats(userId = id)
)

/** Interface for observing live profile stats updates. */
interface ProfileStatsRepo {
    fun observeProfileStats(
        userId: String,
        callback: (Boolean, String, ProfileStats?) -> Unit
    ): () -> Unit
}

/** Complete repository contract for retrieving and managing user and admin profiles. */
interface ProfileRepository : ProfileStatsRepo {
    suspend fun getProfile(userId: String): UserProfile?
    suspend fun getAdminProfile(adminId: String): UserProfile?
    suspend fun updateProfile(profile: UserProfile): Boolean
}

/** Temporary in-memory repository implementation providing mock data for User & Admin profiles. */
class FakeProfileRepository : ProfileRepository {
    private val profiles = mutableMapOf(
        "user_1" to UserProfile(
            id = "user_1",
            name = "Claire Bennett",
            email = "claire.bennett@example.com",
            role = "Contributor",
            isAdmin = false,
            stats = ProfileStats("user_1", submittedCount = 3, savedCount = 2, commentsCount = 12)
        ),
        "admin_1" to UserProfile(
            id = "admin_1",
            name = "Arthur Hayes",
            email = "arthur.hayes@example.com",
            role = "Community curator",
            isAdmin = true,
            stats = ProfileStats("admin_1", submittedCount = 15, savedCount = 8, commentsCount = 42)
        )
    )

    override suspend fun getProfile(userId: String): UserProfile? {
        delay(150)
        return profiles[userId] ?: profiles["user_1"]
    }

    override suspend fun getAdminProfile(adminId: String): UserProfile? {
        delay(150)
        return profiles[adminId] ?: profiles["admin_1"]
    }

    override suspend fun updateProfile(profile: UserProfile): Boolean {
        delay(150)
        profiles[profile.id] = profile
        return true
    }

    override fun observeProfileStats(
        userId: String,
        callback: (Boolean, String, ProfileStats?) -> Unit
    ): () -> Unit {
        val profile = profiles[userId] ?: profiles["user_1"]
        if (profile != null) {
            callback(true, "Success", profile.stats)
        } else {
            callback(false, "User not found", null)
        }
        return { /* Unsubscribe listener handle */ }
    }
}