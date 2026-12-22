package com.example.locallore.view

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.locallore.R
import com.example.locallore.view.theme.LocalLOreTheme

// ── Color palette matching the design ──────────────────────────────────────
private val ScreenBackground = Color(0xFFFAF6F1)   // warm off-white / cream
private val DarkGreen = Color(0xFF2E5339)            // heading & accent green
private val SubtitleColor = Color(0xFF6B6B6B)        // subtitle text
private val TitleColor = Color(0xFF1B1B1B)           // heading title
private val CardBackground = Color.White             // story cards
private val StoryTitleColor = Color(0xFF1B1B1B)      // story title in card
private val MetaGray = Color(0xFF7A7A7A)             // author · date text
private val StatusTextGray = Color(0xFF7A7A7A)       // status description
private val ChipSelectedBg = Color(0xFF2E5339)       // selected chip background
private val ChipSelectedText = Color.White           // selected chip text
private val ChipUnselectedBg = Color.White           // unselected chip background
private val ChipUnselectedText = Color(0xFF3D3D3D)   // unselected chip text
private val ChipBorder = Color(0xFFD5D0C8)           // unselected chip border
private val PendingBadgeBg = Color(0xFF2E5339)       // pending badge background
private val PendingBadgeText = Color.White            // pending badge text
private val ApprovedBadgeBg = Color(0xFF2E5339)      // approved badge background
private val ApprovedBadgeText = Color.White           // approved badge text
private val RejectedBadgeBorder = Color(0xFFC0392B)  // rejected badge border
private val RejectedBadgeText = Color(0xFFC0392B)    // rejected badge text
private val RejectedNoteBg = Color(0xFFFDF5F0)       // rejected note background
private val RejectedNoteText = Color(0xFFC0392B)     // rejected note text
private val ArrowColor = Color(0xFF1B1B1B)           // back arrow tint

// ── Submission status enum ─────────────────────────────────────────────────
enum class SubmissionStatus { PENDING, APPROVED, REJECTED }

// ── Data class for a submission ────────────────────────────────────────────
data class Submission(
    val imageRes: Int,
    val title: String,
    val author: String,
    val date: String,
    val status: SubmissionStatus,
    val statusDescription: String,
    val rejectionNote: String? = null
)

// ── Activity ───────────────────────────────────────────────────────────────
class MySubmissionsActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            LocalLOreTheme(dynamicColor = false) {
                MySubmissionsScreen(onBackClick = { finish() })
            }
        }
    }
}

// ── Main screen composable ─────────────────────────────────────────────────
@Composable
fun MySubmissionsScreen(
    submissions: List<Submission> = emptyList(),
    onBackClick: () -> Unit = {}
) {
    var selectedFilterIndex by remember { mutableIntStateOf(0) }

    val filteredSubmissions = when (selectedFilterIndex) {
        1 -> submissions.filter { it.status == SubmissionStatus.PENDING }
        2 -> submissions.filter { it.status == SubmissionStatus.APPROVED }
        3 -> submissions.filter { it.status == SubmissionStatus.REJECTED }
        else -> submissions
    }

    MySubmissionsContent(
        submissions = filteredSubmissions,
        selectedFilterIndex = selectedFilterIndex,
        onFilterSelected = { selectedFilterIndex = it },
        onBackClick = onBackClick
    )
}

