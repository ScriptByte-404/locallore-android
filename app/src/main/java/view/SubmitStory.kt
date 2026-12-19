package view

import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import viewModel.SubmitStoryUiState
import viewModel.SubmitStoryViewModel
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.locallore.R
import com.example.locallore.ui.theme.LocalloreTheme

// ── Color palette matching the design ──────────────────────────────────────
private val ScreenBackground = Color(0xFFFAF6F1)   // warm off-white / cream
private val DarkGreen = Color(0xFF2E5339)            // heading & accent green
private val TitleColor = Color(0xFF1B1B1B)           // "Submit story" title
private val LabelColor = Color(0xFF1B1B1B)           // field labels
private val FieldBorder = Color(0xFFD5D0C8)          // text field border
private val FieldBackground = Color.White            // text field fill
private val PlaceholderColor = Color(0xFF9E9E9E)     // placeholder text
private val InputTextColor = Color(0xFF1B1B1B)       // typed text
private val StoryTextColor = Color(0xFF3D3D3D)       // story body text
private val ChipSelectedBg = Color(0xFF2E5339)       // selected chip background
private val ChipSelectedText = Color.White           // selected chip text
private val ChipUnselectedBg = Color.White           // unselected chip background
private val ChipUnselectedText = Color(0xFF3D3D3D)   // unselected chip text
private val ChipBorder = Color(0xFFD5D0C8)           // unselected chip border
private val ButtonGreen = Color(0xFF2E5339)          // "Submit for review" button
private val ArrowColor = Color(0xFF1B1B1B)           // back arrow tint

// ── Activity ───────────────────────────────────────────────────────────────
class SubmitStoryActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(
                AndroidColor.TRANSPARENT,
                AndroidColor.TRANSPARENT
            ),
            navigationBarStyle = SystemBarStyle.light(
                AndroidColor.TRANSPARENT,
                AndroidColor.TRANSPARENT
            )
        )
        setContent {
            LocalloreTheme(dynamicColor = false) {
                SubmitStoryScreen(onBackClick = { finish() })
            }
        }
    }
}

// ── Main screen composable ─────────────────────────────────────────────────
@Composable
fun SubmitStoryScreen(
    submitViewModel: SubmitStoryViewModel = viewModel(),
    onBackClick: () -> Unit = {}
) {
    val uiState by submitViewModel.uiState.collectAsState()

    SubmitStoryContent(
        uiState = uiState,
        onBackClick = onBackClick,
        onTitleChange = submitViewModel::onTitleChange,
        onCategorySelected = submitViewModel::onCategorySelected,
        onBodyChange = submitViewModel::onBodyChange,
        onSubmitClick = submitViewModel::submitStory
    )
}

@Composable
fun SubmitStoryContent(
    uiState: SubmitStoryUiState,
    onBackClick: () -> Unit = {},
    onTitleChange: (String) -> Unit = {},
    onCategorySelected: (Int) -> Unit = {},
    onBodyChange: (String) -> Unit = {},
    onSubmitClick: () -> Unit = {}
) {
    Scaffold(
        containerColor = ScreenBackground
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
        ) {
            // ── Top bar: Back arrow + Title ──
            Spacer(modifier = Modifier.height(12.dp))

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
            }

            // ── "Submit story" heading ──
            Text(
                text = "Submit story",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = TitleColor,
                modifier = Modifier.padding(horizontal = 20.dp)
            )

            Spacer(modifier = Modifier.height(24.dp))

            // ── Story title field ──
            Text(
                text = "Story title",
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = LabelColor,
                modifier = Modifier.padding(horizontal = 20.dp)
            )

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = uiState.title,
                onValueChange = onTitleChange,
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = DarkGreen,
                    unfocusedBorderColor = FieldBorder,
                    focusedContainerColor = FieldBackground,
                    unfocusedContainerColor = FieldBackground,
                    focusedTextColor = InputTextColor,
                    unfocusedTextColor = InputTextColor
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
            )

            Spacer(modifier = Modifier.height(20.dp))

            // ── Category label ──
            Text(
                text = "Category",
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = LabelColor,
                modifier = Modifier.padding(horizontal = 20.dp)
            )

            Spacer(modifier = Modifier.height(10.dp))

            // ── Category chips (horizontally scrollable) ──
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                uiState.categories.forEachIndexed { index, category ->
                    val isSelected = index == uiState.selectedCategoryIndex

                    FilterChip(
                        selected = isSelected,
                        onClick = { onCategorySelected(index) },
                        label = {
                            Text(
                                text = category,
                                fontSize = 14.sp,
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                            )
                        },
                        shape = RoundedCornerShape(50),
                        border = if (isSelected) {
                            null
                        } else {
                            BorderStroke(1.dp, ChipBorder)
                        },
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

            Spacer(modifier = Modifier.height(20.dp))

            // ── Your story label ──
            Text(
                text = "Your story",
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = LabelColor,
                modifier = Modifier.padding(horizontal = 20.dp)
            )

            Spacer(modifier = Modifier.height(8.dp))

            // ── Story body text field ──
            OutlinedTextField(
                value = uiState.body,
                onValueChange = onBodyChange,
                minLines = 12,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = DarkGreen,
                    unfocusedBorderColor = FieldBorder,
                    focusedContainerColor = FieldBackground,
                    unfocusedContainerColor = FieldBackground,
                    focusedTextColor = StoryTextColor,
                    unfocusedTextColor = StoryTextColor
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
            )

            if (uiState.errorMessage != null) {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = uiState.errorMessage,
                    fontSize = 13.sp,
                    color = Color(0xFFC0392B),
                    modifier = Modifier.padding(horizontal = 20.dp)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // ── Bottom button: toggles between "Submit for review" and "Finish uploading photos" ──
            if (!uiState.isSubmitted) {
                // Filled dark green button
                Button(
                    onClick = onSubmitClick,
                    enabled = !uiState.isSubmitting,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .height(56.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ButtonGreen,
                        contentColor = Color.White
                    )
                ) {
                    Text(
                        text = if (uiState.isSubmitting) "Submitting..." else "Submit for review",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            } else {
                // Outlined light border button with green text
                OutlinedButton(
                    onClick = { },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .height(56.dp),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, FieldBorder),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = FieldBackground,
                        contentColor = DarkGreen
                    )
                ) {
                    Text(
                        text = "Finish uploading photos",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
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
fun SubmitStoryScreenPreview() {
    LocalloreTheme(dynamicColor = false) {
        SubmitStoryContent(uiState = SubmitStoryUiState())
    }
}
