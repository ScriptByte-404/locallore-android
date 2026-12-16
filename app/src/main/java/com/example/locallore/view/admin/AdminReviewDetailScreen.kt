package com.example.locallore.view.admin

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import com.example.locallore.R
import com.example.locallore.view.components.LL

/* This file is fully self-contained: it only needs LocalLoreUi.kt (LL) and the icons.
   It does NOT use anything from AdminReviewQueueScreen.kt. */

enum class DetailStatus(val label: String) { Pending("Pending"), Approved("Approved"), Rejected("Rejected") }

data class DetailStory(
    val title: String,
    val author: String,
    val fullDate: String,              // e.g. "25 November 2026"
    val readTime: String = "3 min read",
    val category: String,
    val location: String,
    val body: String,
    val status: DetailStatus = DetailStatus.Pending,
    val note: String? = null,          // reviewer's note, shown when rejected
    @DrawableRes val imageRes: Int? = null,
    @DrawableRes val authorAvatarRes: Int? = null
)

@Composable
fun AdminReviewDetailScreen(
    story: DetailStory,
    onBack: () -> Unit = {},
    onApprove: () -> Unit = {},
    onReject: (note: String) -> Unit = {}
) {
    var showRejectDialog by remember { mutableStateOf(false) }

    if (showRejectDialog) {
        RejectDialog(
            onConfirm = { note -> showRejectDialog = false; onReject(note) },
            onDismiss = { showRejectDialog = false }
        )
    }

    Scaffold(
        containerColor = LL.Cream,
        bottomBar = {
            // Only stories still waiting for a decision can be approved or rejected.
            if (story.status == DetailStatus.Pending) {
                Surface(color = LL.Card, shadowElevation = 8.dp) {
                    ReviewActions(
                        onApprove = onApprove,
                        onReject = { showRejectDialog = true },
                        modifier = Modifier.navigationBarsPadding().padding(16.dp)
                    )
                }
            }
        }
    ) { padding ->
        Column(Modifier.padding(padding).fillMaxSize().verticalScroll(rememberScrollState())) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(painterResource(R.drawable.leftarrow), "Back", tint = LL.Green, modifier = Modifier.size(24.dp))
                }
                Text("Review story", style = LL.heading(24))
            }

            Box(Modifier.fillMaxWidth()) {
                Box(Modifier.fillMaxWidth().height(220.dp).background(LL.GreenSoft)) {
                    story.imageRes?.let {
                        Image(painterResource(it), null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                    }
                }
                Surface(
                    color = LL.Card,
                    shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
                    modifier = Modifier.fillMaxWidth().padding(top = 196.dp)
                ) {
                    Column(Modifier.padding(20.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            CategoryChip(story.category)
                            if (story.status != DetailStatus.Pending) {
                                Spacer(Modifier.width(10.dp))
                                StatusBadge(story.status)
                            }
                        }
                        if (story.status == DetailStatus.Rejected && !story.note.isNullOrBlank()) {
                            Spacer(Modifier.height(12.dp))
                            NoteBox(story.note)
                        }
                        Spacer(Modifier.height(16.dp))
                        Text(story.title, style = LL.heading(30).copy(lineHeight = 38.sp))
                        Spacer(Modifier.height(20.dp))

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.size(44.dp).clip(CircleShape).background(LL.GreenSoft)) {
                                story.authorAvatarRes?.let {
                                    Image(painterResource(it), null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                                }
                            }
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text(story.author, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, color = LL.Ink)
                                Text("${story.fullDate} · ${story.readTime}", fontSize = 13.sp, color = LL.Muted)
                            }
                        }
                        Spacer(Modifier.height(20.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(painterResource(R.drawable.mappin), null, tint = LL.Green, modifier = Modifier.size(22.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(story.location, color = LL.Green, fontSize = 15.sp)
                        }
                        HorizontalDivider(color = LL.Divider, modifier = Modifier.padding(vertical = 16.dp))
                        Text(story.body, fontSize = 16.sp, lineHeight = 26.sp, color = LL.Ink)
                    }
                }
            }
        }
    }
}

/* ── private helpers (this file's own copies) ── */

@Composable
private fun CategoryChip(text: String) {
    Surface(shape = RoundedCornerShape(50), color = LL.GreenSoft) {
        Text(
            text, color = LL.Green, fontSize = 13.sp, fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
        )
    }
}

@Composable
private fun StatusBadge(status: DetailStatus) {
    val (bg, fg, border) = when (status) {
        DetailStatus.Pending -> Triple(LL.Amber, LL.Ink, null)
        DetailStatus.Approved -> Triple(LL.GreenSoft, LL.Green, null)
        DetailStatus.Rejected -> Triple(LL.Card, LL.Red, BorderStroke(1.dp, LL.Red))
    }
    Surface(shape = RoundedCornerShape(50), color = bg, border = border) {
        Text(
            status.label, color = fg, fontSize = 13.sp, fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp)
        )
    }
}

@Composable
private fun NoteBox(text: String) {
    Surface(shape = RoundedCornerShape(12.dp), color = Color(0xFFFBF1E6), modifier = Modifier.fillMaxWidth()) {
        Text(text, color = LL.Red, fontSize = 13.sp, lineHeight = 19.sp, modifier = Modifier.padding(12.dp))
    }
}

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

/* ── previews ── */

private val previewStory = DetailStory(
    title = "The courtyard behind Baker’s Lane",
    author = "Ruth Morgan",
    fullDate = "25 November 2026",
    category = "Memories",
    location = "Baker’s Lane, Millbrook",
    body = "Behind Baker’s Lane is a small courtyard that many neighbours walk past without noticing. Its worn brick walls once belonged to the old bakery, and on quiet mornings you can still imagine the smell of bread drifting out into the lane."
)

@Preview(showBackground = true, widthDp = 390, heightDp = 800, showSystemUi = true)
@Composable
private fun DetailPendingPreview() = AdminReviewDetailScreen(previewStory)

@Preview(showBackground = true, widthDp = 390, heightDp = 800, showSystemUi = true)
@Composable
private fun DetailRejectedPreview() = AdminReviewDetailScreen(
    previewStory.copy(
        status = DetailStatus.Rejected,
        note = "Please add the source of the quoted passage before resubmitting."
    )
)