@Composable
fun MySubmissionsContent(
    submissions: List<Submission>,
    selectedFilterIndex: Int,
    onFilterSelected: (Int) -> Unit = {},
    onBackClick: () -> Unit = {}
) {
    val filters = listOf("All", "Pending", "Approved", "Rejected")

    Scaffold(
        containerColor = ScreenBackground
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
        ) {
            Spacer(modifier = Modifier.height(12.dp))

            // ── Top bar: Back arrow + Title ──
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBackClick) {
                    Icon(
                        imageVector = ImageVector.vectorResource(id = R.drawable.ic_arrow_back),
                        contentDescription = "Back",
                        tint = ArrowColor,
                        modifier = Modifier.size(28.dp)
                    )
                }

                Spacer(modifier = Modifier.width(4.dp))

                Text(
                    text = "My submissions",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = TitleColor
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // ── Subtitle ──
            Text(
                text = "Follow each story on its way to publication.",
                fontSize = 14.sp,
                color = SubtitleColor,
                modifier = Modifier.padding(horizontal = 20.dp)
            )

            Spacer(modifier = Modifier.height(20.dp))

            // ── Filter chips ──
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                filters.forEachIndexed { index, label ->
                    val isSelected = index == selectedFilterIndex

                    FilterChip(
                        selected = isSelected,
                        onClick = { onFilterSelected(index) },
                        label = {
                            Text(
                                text = label,
                                fontSize = 14.sp,
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                            )
                        },
                        shape = RoundedCornerShape(50),
                        border = if (isSelected) null else BorderStroke(1.dp, ChipBorder),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ChipSelectedBg,
                            selectedLabelColor = ChipSelectedText,
                            containerColor = ChipUnselectedBg,
                            labelColor = ChipUnselectedText
                        ),
                        modifier = Modifier.height(38.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // ── Submission cards or empty state ──
            if (submissions.isEmpty()) {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = CardBackground),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text(
                            text = "No submissions yet",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = StoryTitleColor
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Stories you submit for review will appear here.",
                            fontSize = 13.sp,
                            color = MetaGray
                        )
                    }
                }
            } else {
                submissions.forEach { submission ->
                    SubmissionCard(submission)
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

// ── Individual submission card ─────────────────────────────────────────────
@Composable
fun SubmissionCard(submission: Submission) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardBackground),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // ── Top row: image + title/author ──
            Row(verticalAlignment = Alignment.Top) {
                // Thumbnail
                Image(
                    painter = painterResource(id = submission.imageRes),
                    contentDescription = submission.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(64.dp)
                        .clip(RoundedCornerShape(12.dp))
                )

                Spacer(modifier = Modifier.width(14.dp))

                // Title + author
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = submission.title,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = StoryTitleColor,
                        lineHeight = 20.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${submission.author} · ${submission.date}",
                        fontSize = 13.sp,
                        color = MetaGray
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // ── Status badge + description row ──
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Status badge
                when (submission.status) {
                    SubmissionStatus.PENDING -> {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = PendingBadgeBg,
                            modifier = Modifier.height(28.dp)
                        ) {
                            Text(
                                text = "Pending",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = PendingBadgeText,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp)
                            )
                        }
                    }
                    SubmissionStatus.APPROVED -> {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = ApprovedBadgeBg,
                            modifier = Modifier.height(28.dp)
                        ) {
                            Text(
                                text = "Approved",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = ApprovedBadgeText,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp)
                            )
                        }
                    }
                    SubmissionStatus.REJECTED -> {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color.White,
                            border = BorderStroke(1.5.dp, RejectedBadgeBorder),
                            modifier = Modifier.height(28.dp)
                        ) {
                            Text(
                                text = "Rejected",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = RejectedBadgeText,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.width(10.dp))

                // Status description
                Text(
                    text = submission.statusDescription,
                    fontSize = 13.sp,
                    color = StatusTextGray
                )
            }

            // ── Rejection note (only for rejected) ──
            if (submission.rejectionNote != null) {
                Spacer(modifier = Modifier.height(10.dp))

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = RejectedNoteBg,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = submission.rejectionNote,
                        fontSize = 13.sp,
                        color = RejectedNoteText,
                        lineHeight = 19.sp,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                    )
                }
            }
        }
    }
}

// ── Preview ────────────────────────────────────────────────────────────────
@Preview(
    showBackground = true,
    device = "id:pixel_5",
    showSystemUi = true
)
@Composable
fun MySubmissionsScreenPreview() {
    val sampleSubmissions = listOf(
        Submission(
            imageRes = R.drawable.story_sunday_mornings,
            title = "Sunday mornings in Market Square",
            author = "Claire Bennett",
            date = "25 Nov",
            status = SubmissionStatus.PENDING,
            statusDescription = "Submitted 25 November"
        ),
        Submission(
            imageRes = R.drawable.story_civic_square,
            title = "Civic Square through the years",
            author = "Claire Bennett",
            date = "25 Nov",
            status = SubmissionStatus.APPROVED,
            statusDescription = "Published to LocalLore"
        ),
        Submission(
            imageRes = R.drawable.story_old_courtyard,
            title = "Stories from the old courtyard",
            author = "Claire Bennett",
            date = "25 Nov",
            status = SubmissionStatus.REJECTED,
            statusDescription = "Please revise and resubmit",
            rejectionNote = "Please add the source of the quoted passage before resubmitting."
        )
    )
    LocalLOreTheme(dynamicColor = false) {
        MySubmissionsContent(
            submissions = sampleSubmissions,
            selectedFilterIndex = 0
        )
    }
}
