package com.example.locallore.view

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.drawable.ShapeDrawable
import android.graphics.drawable.shapes.OvalShape
import android.location.Location
import android.location.LocationManager
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import android.content.Intent
import android.net.Uri
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.materialIcon
import androidx.compose.material.icons.materialPath
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.core.graphics.drawable.DrawableCompat
import org.osmdroid.config.Configuration
import org.osmdroid.events.MapEventsReceiver
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.tileprovider.tilesource.XYTileSource
import org.osmdroid.util.BoundingBox
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.CustomZoomButtonsController
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.MapEventsOverlay
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.Polyline
import java.util.Locale

// ---------- Free, Public OpenStreetMap Tile Sources (No API Key Required) ----------
private val OsmDeTileSource = object : XYTileSource(
    "OSM_De",
    1, 19, 256, ".png",
    arrayOf(
        "https://a.tile.openstreetmap.de/",
        "https://b.tile.openstreetmap.de/",
        "https://c.tile.openstreetmap.de/"
    ),
    "© OpenStreetMap contributors"
) {}

private val OsmFrTileSource = object : XYTileSource(
    "OSM_Fr",
    1, 19, 256, ".png",
    arrayOf(
        "https://a.tile.openstreetmap.fr/osmfr/",
        "https://b.tile.openstreetmap.fr/osmfr/",
        "https://c.tile.openstreetmap.fr/osmfr/"
    ),
    "© OpenStreetMap contributors, OSM-FR"
) {}

// ---------- Colours (same as the design system) ----------
private val Forest = Color(0xFF1F4D3A)
private val Cream = Color(0xFFFAF6EE)
private val Sage = Color(0xFFE4EBDD)
private val TextDark = Color(0xFF1C2420)
private val TextMuted = Color(0xFF6B7770)
private const val PinSelected = 0xFF1F4D3A.toInt()
private const val PinNormal = 0xFF9A5B1E.toInt()
private const val UserDot = 0xFF2F6FED.toInt()

// ---------- Kathmandu only ----------
// The map can't be moved outside this box and can't zoom out too far.
// BoundingBox(north, east, south, west). Widen it later if you want the whole valley.
private val KathmanduBox = BoundingBox(27.78, 85.40, 27.64, 85.24)
private val KathmanduCenter = GeoPoint(27.7050, 85.3200)
private const val CityZoom = 12.5
private const val StoryZoom = 15.0

// ---------- Data ----------
/** A heritage story shown as a pin. Later this comes from your database. */
data class StoryPin(
    val id: String,
    val title: String,
    val category: String,          // must match a chip: "Places" or "Memories"
    val area: String,              // shown under the title
    val readMinutes: Int,
    val summary: String,
    val position: GeoPoint,
    @DrawableRes val imageRes: Int? = null // put a photo in res/drawable and pass R.drawable.xxx
)

// Sample data so the screen works before the backend exists.
// Coordinates are approximate - verify each one on a map and replace with your own stories.
val sampleStories = listOf(
    StoryPin("1", "Kathmandu Durbar Square", "Places", "Basantapur", 6,
        "The old royal palace complex of Kathmandu, full of temples and courtyards.",
        GeoPoint(27.7048, 85.3076)),
    StoryPin("2", "Swayambhunath Stupa", "Places", "Swayambhu", 5,
        "A hilltop stupa watching over the valley for centuries.",
        GeoPoint(27.7149, 85.2904)),
    StoryPin("3", "Boudhanath Stupa", "Places", "Boudha", 5,
        "One of the largest stupas in the world and a living pilgrimage site.",
        GeoPoint(27.7215, 85.3620)),
    StoryPin("4", "Pashupatinath Temple", "Memories", "Gaushala", 7,
        "Family rituals and memories along the Bagmati river.",
        GeoPoint(27.7104, 85.3488)),
    StoryPin("5", "Garden of Dreams", "Places", "Thamel", 4,
        "A restored neo-classical garden hidden in the middle of the city.",
        GeoPoint(27.7133, 85.3175)),
    StoryPin("6", "Asan Bazaar", "Memories", "Asan", 4,
        "The busy old market where traders have met for generations.",
        GeoPoint(27.7087, 85.3100)),
    StoryPin("7", "Rani Pokhari", "Places", "Rani Pokhari", 3,
        "A historic pond with a small temple at its centre.",
        GeoPoint(27.7085, 85.3150)),
    StoryPin("8", "Narayanhiti Palace Museum", "Places", "Durbarmarg", 5,
        "The former royal palace, now a museum of Nepal's recent history.",
        GeoPoint(27.7172, 85.3188))
)

