package repo

import kotlinx.coroutines.flow.Flow
import model.SavedStoryItem
import model.StorySubmission

/**
 * Contract for reading and writing LocalLore stories and bookmarks.
 */
interface StoryRepository {
    suspend fun submitStory(
        title: String,
        category: String,
        body: String,
        author: String = "Claire Bennett"
    ): Result<String>

    fun observeSubmissions(): Flow<List<StorySubmission>>

    fun observeSavedStories(): Flow<List<SavedStoryItem>>

    suspend fun saveStory(story: SavedStoryItem): Result<Unit>

    suspend fun removeSavedStory(storyId: String): Result<Unit>
}
