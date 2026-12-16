package com.example.locallore.view.admin

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.locallore.R
import com.example.locallore.view.components.LL
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/* ───────────────────────── Data ───────────────────────── */

enum class QueueStatus(val label: String) { Pending("Pending"), Approved("Approved"), Rejected("Rejected") }

data class QueueStory(
    val id: String,
    val title: String,
    val author: String,
    val date: String,                       // short date on queue cards, e.g. "25 Nov"
    val category: String,
    val location: String,
    val fullDate: String = date,            // detail screen, e.g. "25 November 2026"
    val readTime: String = "3 min read",
    val body: String = "",
    val status: QueueStatus = QueueStatus.Pending,
    val awaitingReview: Boolean = false,    // pending card shows "Awaiting review" beside the badge
    val note: String? = null,               // reviewer's note, shown on rejected stories
    @DrawableRes val imageRes: Int? = null,
    @DrawableRes val authorAvatarRes: Int? = null
)

data class QueueUiState(
    val stories: List<QueueStory> = emptyList(),
    val selectedTab: QueueStatus = QueueStatus.Pending,
    val isLoading: Boolean = true,
    val error: String? = null
)

/**
 * The ONLY thing you replace when the database is ready.
 * Implement this with Room / Firebase / your API and pass it to ReviewQueueViewModel.
 */
interface QueueRepository {
    suspend fun loadStories(): List<QueueStory>
    suspend fun setStatus(id: String, status: QueueStatus, note: String?)
}

/** Temporary in-memory data so the screens work before the database exists. */
class FakeQueueRepository : QueueRepository {
    private var data = queueSamples

    override suspend fun loadStories(): List<QueueStory> {
        delay(150)
        return data
    }

    override suspend fun setStatus(id: String, status: QueueStatus, note: String?) {
        delay(100)
        val target = data.first { it.id == id }
        // The changed story goes to the top of its new tab, like in the designs.
        data = listOf(target.copy(status = status, note = note, awaitingReview = false)) +
                data.filter { it.id != id }
    }
}

class ReviewQueueViewModel(
    private val repository: QueueRepository = FakeQueueRepository()
) : ViewModel() {

    private val _state = MutableStateFlow(QueueUiState())
    val state: StateFlow<QueueUiState> = _state.asStateFlow()

    init { refresh() }

    fun refresh() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            try {
                val stories = repository.loadStories()
                _state.update { it.copy(stories = stories, isLoading = false) }
            } catch (e: Exception) {
                _state.update { it.copy(isLoading = false, error = e.message ?: "Something went wrong") }
            }
        }
    }

    fun selectTab(tab: QueueStatus) = _state.update { it.copy(selectedTab = tab) }
    fun approve(id: String) = change(id, QueueStatus.Approved, null)
    fun reject(id: String, note: String?) = change(id, QueueStatus.Rejected, note?.trim()?.takeIf { it.isNotEmpty() })

    private fun change(id: String, status: QueueStatus, note: String?) {
        viewModelScope.launch {
            try {
                repository.setStatus(id, status, note)
                refresh()
            } catch (e: Exception) {
                _state.update { it.copy(error = e.message ?: "Something went wrong") }
            }
        }
    }
}

/* ───────────────────── Review queue ───────────────────── */

private val NoteBackground = Color(0xFFFBF1E6)

@Composable
fun AdminReviewQueueScreen(
    stories: List<QueueStory>,
    selectedTab: QueueStatus = QueueStatus.Pending,
    isLoading: Boolean = false,
    error: String? = null,
    onTabSelected: (QueueStatus) -> Unit = {},
    onOpenStory: (QueueStory) -> Unit = {},
    onApprove: (QueueStory) -> Unit = {},
    onReject: (QueueStory, String) -> Unit = { _, _ -> },
    onProfileClick: () -> Unit = {}
) {
    val visible = stories.filter { it.status == selectedTab }
    var rejecting by remember { mutableStateOf<QueueStory?>(null) }

    rejecting?.let { story ->
        RejectDialog(
            onConfirm = { note -> onReject(story, note); rejecting = null },
            onDismiss = { rejecting = null }
        )
    }

    Scaffold(containerColor = LL.Cream) { padding ->
        LazyColumn(
            modifier = Modifier.padding(padding).fillMaxSize(),
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text("Review queue", style = LL.heading(32), modifier = Modifier.weight(1f))
                    IconButton(onClick = onProfileClick) {
                        Icon(painterResource(R.drawable.profile), "Profile", tint = LL.Green, modifier = Modifier.size(24.dp))
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text("Community stories, carefully reviewed.", color = LL.Green, fontSize = 16.sp)
                Spacer(Modifier.height(16.dp))
                StatusTabs(selectedTab, onTabSelected)
            }

            when {
                error != null -> item { Text(error, color = LL.Red, fontSize = 15.sp) }
                isLoading && stories.isEmpty() -> item {
                    Box(Modifier.fillMaxWidth().padding(top = 32.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = LL.Green)
                    }
                }
                visible.isEmpty() -> item {
                    Text(
                        "No ${selectedTab.label.lowercase()} stories right now.",
                        color = LL.Muted, fontSize = 15.sp, modifier = Modifier.padding(vertical = 16.dp)
                    )
                }
                else -> items(visible, key = { it.id }) { story ->
                    ReviewCard(story, { onOpenStory(story) }, { onApprove(story) }, { rejecting = story })
                }
            }

            if (selectedTab == QueueStatus.Pending) item { CareCard() }
        }
    }
}

