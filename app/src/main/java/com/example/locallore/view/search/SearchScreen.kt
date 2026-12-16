package com.example.locallore.view.search

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.locallore.R
import com.example.locallore.view.components.BottomTab
import com.example.locallore.view.components.LL
import com.example.locallore.view.components.LocalLoreBottomBar
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class StoryResult(
    val id: String,
    val title: String,
    val category: String,   // "Places" or "Memories"
    val place: String,      // e.g. "Cedar Creek"
    val area: String,       // town, e.g. "Millbrook"
    val distanceMi: Double, // later: calculated by the backend from the user's location
    val readMinutes: Int,
    @DrawableRes val imageRes: Int? = null, // later: replace with an image URL
    val isSaved: Boolean = false            // later: comes from the user's saved list in the database
)

enum class SortOption(val label: String, @DrawableRes val icon: Int? = null) {
    Nearest("Nearest", R.drawable.mappin),
    ShortestRead("Shortest read", null)
}

/** Everything the user can change on the search screen. radiusMi = null means "any distance". */
data class SearchFilters(
    val query: String = "",
    val type: String = "All types",
    val radiusMi: Double? = 2.0,
    val sort: SortOption = SortOption.Nearest
)

/** One object describing what the screen should show right now. */
data class SearchUiState(
    val filters: SearchFilters = SearchFilters(),
    val isLoading: Boolean = true,
    val results: List<StoryResult> = emptyList(),
    val error: String? = null
)

/**
 * The ONLY thing you replace when the database is ready.
 * Write a class (Room, Firebase, REST API...) that implements this interface
 * and hand it to SearchViewModel. No screen code changes.
 */
interface StoryRepository {
    suspend fun search(filters: SearchFilters): List<StoryResult>
}

/** Temporary in-memory data so the screen works before the database exists. */
class FakeStoryRepository : StoryRepository {
    override suspend fun search(filters: SearchFilters): List<StoryResult> {
        delay(250) // pretend to wait for a network or database call
        val q = filters.query.trim()
        return sampleResults
            .filter { s ->
                q.isEmpty() || listOf(s.title, s.place, s.area, s.category)
                    .any { it.contains(q, ignoreCase = true) }
            }
            .filter { filters.type == "All types" || it.category == filters.type }
            .filter { filters.radiusMi == null || it.distanceMi <= filters.radiusMi }
            .let { list ->
                when (filters.sort) {
                    SortOption.Nearest -> list.sortedBy { it.distanceMi }
                    SortOption.ShortestRead -> list.sortedBy { it.readMinutes }
                }
            }
    }
}

internal val sampleResults = listOf(
    StoryResult("1", "The Old Stone Mill", "Places", "Cedar Creek", "Millbrook", 0.4, 4),
    StoryResult("2", "Town Hall Bell Foundry", "Places", "Civic Square", "Millbrook", 0.6, 5),
    StoryResult("3", "Autumn Market Square", "Memories", "Old Town", "Millbrook", 0.8, 4),
    StoryResult("4", "The courtyard behind Baker's Lane", "Memories", "Baker's Lane", "Millbrook", 1.4, 3),
    StoryResult("5", "The Lighthouse Keeper's Diary", "Places", "Harbour Point", "Seaton", 5.2, 6)
)

@OptIn(FlowPreview::class)
class SearchViewModel(
    private val repository: StoryRepository = FakeStoryRepository()
) : ViewModel() {

    private val filters = MutableStateFlow(SearchFilters(query = "Millbrook"))
    private val _state = MutableStateFlow(SearchUiState(filters = filters.value))
    val state: StateFlow<SearchUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            // Wait 300 ms after the last keystroke, then search. A newer search cancels an older one.
            filters.debounce(300).distinctUntilChanged().collectLatest { f ->
                _state.update { it.copy(isLoading = true, error = null) }
                try {
                    val found = repository.search(f)
                    _state.update { it.copy(results = found, isLoading = false) }
                } catch (e: Exception) {
                    _state.update { it.copy(isLoading = false, error = e.message ?: "Something went wrong") }
                }
            }
        }
    }

    private fun setFilters(f: SearchFilters) {
        filters.value = f
        _state.update { it.copy(filters = f) } // keeps the text box responsive while typing
    }

    fun onQueryChange(q: String) = setFilters(filters.value.copy(query = q))
    fun onTypeChange(t: String) = setFilters(filters.value.copy(type = t))
    fun onRadiusChange(r: Double?) = setFilters(filters.value.copy(radiusMi = r))
    fun onSortChange(s: SortOption) = setFilters(filters.value.copy(sort = s))
    fun clearFilters() = setFilters(SearchFilters(query = "", radiusMi = null))
}

private val typeOptions = listOf("All types", "Places", "Memories")
private val radiusOptions: List<Double?> = listOf(0.1, 0.5, 1.0, 2.0, 5.0, null)

private fun radiusLabel(r: Double?): String =
    if (r == null) "Any distance" else "Within ${if (r % 1.0 == 0.0) r.toInt().toString() else r.toString()} mi"

