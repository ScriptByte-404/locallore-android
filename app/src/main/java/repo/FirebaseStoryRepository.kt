package repo

import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.suspendCancellableCoroutine
import model.SavedStoryItem
import model.StorySubmission
import model.SubmissionStatus
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.coroutines.resume

/**
 * [StoryRepository] implementation backed by Firebase Realtime Database.
 */
class FirebaseStoryRepository(
    private val databaseProvider: () -> FirebaseDatabase = { FirebaseDatabase.getInstance() }
) : StoryRepository {

    private val db: FirebaseDatabase
        get() = databaseProvider()

    override suspend fun submitStory(
        title: String,
        category: String,
        body: String,
        author: String
    ): Result<String> = suspendCancellableCoroutine { continuation ->
        val now = Date()
        val shortDate = SimpleDateFormat("dd MMM", Locale.getDefault()).format(now)
        val longDate = SimpleDateFormat("dd MMMM", Locale.getDefault()).format(now)

        val ref = db.getReference(NODE_SUBMISSIONS).push()
        val key = ref.key.orEmpty()
        val submission = StorySubmission(
            id = key,
            title = title.trim(),
            category = category,
            body = body.trim(),
            author = author,
            submittedDate = shortDate,
            status = SubmissionStatus.PENDING.name,
            statusDescription = "Submitted $longDate",
            createdAt = now.time
        )

        ref.setValue(submission)
            .addOnSuccessListener {
                if (continuation.isActive) {
                    continuation.resume(Result.success(key))
                }
            }
            .addOnFailureListener { error ->
                if (continuation.isActive) {
                    continuation.resume(Result.failure(error))
                }
            }
    }

    override fun observeSubmissions(): Flow<List<StorySubmission>> = callbackFlow {
        val query = db.getReference(NODE_SUBMISSIONS).orderByChild("createdAt")
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val items = snapshot.children
                    .mapNotNull { child ->
                        child.getValue(StorySubmission::class.java)?.copy(id = child.key.orEmpty())
                    }
                    .reversed()
                trySend(items)
            }

            override fun onCancelled(error: DatabaseError) {
                close(error.toException())
            }
        }
        query.addValueEventListener(listener)

        awaitClose { query.removeEventListener(listener) }
    }

    override fun observeSavedStories(): Flow<List<SavedStoryItem>> = callbackFlow {
        val ref = db.getReference(NODE_SAVED_STORIES)
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val items = snapshot.children
                    .mapNotNull { child ->
                        child.getValue(SavedStoryItem::class.java)?.copy(id = child.key.orEmpty())
                    }
                trySend(items)
            }

            override fun onCancelled(error: DatabaseError) {
                close(error.toException())
            }
        }
        ref.addValueEventListener(listener)

        awaitClose { ref.removeEventListener(listener) }
    }

    override suspend fun saveStory(story: SavedStoryItem): Result<Unit> =
        suspendCancellableCoroutine { continuation ->
            val ref = if (story.id.isNotBlank()) {
                db.getReference(NODE_SAVED_STORIES).child(story.id)
            } else {
                db.getReference(NODE_SAVED_STORIES).push()
            }
            val itemToSave = story.copy(id = ref.key.orEmpty())

            ref.setValue(itemToSave)
                .addOnSuccessListener {
                    if (continuation.isActive) {
                        continuation.resume(Result.success(Unit))
                    }
                }
                .addOnFailureListener { error ->
                    if (continuation.isActive) {
                        continuation.resume(Result.failure(error))
                    }
                }
        }

    override suspend fun removeSavedStory(storyId: String): Result<Unit> =
        suspendCancellableCoroutine { continuation ->
            db.getReference(NODE_SAVED_STORIES)
                .child(storyId)
                .removeValue()
                .addOnSuccessListener {
                    if (continuation.isActive) {
                        continuation.resume(Result.success(Unit))
                    }
                }
                .addOnFailureListener { error ->
                    if (continuation.isActive) {
                        continuation.resume(Result.failure(error))
                    }
                }
        }

    companion object {
        const val NODE_SUBMISSIONS = "submissions"
        const val NODE_SAVED_STORIES = "saved_stories"
    }
}
