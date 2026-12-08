package com.example.locallore.ui.admin

import com.example.locallore.R
import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import com.example.locallore.ui.components.LL

enum class ReviewStatus(val label: String) { Pending("Pending"), Approved("Approved"), Rejected("Rejected") }

data class ReviewStory(
    val id: String,
    val title: String,
    val author: String,
    val date: String,
    val category: String,
    val location: String,
    val readTime: String = "3 min read",
    val body: String = "",
    val status: ReviewStatus = ReviewStatus.Pending,
    @DrawableRes val imageRes: Int? = null,
    @DrawableRes val authorAvatarRes: Int? = null
)

@Composable
fun AdminReviewQueueScreen(
    stories: List<ReviewStory>,
    onOpenStory: (ReviewStory) -> Unit = {},
    onApprove: (ReviewStory) -> Unit = {},
    onReject: (ReviewStory) -> Unit = {},
    onProfileClick: () -> Unit = {}
) {
    var selected by remember { mutableStateOf(ReviewStatus.Pending) }
    val visible = stories.filter { it.status == selected }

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
                StatusTabs(selected) { selected = it }
            }
            items(visible, key = { it.id }) { story ->
                ReviewCard(story, { onOpenStory(story) }, { onApprove(story) }, { onReject(story) })
            }
            item { CareCard() }
        }
    }
}

@Composable
private fun StatusTabs(selected: ReviewStatus, onSelect: (ReviewStatus) -> Unit) {
    Surface(shape = RoundedCornerShape(16.dp), color = LL.Card, modifier = Modifier.fillMaxWidth()) {
        Row {
            ReviewStatus.entries.forEach { status ->
                val isSelected = status == selected
                Box(
                    Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (isSelected) LL.Green else Color.Transparent)
                        .clickable { onSelect(status) },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        status.label, fontSize = 14.sp, fontWeight = FontWeight.SemiBold,
                        color = if (isSelected) Color.White else LL.Green
                    )
                }
            }
        }
    }
}

@Composable
private fun ReviewCard(
    story: ReviewStory,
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
            Row(verticalAlignment = Alignment.CenterVertically) {
                StatusBadge(story.status)
                Spacer(Modifier.width(12.dp))
                Text(
                    if (story.category.isNotBlank()) "${story.category} · ${story.location}" else "Awaiting review",
                    fontSize = 13.sp, color = LL.Muted
                )
            }
            if (story.status == ReviewStatus.Pending) {
                Spacer(Modifier.height(16.dp))
                ReviewActions(onApprove = onApprove, onReject = onReject)
            }
        }
    }
}

@Composable
fun StatusBadge(status: ReviewStatus) {
    val bg = when (status) {
        ReviewStatus.Pending -> LL.Amber
        ReviewStatus.Approved -> LL.Green
        ReviewStatus.Rejected -> LL.Red
    }
    val fg = if (status == ReviewStatus.Pending) LL.Ink else Color.White
    Surface(shape = RoundedCornerShape(50), color = bg) {
        Text(
            status.label, color = fg, fontSize = 13.sp, fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp)
        )
    }
}

/** Shared by the queue card and the review-detail bottom bar. */
@Composable
fun ReviewActions(onApprove: () -> Unit, onReject: () -> Unit, modifier: Modifier = Modifier) {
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
            Text("Check sources and photo permissions.", color = LL.Ink, fontSize = 15.sp)
        }
    }
}

internal val sampleStories = listOf(
    ReviewStory(
        id = "1", title = "Sunday mornings in Market Square", author = "Claire Bennett",
        date = "25 Nov", category = "Memories", location = "Market Square, Millbrook",
        body = "Every Sunday, my grandmother took me to Market Square before the stalls were fully open. We would walk past the town hall clock as the traders unpacked their crates, and she would always buy me a warm bread roll from the corner baker."
    ),
    ReviewStory(
        id = "2", title = "The courtyard behind Baker's Lane", author = "Ruth Morgan",
        date = "25 Nov", category = "", location = ""
    )
)

@Preview(showBackground = true, widthDp = 390, heightDp = 800)
@Composable
private fun QueuePreview() = AdminReviewQueueScreen(sampleStories)