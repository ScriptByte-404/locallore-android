package com.example.locallore.view.admin

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.*
import androidx.lifecycle.viewmodel.compose.viewModel

/**
 * The glue that connects the queue to the detail screen.
 */
@Composable
fun AdminReviewFlow(
    viewModel: ReviewQueueViewModel = viewModel(),
    onProfileClick: () -> Unit = {}
) {
    val state by viewModel.state.collectAsState()
    var openId by remember { mutableStateOf<String?>(null) }
    val open = state.stories.firstOrNull { it.id == openId }

    BackHandler(enabled = open != null) { openId = null }

    if (open != null) {
        AdminReviewDetailScreen(
            story = open.toDetail(),
            onBack = { openId = null },
            onApprove = { viewModel.approve(open.id); openId = null },
            onReject = { note -> viewModel.reject(open.id, note); openId = null }
        )
    } else {
        AdminReviewQueueScreen(
            stories = state.stories,
            selectedTab = state.selectedTab,
            isLoading = state.isLoading,
            error = state.error,
            onTabSelected = viewModel::selectTab,
            onOpenStory = { openId = it.id },
            onApprove = { viewModel.approve(it.id) },
            onReject = { story, note -> viewModel.reject(story.id, note) },
            onProfileClick = onProfileClick
        )
    }
}

private fun QueueStory.toDetail() = DetailStory(
    title = title,
    author = author,
    fullDate = fullDate,
    readTime = readTime,
    category = category,
    location = location,
    body = body,
    status = when (status) {
        QueueStatus.Pending -> DetailStatus.Pending
        QueueStatus.Approved -> DetailStatus.Approved
        QueueStatus.Rejected -> DetailStatus.Rejected
    },
    note = note,
    imageRes = imageRes,
    authorAvatarRes = authorAvatarRes
)