// ---------- Filter chips (match the Figma design) ----------
// To add Festivals or Traditions, add a MapChip line here and use that category in your stories.
private data class MapChip(val label: String, val category: String?, val icon: ImageVector?)

private val chips = listOf(
    MapChip("All stories", null, null),
    MapChip("Places", "Places", Icons.Default.Place),
    MapChip("Memories", "Memories", Icons.Default.Person)
)

// ---------- Layers icon (drawn in code so no extra icon library is needed) ----------
private val LayersIcon: ImageVector = materialIcon(name = "Layers") {
    materialPath {
        moveTo(11.99f, 18.54f)
        lineToRelative(-7.37f, -5.73f)
        lineTo(3.0f, 14.07f)
        lineToRelative(9.0f, 7.0f)
        lineToRelative(9.0f, -7.0f)
        lineToRelative(-1.63f, -1.27f)
        lineToRelative(-7.38f, 5.74f)
        close()
        moveTo(12.0f, 16.0f)
        lineToRelative(7.36f, -5.73f)
        lineTo(21.0f, 9.0f)
        lineToRelative(-9.0f, -7.0f)
        lineToRelative(-9.0f, 7.0f)
        lineToRelative(1.63f, 1.27f)
        lineTo(12.0f, 16.0f)
        close()
    }
}

/**
 * 05d_Map stories - Kathmandu map screen using OpenStreetMap (free, no API key, no billing).
 *
 * @param stories pins to show (default: sample data)
 * @param bottomBarPadding pass your bottom navigation height (64.dp) if the nav bar overlaps this screen
 * @param onOpenStory called when the user taps "Read story" -> navigate to Story Detail
 */