/** Use this one in MainActivity / navigation. It connects the ViewModel to the screen. */
@Composable
fun SearchRoute(
    viewModel: SearchViewModel = viewModel(),
    onStoryClick: (StoryResult) -> Unit = {},
    onHelpClick: () -> Unit = {},
    onFiltersClick: () -> Unit = {},
    onTabSelected: (BottomTab) -> Unit = {}
) {
    val state by viewModel.state.collectAsState()
    SearchScreen(
        state = state,
        onQueryChange = viewModel::onQueryChange,
        onTypeChange = viewModel::onTypeChange,
        onRadiusChange = viewModel::onRadiusChange,
        onSortChange = viewModel::onSortChange,
        onClearFilters = viewModel::clearFilters,
        onStoryClick = onStoryClick,
        onHelpClick = onHelpClick,
        onFiltersClick = onFiltersClick,
        onTabSelected = onTabSelected
    )
}

/** Pure UI: draws whatever the state says (results, loading, error, or empty). */
@Composable
fun SearchScreen(
    state: SearchUiState,
    onQueryChange: (String) -> Unit = {},
    onTypeChange: (String) -> Unit = {},
    onRadiusChange: (Double?) -> Unit = {},
    onSortChange: (SortOption) -> Unit = {},
    onClearFilters: () -> Unit = {},
    onStoryClick: (StoryResult) -> Unit = {},
    onHelpClick: () -> Unit = {},
    onFiltersClick: () -> Unit = {},
    onTabSelected: (BottomTab) -> Unit = {}
) {
    val f = state.filters
    val showEmpty = !state.isLoading && state.error == null && state.results.isEmpty()

    Scaffold(
        containerColor = LL.Cream,
        bottomBar = { LocalLoreBottomBar(BottomTab.Search, onTabSelected) }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.padding(padding).fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text("Search stories", style = LL.heading(32), modifier = Modifier.weight(1f))
                    IconButton(onClick = onHelpClick) {
                        Icon(painterResource(R.drawable.help), "Help", tint = LL.Green, modifier = Modifier.size(26.dp))
                    }
                }
            }
            item { SearchField(f.query, onQueryChange) }
            item {
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TypeChip(f.type, onTypeChange)
                    RadiusChip(f.radiusMi, onRadiusChange)
                    FilterChipPill("Filters", false, leadingIcon = R.drawable.filters, onClick = onFiltersClick)
                }
            }

            when {
                state.error != null -> item {
                    Text(state.error, color = LL.Red, fontSize = 15.sp, modifier = Modifier.padding(vertical = 24.dp))
                }
                state.isLoading && state.results.isEmpty() -> item {
                    Box(Modifier.fillMaxWidth().padding(top = 48.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = LL.Green)
                    }
                }
                showEmpty -> item { EmptyState(onClearFilters) }
                else -> {
                    item {
                        Column {
                            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                val n = state.results.size
                                Text(
                                    if (n == 1) "1 story nearby" else "$n stories nearby",
                                    style = LL.heading(24), modifier = Modifier.weight(1f)
                                )
                                SortMenu(f.sort, onSortChange)
                            }
                            Spacer(Modifier.height(4.dp))
                            Text("Local voices. A shared history.", color = LL.Green, fontSize = 15.sp)
                        }
                    }
                    items(state.results, key = { it.id }) { story -> StoryCard(story) { onStoryClick(story) } }
                }
            }
        }
    }
}

@Composable
private fun EmptyState(onClearFilters: () -> Unit) {
    Column(
        Modifier.fillMaxWidth().padding(top = 40.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            Modifier.size(120.dp).clip(RoundedCornerShape(30.dp)).background(LL.GreenSoft),
            contentAlignment = Alignment.Center
        ) {
            Icon(painterResource(R.drawable.search), null, tint = LL.Green, modifier = Modifier.size(56.dp))
            Box(
                Modifier.align(Alignment.TopEnd).padding(top = 18.dp, end = 18.dp)
                    .size(10.dp).clip(CircleShape).background(LL.Amber)
            )
        }
        Spacer(Modifier.height(32.dp))
        Text("No stories found", style = LL.heading(28), textAlign = TextAlign.Center)
        Spacer(Modifier.height(16.dp))
        Text(
            "Try another place or widen your filters.\nThere's more local lore waiting nearby.",
            color = LL.Green, fontSize = 15.sp, lineHeight = 22.sp, textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(32.dp))
        Button(
            onClick = onClearFilters,
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = LL.Green, contentColor = androidx.compose.ui.graphics.Color.White)
        ) { Text("Clear filters", fontSize = 16.sp, fontWeight = FontWeight.SemiBold) }
    }
}