@Composable
private fun StatusTabs(selected: QueueStatus, onSelect: (QueueStatus) -> Unit) {
    Surface(shape = RoundedCornerShape(16.dp), color = LL.Card, modifier = Modifier.fillMaxWidth()) {
        Row {
            QueueStatus.entries.forEach { status ->
                val isSelected = status == selected
                Surface(
                    onClick = { onSelect(status) },
                    shape = RoundedCornerShape(16.dp),
                    color = if (isSelected) LL.Green else Color.Transparent,
                    modifier = Modifier.weight(1f).height(48.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            status.label, fontSize = 14.sp, fontWeight = FontWeight.SemiBold,
                            color = if (isSelected) Color.White else LL.Green
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ReviewCard(
    story: QueueStory,
    onOpen: () -> Unit,
    onApprove: () -> Unit,
    onReject: () -> Unit
) {
    Card(
        onClick = onOpen,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = LL.Card),
        elevation = CardDefaults.cardElevation(2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(16.dp)) {
            Row {
                Box(Modifier.size(68.dp).clip(RoundedCornerShape(12.dp)).background(LL.GreenSoft)) {
                    story.imageRes?.let {
                        Image(painterResource(it), null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                    }
                }
                Spacer(Modifier.width(16.dp))
                Column {
                    Text(story.title, fontSize = 18.sp, fontWeight = FontWeight.SemiBold, color = LL.Ink, lineHeight = 24.sp)
                    Spacer(Modifier.height(4.dp))
                    Text("${story.author} · ${story.date}", fontSize = 13.sp, color = LL.Muted)
                }
            }
            Spacer(Modifier.height(12.dp))

            val sideText = when (story.status) {
                QueueStatus.Pending -> if (story.awaitingReview) "Awaiting review" else null
                QueueStatus.Approved -> "Published to LocalLore"
                QueueStatus.Rejected -> "Please revise and resubmit"
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                StatusBadge(story.status)
                if (sideText != null) {
                    Spacer(Modifier.width(12.dp))
                    Text(sideText, fontSize = 13.sp, color = LL.Muted)
                }
            }
            if (story.status == QueueStatus.Pending && !story.awaitingReview) {
                Spacer(Modifier.height(8.dp))
                Text("${story.category} · ${story.location}", fontSize = 13.sp, color = LL.Muted)
            }

            if (story.status == QueueStatus.Rejected && !story.note.isNullOrBlank()) {
                Spacer(Modifier.height(12.dp))
                NoteBox(story.note)
            }
            if (story.status == QueueStatus.Pending) {
                Spacer(Modifier.height(16.dp))
                ReviewActions(onApprove = onApprove, onReject = onReject)
            }
        }
    }
}

@Composable
private fun NoteBox(text: String) {
    Surface(shape = RoundedCornerShape(12.dp), color = NoteBackground, modifier = Modifier.fillMaxWidth()) {
        Text(text, color = LL.Red, fontSize = 13.sp, lineHeight = 19.sp, modifier = Modifier.padding(12.dp))
    }
}

@Composable
private fun StatusBadge(status: QueueStatus) {
    val (bg, fg, border) = when (status) {
        QueueStatus.Pending -> Triple(LL.Amber, LL.Ink, null)
        QueueStatus.Approved -> Triple(LL.GreenSoft, LL.Green, null)
        QueueStatus.Rejected -> Triple(LL.Card, LL.Red, BorderStroke(1.dp, LL.Red))
    }
    Surface(shape = RoundedCornerShape(50), color = bg, border = border) {
        Text(
            status.label, color = fg, fontSize = 13.sp, fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp)
        )
    }
}

/** Shared by the queue card and the review-detail bottom bar. */
@Composable
private fun ReviewActions(onApprove: () -> Unit, onReject: () -> Unit, modifier: Modifier = Modifier) {
    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        OutlinedButton(
            onClick = onReject,
            modifier = Modifier.weight(1f).height(52.dp),
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, LL.Red),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = LL.Red)
        ) { Text("Reject", fontWeight = FontWeight.Bold, fontSize = 16.sp) }
        Button(
            onClick = onApprove,
            modifier = Modifier.weight(1f).height(52.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = LL.Green, contentColor = Color.White)
        ) { Text("Approve", fontWeight = FontWeight.SemiBold, fontSize = 16.sp) }
    }
}

@Composable
private fun CareCard() {
    Surface(shape = RoundedCornerShape(20.dp), color = LL.GreenSoft, modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(painterResource(R.drawable.shield), null, tint = LL.Green, modifier = Modifier.size(24.dp))
                Spacer(Modifier.width(12.dp))
                Text("A little care goes a long way", fontWeight = FontWeight.SemiBold, fontSize = 16.sp, color = LL.Ink)
            }
            Spacer(Modifier.height(8.dp))
            Text(
                "Check sources and photo permissions.\nA helpful note makes revisions easier.",
                color = LL.Ink, fontSize = 15.sp, lineHeight = 22.sp
            )
        }
    }
}