@Composable
fun MapScreen(
    stories: List<StoryPin> = sampleStories,
    bottomBarPadding: Dp = 0.dp,
    onOpenStory: (StoryPin) -> Unit = {},
    initialSelected: StoryPin? = null, // only used by the preview, leave as null in the app
    initialTerrain: Boolean = false
) {
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val isPreview = LocalInspectionMode.current // true inside Android Studio's preview panel

    var mapView by remember { mutableStateOf<MapView?>(null) }
    var query by remember { mutableStateOf("") }
    var selectedChip by remember { mutableStateOf(chips.first()) }
    var selected by remember { mutableStateOf(initialSelected) }
    var lastSelected by remember { mutableStateOf<StoryPin?>(null) }
    var terrain by remember(initialTerrain) { mutableStateOf(initialTerrain) }

    // ----- Location permission -----
    var hasLocationPermission by remember {
        mutableStateOf(
            if (isPreview) false else (
                ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) ==
                        PackageManager.PERMISSION_GRANTED ||
                        ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) ==
                        PackageManager.PERMISSION_GRANTED
            )
        )
    }
    var userLocation by remember { mutableStateOf<GeoPoint?>(null) }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        hasLocationPermission = result[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                result[Manifest.permission.ACCESS_COARSE_LOCATION] == true
    }
    val locationPermissions = arrayOf(
        Manifest.permission.ACCESS_FINE_LOCATION,
        Manifest.permission.ACCESS_COARSE_LOCATION
    )

    LaunchedEffect(Unit) {
        if (!hasLocationPermission) permissionLauncher.launch(locationPermissions)
    }
    LaunchedEffect(hasLocationPermission) {
        if (hasLocationPermission) userLocation = lastKnownLocation(context)
    }

    // ----- Filtering (search + chip) -----
    val visible = remember(query, selectedChip, stories) {
        stories.filter { s ->
            (selectedChip.category == null || s.category == selectedChip.category) &&
                    (query.isBlank() ||
                            s.title.contains(query, ignoreCase = true) ||
                            s.area.contains(query, ignoreCase = true) ||
                            s.summary.contains(query, ignoreCase = true))
        }
    }
    LaunchedEffect(visible) {
        if (selected != null && selected !in visible) selected = null
    }
    LaunchedEffect(selected, mapView) {
        selected?.let {
            lastSelected = it
            mapView?.controller?.animateTo(it.position, StoryZoom, 600L)
        }
    }

    fun goToMyLocation() {
        if (!hasLocationPermission) {
            permissionLauncher.launch(locationPermissions)
            return
        }
        val loc = lastKnownLocation(context)
        userLocation = loc
        when {
            loc == null -> Toast.makeText(
                context, "Location not available yet. Turn on GPS and try again.", Toast.LENGTH_SHORT
            ).show()
            !KathmanduBox.contains(loc.latitude, loc.longitude) -> {
                Toast.makeText(
                    context, "You are outside Kathmandu. Showing the city centre.", Toast.LENGTH_SHORT
                ).show()
                mapView?.controller?.animateTo(KathmanduCenter, CityZoom, 600L)
            }
            else -> mapView?.controller?.animateTo(loc, StoryZoom, 600L)
        }
    }

    Column(modifier = Modifier
        .fillMaxSize()
        .background(Cream)) {

        // ----- Title -----
        Text(
            text = "Map stories",
            fontFamily = FontFamily.Serif,
            fontWeight = FontWeight.Bold,
            fontSize = 32.sp,
            color = TextDark,
            modifier = Modifier
                .statusBarsPadding()
                .padding(horizontal = 20.dp, vertical = 12.dp)
        )

        Box(modifier = Modifier
            .weight(1f)
            .fillMaxWidth()) {

            // ----- The map (OpenStreetMap via osmdroid) -----
            if (isPreview) {
                // The real map cannot be drawn in the preview panel, so show a placeholder.
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0xFFDDE7D6)),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Map preview\n(run the app to see the real map)", color = TextMuted, fontSize = 14.sp)
                }
            } else AndroidView(
                modifier = Modifier.fillMaxSize(),
                factory = { ctx ->
                    val prefs = ctx.getSharedPreferences("osmdroid", Context.MODE_PRIVATE)
                    val config = Configuration.getInstance()
                    config.load(ctx, prefs)
                    val userAgent = "Mozilla/5.0 (Android 14; Mobile) LocalLore/1.0 (contact@locallore.org)"
                    config.userAgentValue = userAgent
                    config.additionalHttpRequestProperties["User-Agent"] = userAgent
                    config.tileDownloadThreads = 8
                    config.tileDownloadMaxQueueSize = 40
                    config.cacheMapTileCount = 30
                    prefs.edit().putString("USER_AGENT", userAgent).apply()

                    MapView(ctx).apply {
                        setTileSource(OsmDeTileSource)
                        setMultiTouchControls(true)
                        isTilesScaledToDpi = true // Sharp rendering on high-density screens
                        zoomController.setVisibility(CustomZoomButtonsController.Visibility.NEVER)
                        minZoomLevel = 11.0
                        maxZoomLevel = 19.0
                        setScrollableAreaLimitDouble(KathmanduBox)
                        controller.setZoom(CityZoom)
                        controller.setCenter(KathmanduCenter)
                    }
                },
                update = { map ->
                    mapView = map
                    val wantedTiles = if (terrain) OsmFrTileSource else OsmDeTileSource
                    if (map.tileProvider.tileSource !== wantedTiles) map.setTileSource(wantedTiles)
                    map.overlays.clear()

                    // tap on empty map = deselect
                    map.overlays.add(MapEventsOverlay(object : MapEventsReceiver {
                        override fun singleTapConfirmedHelper(p: GeoPoint?): Boolean {
                            selected = null
                            focusManager.clearFocus()
                            return true
                        }
                        override fun longPressHelper(p: GeoPoint?): Boolean = false
                    }))

                    // my location dot
                    userLocation?.let { loc ->
                        if (KathmanduBox.contains(loc.latitude, loc.longitude)) {
                            map.overlays.add(Marker(map).apply {
                                position = loc
                                setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
                                icon = ShapeDrawable(OvalShape()).apply {
                                    intrinsicWidth = 36
                                    intrinsicHeight = 36
                                    paint.color = UserDot
                                }
                                setOnMarkerClickListener { _, _ -> true }
                            })
                        }
                    }

                    // story pins: normal ones first, selected one last (so it is on top)
                    val ordered = visible.sortedBy { selected?.id == it.id }
                    ordered.forEach { story ->
                        val isSelected = selected?.id == story.id
                        val marker = Marker(map).apply {
                            position = story.position
                            title = story.title
                            setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                            val tinted = DrawableCompat.wrap(icon.mutate())
                            DrawableCompat.setTint(tinted, if (isSelected) PinSelected else PinNormal)
                            icon = tinted
                            setOnMarkerClickListener { _, _ ->
                                selected = story
                                true
                            }
                        }
                        map.overlays.add(marker)
                        if (isSelected) marker.showInfoWindow()
                    }

                    // Route line from user location to selected story pin
                    selected?.let { story ->
                        userLocation?.let { userLoc ->
                            if (KathmanduBox.contains(userLoc.latitude, userLoc.longitude)) {
                                val routeLine = Polyline().apply {
                                    addPoint(userLoc)
                                    addPoint(story.position)
                                    outlinePaint.color = UserDot
                                    outlinePaint.strokeWidth = 8f
                                }
                                map.overlays.add(routeLine)
                            }
                        }
                    }

                    map.invalidate()
                },
                onRelease = { it.onDetach() }
            )

            // ----- Search + chips -----
            Column(modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp)) {

                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    shape = RoundedCornerShape(20.dp),
                    color = Color.White,
                    shadowElevation = 4.dp
                ) {
                    TextField(
                        value = query,
                        onValueChange = { newQuery ->
                            query = newQuery
                            if (newQuery.isNotBlank()) {
                                visible.firstOrNull()?.let { match ->
                                    selected = match
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("Search places in Kathmandu", color = TextMuted) },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = TextDark) },
                        trailingIcon = {
                            if (query.isNotEmpty()) {
                                IconButton(onClick = {
                                    query = ""
                                    selected = null
                                }) {
                                    Icon(Icons.Default.Close, contentDescription = "Clear search", tint = TextDark)
                                }
                            }
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        keyboardActions = KeyboardActions(onSearch = {
                            focusManager.clearFocus()
                            visible.firstOrNull()?.let { selected = it }
                        }),
                        colors = TextFieldDefaults.colors(
                            focusedTextColor = TextDark,
                            unfocusedTextColor = TextDark,
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = Color.White,
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent,
                            cursorColor = Forest,
                            focusedLeadingIconColor = TextDark,
                            unfocusedLeadingIconColor = TextDark,
                            focusedTrailingIconColor = TextDark,
                            unfocusedTrailingIconColor = TextDark
                        )
                    )
                }

                Row(
                    modifier = Modifier
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    chips.forEach { chip ->
                        val isOn = chip == selectedChip
                        val icon = if (isOn) Icons.Default.Check else chip.icon
                        FilterChip(
                            selected = isOn,
                            onClick = { selectedChip = chip },
                            label = { Text(chip.label, fontSize = 14.sp) },
                            leadingIcon = if (icon != null) {
                                { Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp)) }
                            } else null,
                            shape = RoundedCornerShape(20.dp),
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = Color.White,
                                labelColor = TextDark,
                                iconColor = TextDark,
                                selectedContainerColor = Forest,
                                selectedLabelColor = Color.White,
                                selectedLeadingIconColor = Color.White
                            )
                        )
                    }
                }
            }

            // ----- Layers button (standard <-> terrain) -----
            RoundMapButton(
                description = "Change map style",
                onClick = { terrain = !terrain },
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 118.dp, end = 16.dp)
            ) {
                Icon(LayersIcon, contentDescription = null, tint = TextDark)
            }

            // OpenStreetMap requires this credit to stay visible
            Text(
                text = "© OpenStreetMap contributors",
                fontSize = 10.sp,
                color = TextDark,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(top = 126.dp, start = 16.dp)
                    .background(Color.White.copy(alpha = 0.8f), RoundedCornerShape(6.dp))
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            )

            // ----- My location button + story card -----
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = bottomBarPadding)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(end = 16.dp, bottom = 8.dp),
                    horizontalArrangement = Arrangement.End
                ) {
                    RoundMapButton(description = "Go to my location", onClick = { goToMyLocation() }) {
                        MyLocationGlyph(TextDark)
                    }
                }

                AnimatedVisibility(
                    visible = selected != null,
                    enter = slideInVertically { it },
                    exit = slideOutVertically { it }
                ) {
                    (selected ?: lastSelected)?.let { story ->
                        val user = userLocation
                        val distMeters = if (user != null && KathmanduBox.contains(user.latitude, user.longitude))
                            distanceMeters(user, story.position) else null
                        val distance = distMeters?.let { formatDistance(it) }
                        val walkTime = distMeters?.let { formatWalkTime(it) }
                        val nearby = visible.count {
                            it.id != story.id && distanceMeters(it.position, story.position) <= 1500f
                        }
                        StoryCard(
                            story = story,
                            distanceText = distance,
                            walkTimeText = walkTime,
                            nearbyCount = nearby,
                            onDirectionsClick = {
                                openDirectionsInMaps(context, story.position, story.title)
                            },
                            onOpen = { onOpenStory(story) }
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
            }
        }
    }
}