@Composable
private fun SearchField(query: String, onChange: (String) -> Unit) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = LL.Card,
        border = BorderStroke(1.5.dp, LL.Green),
        modifier = Modifier.fillMaxWidth().height(56.dp)
    ) {
        Row(Modifier.padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(painterResource(R.drawable.search), null, tint = LL.Green, modifier = Modifier.size(24.dp))
            Spacer(Modifier.width(12.dp))
            Box(Modifier.weight(1f)) {
                if (query.isEmpty()) Text("Search places, memories…", color = LL.Muted, fontSize = 17.sp)
                BasicTextField(
                    value = query,
                    onValueChange = onChange,
                    singleLine = true,
                    textStyle = TextStyle(fontSize = 17.sp, color = LL.Ink),
                    cursorBrush = SolidColor(LL.Green),
                    modifier = Modifier.fillMaxWidth()
                )
            }
            if (query.isNotEmpty()) {
                IconButton(onClick = { onChange("") }, modifier = Modifier.size(32.dp)) {
                    Icon(painterResource(R.drawable.close), "Clear search", tint = LL.Green, modifier = Modifier.size(20.dp))
                }
            }
        }
    }
}

@Composable
private fun TypeChip(selected: String, onSelect: (String) -> Unit) {
    var open by remember { mutableStateOf(false) }
    Box {
        FilterChipPill(selected, selected != "All types", trailingIcon = R.drawable.chevrondown) { open = true }
        DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            typeOptions.forEach { option ->
                DropdownMenuItem(text = { Text(option) }, onClick = { onSelect(option); open = false })
            }
        }
    }
}

@Composable
private fun RadiusChip(radius: Double?, onSelect: (Double?) -> Unit) {
    var open by remember { mutableStateOf(false) }
    Box {
        FilterChipPill(
            label = if (radius == null) "Any distance" else radiusLabel(radius),
            selected = radius != null,
            trailingIcon = if (radius != null) R.drawable.check else R.drawable.chevrondown
        ) { open = true }
        DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            radiusOptions.forEach { option ->
                DropdownMenuItem(text = { Text(radiusLabel(option)) }, onClick = { onSelect(option); open = false })
            }
        }
    }
}

@Composable
private fun FilterChipPill(
    label: String,
    selected: Boolean,
    @DrawableRes leadingIcon: Int? = null,
    @DrawableRes trailingIcon: Int? = null,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        color = if (selected) LL.GreenSoft else LL.Card,
        border = BorderStroke(1.dp, if (selected) LL.Green else LL.Divider),
        modifier = Modifier.height(44.dp)
    ) {
        Row(Modifier.padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
            leadingIcon?.let {
                Icon(painterResource(it), null, tint = LL.Green, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
            }
            Text(label, color = LL.Green, fontSize = 14.sp, fontWeight = FontWeight.Medium, maxLines = 1)
            trailingIcon?.let {
                Spacer(Modifier.width(8.dp))
                Icon(painterResource(it), null, tint = LL.Green, modifier = Modifier.size(18.dp))
            }
        }
    }
}

@Composable
private fun SortMenu(selected: SortOption, onSelect: (SortOption) -> Unit) {
    var open by remember { mutableStateOf(false) }
    Box {
        Row(
            Modifier.clip(RoundedCornerShape(8.dp)).clickable { open = true }.padding(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            selected.icon?.let { iconRes ->
                Icon(painterResource(iconRes), null, tint = LL.Green, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
            }
            Text(selected.label, color = LL.Green, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
        }
        DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            SortOption.entries.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option.label) },
                    leadingIcon = option.icon?.let { iconRes ->
                        { Icon(painterResource(iconRes), null, tint = LL.Green, modifier = Modifier.size(18.dp)) }
                    },
                    onClick = { onSelect(option); open = false }
                )
            }
        }
    }
}

@Composable
private fun StoryCard(story: StoryResult, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = LL.Card),
        elevation = CardDefaults.cardElevation(2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(Modifier.padding(12.dp)) {
            Box(Modifier.size(84.dp).clip(RoundedCornerShape(14.dp)).background(LL.GreenSoft)) {
                story.imageRes?.let {
                    Image(painterResource(it), null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                }
            }
            Spacer(Modifier.width(16.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    story.category.uppercase(), color = LL.Green, fontSize = 12.sp,
                    fontWeight = FontWeight.Medium, letterSpacing = 0.5.sp
                )
                Spacer(Modifier.height(4.dp))
                Text(story.title, fontSize = 18.sp, fontWeight = FontWeight.SemiBold, color = LL.Ink, lineHeight = 24.sp)
                Spacer(Modifier.height(10.dp))
                Text("${story.place} · ${story.distanceMi} mi", color = LL.Muted, fontSize = 13.sp)
                Text("${story.readMinutes} min read", color = LL.Muted, fontSize = 13.sp)
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 850, showSystemUi = true)
@Composable
private fun SearchResultsPreview() = SearchScreen(
    SearchUiState(SearchFilters(query = "Millbrook"), isLoading = false, results = sampleResults.take(4))
)

@Preview(showBackground = true, widthDp = 390, heightDp = 850, showSystemUi = true)
@Composable
private fun SearchEmptyPreview() = SearchScreen(
    SearchUiState(SearchFilters(query = "Millbrook", radiusMi = 0.1), isLoading = false, results = emptyList())
)