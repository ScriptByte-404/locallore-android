package com.example.locallore.ui.admin

import com.example.locallore.R
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.locallore.ui.components.CategoryChip
import com.example.locallore.ui.components.LL

@Composable
fun AdminReviewDetailScreen(
    story: ReviewStory,
    onBack: () -> Unit = {},
    onApprove: () -> Unit = {},
    onReject: () -> Unit = {}
) {
    Scaffold(
        containerColor = LL.Cream,
        bottomBar = {
            Surface(color = LL.Card, shadowElevation = 8.dp) {
                ReviewActions(
                    onApprove = onApprove, onReject = onReject,
                    modifier = Modifier.navigationBarsPadding().padding(16.dp)
                )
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
                        CategoryChip(story.category)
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
                                Text("${story.date} · ${story.readTime}", fontSize = 13.sp, color = LL.Muted)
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

@Preview(showBackground = true, widthDp = 390, heightDp = 800)
@Composable
private fun DetailPreview() = AdminReviewDetailScreen(
    sampleStories.first().copy(date = "25 November 2026")
)