// ---------- Bottom story card ----------
@Composable
private fun StoryCard(
    story: StoryPin,
    distanceText: String?,
    walkTimeText: String? = null,
    nearbyCount: Int,
    onDirectionsClick: () -> Unit = {},
    onOpen: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        shape = RoundedCornerShape(20.dp),
        color = Color.White,
        shadowElevation = 8.dp
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Sage),
                    contentAlignment = Alignment.Center
                ) {
                    if (story.imageRes != null) {
                        Image(
                            painter = painterResource(story.imageRes),
                            contentDescription = story.title,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Icon(Icons.Default.Place, contentDescription = null, tint = Forest, modifier = Modifier.size(32.dp))
                    }
                }
                Spacer(Modifier.width(14.dp))
                Column {
                    Text(
                        text = buildString {
                            append(story.category.uppercase())
                            if (distanceText != null) append(" · $distanceText AWAY")
                            if (walkTimeText != null) append(" ($walkTimeText)")
                        },
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        letterSpacing = 0.8.sp,
                        color = TextMuted
                    )
                    Text(
                        text = story.title,
                        fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        color = TextDark
                    )
                    Text(
                        text = "${story.area} · ${story.readMinutes} min read",
                        fontSize = 13.sp,
                        color = TextMuted
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = onDirectionsClick,
                    shape = RoundedCornerShape(24.dp)
                ) {
                    Icon(Icons.Default.Navigation, contentDescription = "Get directions", modifier = Modifier.size(16.dp), tint = Forest)
                    Spacer(Modifier.width(4.dp))
                    Text("Directions", fontSize = 14.sp, color = Forest, fontWeight = FontWeight.SemiBold)
                }

                Button(
                    onClick = onOpen,
                    shape = RoundedCornerShape(24.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Forest, contentColor = Color.White)
                ) {
                    Text("Read story", fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.width(4.dp))
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
                }
            }
        }
    }
}

