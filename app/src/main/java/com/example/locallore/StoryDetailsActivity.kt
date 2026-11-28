package com.example.locallore

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.ui.graphics.Color
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.locallore.ui.theme.ForestGreen


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            StoryDetails()
        }
    }
}

@Composable
fun StoryDetails() {
    var liked by remember { mutableStateOf(false) }
    var saved by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.38f)
        ) {
            Image(
                painter = painterResource(id = R.drawable.bhaktapur),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                IconButton(
                    onClick = { /*TODO*/ },
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color.White)
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.baseline_arrow_back_24),
                        contentDescription = "Back",
                        tint = Color.Black
                    )
                }
                IconButton(
                    onClick = {
                        saved = !saved
                    },
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(if (saved) ForestGreen else Color.White)
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.baseline_bookmark_24),
                        contentDescription = "Bookmark",
                        tint = if (saved) Color.White else Color.Black
                    )
                }
            }
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.71f)
                .align(Alignment.BottomCenter)
                .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
                .background(Color.White)
                .padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 4.dp)
        ) {
            Text(
                text = "Places",
                color = ForestGreen,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier
                    .padding(vertical = 4.dp)
                    .background(
                        color = ForestGreen.copy(alpha = 0.15f),
                        shape = RoundedCornerShape(10.dp)
                    )
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            )

            Text(
                text = "Bhaktapur Durbar Square",
                fontWeight = FontWeight.Bold,
                fontSize = 24.sp
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Image(
                    painter = painterResource(id = R.drawable.cover2),
                    contentDescription = null,
                    modifier = Modifier.clip(shape = CircleShape)
                )

                Column(
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 8.dp)
                ) {
                    Text(
                        "Hridayash Shrestha",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text("20th Nov, 2026")
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.baseline_location_on_24),
                    contentDescription = null
                )
                Text(
                    text = "Bhaktapur, Nepal",
                    color = ForestGreen,
                    fontSize = 20.sp,
                    modifier = Modifier.padding(start = 4.dp)
                )
            }
            HorizontalDivider()
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
            ) {
                Text(
                    text = "Bhaktapur Durbar Square is a fascinating UNESCO World Heritage site known for its rich history, intricate wood carvings, and majestic temples.",
                    modifier = Modifier.padding(top = 8.dp),
                    fontSize = 16.sp,
                    color = Color.DarkGray
                )
                Text(
                    text = "As the former royal palace complex of the Kingdom of Bhaktapur, it sits at an altitude of 1,401 meters and is renowned for housing some of the finest examples of medieval architecture and artwork in Nepal.",
                    modifier = Modifier.padding(top = 8.dp),
                    fontSize = 16.sp,
                    color = Color.DarkGray
                )
                Text(
                    text = "Visitors can explore the famous 55-Window Palace, the Nyatapola Temple (Nepal's tallest pagoda temple), Bhairav Nath Temple, and numerous bustling courtyards filled with local artisans, potters, and traditional eateries serving the famous Juju Dhau (king curd).",
                    modifier = Modifier.padding(top = 8.dp),
                    fontSize = 16.sp,
                    color = Color.DarkGray
                )
                Text(
                    text = "Whether you are a history enthusiast, a photography lover, or a cultural explorer, Bhaktapur offers an unforgettable journey back in time to the golden era of Nepalese art and craftsmanship.",
                    modifier = Modifier.padding(top = 8.dp, bottom = 8.dp),
                    fontSize = 16.sp,
                    color = Color.DarkGray
                )
            }

            HorizontalDivider(modifier = Modifier.fillMaxWidth())

            Row(
                modifier = Modifier
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = {
                            liked = !liked
                        }
                    ) {
                        Icon(
                            painter = painterResource(
                                id = if (liked) R.drawable.baseline_favorite_24 else R.drawable.baseline_favorite_border_24
                            ),
                            contentDescription = "Like",
                            tint = if (liked) Color.Red else Color.Black
                        )
                    }
                    Text(
                        "15",
                        fontSize = 16.sp
                    )
                }

                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = {
                            /// TODO:
                        }
                    ) {
                        Icon(
                            painter = painterResource(
                                id = R.drawable.baseline_comment_24
                            ),
                            contentDescription = "Comment"
                        )
                    }
                    Text(
                        "15",
                        fontSize = 16.sp
                    )
                }

            }
        }
    }
}


@Preview(showBackground = true)
@Composable
fun StoryDetailsPreview() {
        StoryDetails()
}