/** Not in the Figma files: asks for the note that appears on the rejected card. */
@Composable
private fun RejectDialog(onConfirm: (String) -> Unit, onDismiss: () -> Unit) {
    var note by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = LL.Card,
        title = { Text("Reject this story?", style = LL.heading(20)) },
        text = {
            Column {
                Text("Add a short note so the contributor knows what to revise.", color = LL.Muted, fontSize = 14.sp)
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    placeholder = { Text("e.g. Please add the source of the quoted passage") },
                    minLines = 3,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(note) }) {
                Text("Reject", color = LL.Red, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel", color = LL.Green) } }
    )
}

/* ───────────────────── Sample data & previews ───────────────────── */

private val queueSamples = listOf(
    QueueStory(
        id = "1", title = "Sunday mornings in Market Square", author = "Claire Bennett",
        date = "25 Nov", fullDate = "25 November 2026",
        category = "Memories", location = "Market Square, Millbrook",
        body = "Every Sunday, my grandmother took me to Market Square before the stalls were fully open. We would walk past the town hall clock as the traders unpacked their crates, and she would always buy me a warm bread roll from the corner baker."
    ),
    QueueStory(
        id = "2", title = "The courtyard behind Baker’s Lane", author = "Ruth Morgan",
        date = "25 Nov", fullDate = "25 November 2026",
        category = "Memories", location = "Baker’s Lane, Millbrook",
        awaitingReview = true,
        body = "Behind Baker’s Lane is a small courtyard that many neighbours walk past without noticing. Its worn brick walls once belonged to the old bakery, and on quiet mornings you can still imagine the smell of bread drifting out into the lane."
    ),
    QueueStory(
        id = "3", title = "The Old Stone Mill", author = "Arthur Hayes",
        date = "25 Nov", fullDate = "25 November 2026",
        category = "Places", location = "Cedar Creek, Millbrook",
        status = QueueStatus.Approved,
        body = "The Old Stone Mill has stood beside Cedar Creek for more than two hundred years, grinding grain for the farms along the valley."
    ),
    QueueStory(
        id = "4", title = "Stories from the old courtyard", author = "Claire Bennett",
        date = "25 Nov", fullDate = "25 November 2026",
        category = "Memories", location = "Old Town, Millbrook",
        status = QueueStatus.Rejected,
        note = "Please add the source of the quoted passage before resubmitting.",
        body = "The old courtyard was where the whole street gathered on summer evenings."
    )
)

@Preview(showBackground = true, widthDp = 390, heightDp = 800, showSystemUi = true)
@Composable
private fun QueuePendingPreview() = AdminReviewQueueScreen(queueSamples, QueueStatus.Pending)

@Preview(showBackground = true, widthDp = 390, heightDp = 800, showSystemUi = true)
@Composable
private fun QueueApprovedPreview() = AdminReviewQueueScreen(queueSamples, QueueStatus.Approved)

@Preview(showBackground = true, widthDp = 390, heightDp = 800, showSystemUi = true)
@Composable
private fun QueueRejectedPreview() = AdminReviewQueueScreen(queueSamples, QueueStatus.Rejected)