// ---------- Small helpers ----------
@Composable
private fun RoundMapButton(
    description: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Surface(
        modifier = modifier
            .size(48.dp)
            .semantics { contentDescription = description },
        shape = CircleShape,
        color = Color.White,
        shadowElevation = 4.dp
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clickable(onClick = onClick),
            contentAlignment = Alignment.Center
        ) { content() }
    }
}

@Composable
private fun MyLocationGlyph(color: Color) {
    Canvas(modifier = Modifier.size(24.dp)) {
        val c = center
        val r = size.minDimension / 2
        val stroke = 2.dp.toPx()
        drawCircle(color, radius = r * 0.5f, style = Stroke(width = stroke))
        drawCircle(color, radius = r * 0.2f)
        val tick = r * 0.3f
        drawLine(color, Offset(c.x, 0f), Offset(c.x, tick), stroke)
        drawLine(color, Offset(c.x, size.height), Offset(c.x, size.height - tick), stroke)
        drawLine(color, Offset(0f, c.y), Offset(tick, c.y), stroke)
        drawLine(color, Offset(size.width, c.y), Offset(size.width - tick, c.y), stroke)
    }
}

private fun distanceMeters(a: GeoPoint, b: GeoPoint): Float {
    val result = FloatArray(1)
    Location.distanceBetween(a.latitude, a.longitude, b.latitude, b.longitude, result)
    return result[0]
}

private fun formatDistance(meters: Float): String =
    if (meters < 1000f) "${meters.toInt()} m" else String.format(Locale.US, "%.1f km", meters / 1000f)

private fun formatWalkTime(meters: Float): String {
    val minutes = (meters / 80f).toInt().coerceAtLeast(1)
    return if (minutes < 60) "~$minutes min walk" else "~${minutes / 60} h ${minutes % 60} min walk"
}

private fun openDirectionsInMaps(context: Context, destination: GeoPoint, title: String) {
    val uri = Uri.parse("geo:${destination.latitude},${destination.longitude}?q=${destination.latitude},${destination.longitude}(${Uri.encode(title)})")
    val intent = Intent(Intent.ACTION_VIEW, uri)
    try {
        context.startActivity(intent)
    } catch (e: Exception) {
        Toast.makeText(context, "No maps application found", Toast.LENGTH_SHORT).show()
    }
}

/** Last known position from the phone (no extra library needed). Returns null if none. */
@SuppressLint("MissingPermission")
private fun lastKnownLocation(context: Context): GeoPoint? {
    val manager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager ?: return null
    return try {
        listOf(
            LocationManager.GPS_PROVIDER,
            LocationManager.NETWORK_PROVIDER,
            LocationManager.PASSIVE_PROVIDER
        )
            .mapNotNull { provider -> runCatching { manager.getLastKnownLocation(provider) }.getOrNull() }
            .maxByOrNull { it.time }
            ?.let { GeoPoint(it.latitude, it.longitude) }
    } catch (e: SecurityException) {
        null
    }
}

// Full-screen layout preview (map area is a placeholder; run the app for the real map).
@Preview(showBackground = true, widthDp = 360, heightDp = 800)
@Composable
private fun MapScreenPreview() {
    MapScreen(initialSelected = sampleStories.first())
}

// Card only.
@Preview(showBackground = true, backgroundColor = 0xFFFAF6EE)
@Composable
private fun StoryCardPreview() {
    StoryCard(story = sampleStories.first(), distanceText = "0.4 km", nearbyCount = 4, onOpen = {})
}