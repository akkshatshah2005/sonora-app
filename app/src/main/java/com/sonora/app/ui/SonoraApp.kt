package com.sonora.app.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.sonora.app.data.SpotifyConfig
import com.sonora.app.data.SpotifyLauncher
import com.sonora.app.model.Album
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.haze
import dev.chrisbanes.haze.hazeChild
import dev.chrisbanes.haze.materials.ExperimentalHazeMaterialsApi
import dev.chrisbanes.haze.materials.HazeMaterials
import kotlinx.coroutines.delay

private val SpotifyGreen = Color(0xFF1DB954)
private val ObsidianBg = Color(0xFF07080E)
private val GlassBorder = Color.White.copy(alpha = 0.16f)

@OptIn(ExperimentalSharedTransitionApi::class, ExperimentalHazeMaterialsApi::class)
@Composable
fun SonoraApp(viewModel: SonoraViewModel) {
    val context = LocalContext.current
    val hazeState = remember { HazeState() }
    var selectedAlbum by remember { mutableStateOf<Album?>(null) }
    var showPicker by remember { mutableStateOf(false) }

    val activePalette = selectedAlbum?.paletteHex
        ?: viewModel.shelfAlbums.lastOrNull()?.paletteHex
        ?: listOf(0xFF7C3AED, 0xFFEC4899, 0xFF0EA5E9)

    LaunchedEffect(viewModel.toastMessage) {
        if (viewModel.toastMessage != null) {
            delay(2200)
            viewModel.clearToast()
        }
    }

    MaterialTheme(colorScheme = darkColorScheme(background = ObsidianBg)) {
        Box(modifier = Modifier.fillMaxSize().background(ObsidianBg)) {
            // Dynamic Apple Music Ambient Mesh Background (GPU-rendered for 120 Hz)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .haze(state = hazeState)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                Color(activePalette[0]).copy(alpha = 0.42f),
                                Color(activePalette[1]).copy(alpha = 0.25f),
                                ObsidianBg
                            )
                        )
                    )
            )

            if (!viewModel.isSignedIn) {
                SpotifyOnboardingScreen(
                    hazeState = hazeState,
                    onConnect = {
                        if (SpotifyConfig.CLIENT_ID.isNotBlank()) {
                            SpotifyLauncher.launchPkceLogin(context)
                        } else {
                            viewModel.signInDemo()
                        }
                    }
                )
            } else {
                SharedTransitionLayout {
                    AnimatedContent(
                        targetState = selectedAlbum,
                        transitionSpec = { fadeIn() togetherWith fadeOut() },
                        label = "album_transition"
                    ) { album ->
                        if (album == null) {
                            HomeScreen(
                                viewModel = viewModel,
                                hazeState = hazeState,
                                onOpenAlbum = { selectedAlbum = it },
                                onOpenPicker = { showPicker = true }
                            )
                        } else {
                            AlbumDetailScreen(
                                album = album,
                                isSaved = album.id in viewModel.spotifySavedIds,
                                hazeState = hazeState,
                                onBack = { selectedAlbum = null },
                                onPlaySpotify = { SpotifyLauncher.openAndPlayAlbum(context, album.spotifyQuery) },
                                onToggleSave = { viewModel.toggleSpotifySave(album) }
                            )
                        }
                    }
                }
            }

            if (showPicker) {
                MusicBrainzPickerDialog(
                    viewModel = viewModel,
                    onDismiss = { showPicker = false },
                    onPick = { album ->
                        viewModel.addToShelf(album)
                        if (viewModel.shelfIds.size >= 5) showPicker = false
                    }
                )
            }

            // Floating Glass Toast
            viewModel.toastMessage?.let { msg ->
                Box(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .statusBarsPadding()
                        .padding(top = 12.dp)
                        .clip(CircleShape)
                        .hazeChild(state = hazeState, style = HazeMaterials.ultraThin())
                        .border(1.dp, GlassBorder, CircleShape)
                        .padding(horizontal = 16.dp, vertical = 9.dp)
                ) {
                    Text(msg, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@OptIn(ExperimentalHazeMaterialsApi::class)
@Composable
private fun SpotifyOnboardingScreen(hazeState: HazeState, onConnect: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .systemBarsPadding()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Your Albums.\nYour Exact Vibe.", color = Color.White, fontSize = 32.sp, fontWeight = FontWeight.ExtraBold, lineHeight = 36.sp)
        Spacer(Modifier.height(12.dp))
        Text(
            "Link Spotify to pull your profile, log up to 5 albums like Letterboxd, and unlock 3 vibe-matched picks via MusicBrainz.",
            color = Color.White.copy(alpha = 0.72f),
            fontSize = 14.sp
        )
        Spacer(Modifier.height(32.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(28.dp))
                .hazeChild(state = hazeState, style = HazeMaterials.ultraThin())
                .border(1.dp, GlassBorder, RoundedCornerShape(28.dp))
                .padding(18.dp)
        ) {
            Button(
                onClick = onConnect,
                colors = ButtonDefaults.buttonColors(containerColor = SpotifyGreen, contentColor = Color(0xFF04130A)),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth().height(54.dp)
            ) {
                Text("Link Spotify Account", fontWeight = FontWeight.Bold, fontSize = 15.sp)
            }
        }
    }
}

@OptIn(ExperimentalHazeMaterialsApi::class)
@Composable
private fun HomeScreen(
    viewModel: SonoraViewModel,
    hazeState: HazeState,
    onOpenAlbum: (Album) -> Unit,
    onOpenPicker: () -> Unit
) {
    val context = LocalContext.current

    LazyColumn(
        modifier = Modifier.fillMaxSize().systemBarsPadding(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Profile Header
        item(key = "header") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.14f))
                            .border(1.5.dp, Color.White.copy(alpha = 0.3f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(viewModel.user.displayName.take(1), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    }
                    Column {
                        Text(viewModel.user.displayName, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Text(viewModel.user.handle, color = Color.White.copy(alpha = 0.6f), fontSize = 12.sp)
                    }
                }
                IconButton(
                    onClick = onOpenPicker,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .hazeChild(state = hazeState, style = HazeMaterials.ultraThin())
                        .border(1.dp, GlassBorder, CircleShape)
                ) {
                    Icon(Icons.Rounded.Search, contentDescription = "Search MusicBrainz", tint = Color.White)
                }
            }
        }

        // Letterboxd-style Top 5 Shelf
        item(key = "shelf") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(28.dp))
                    .hazeChild(state = hazeState, style = HazeMaterials.ultraThin())
                    .border(1.dp, GlassBorder, RoundedCornerShape(28.dp))
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Your Listening Shelf", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Text("Log up to 5 albums", color = Color.White.copy(alpha = 0.6f), fontSize = 12.sp)
                    }
                    Text("${viewModel.shelfAlbums.size} / 5", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
                Spacer(Modifier.height(12.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    for (i in 0 until 5) {
                        val album = viewModel.shelfAlbums.getOrNull(i)
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f)
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color.White.copy(alpha = 0.08f))
                                .border(1.dp, GlassBorder, RoundedCornerShape(14.dp))
                                .clickable { if (album != null) onOpenAlbum(album) else onOpenPicker() },
                            contentAlignment = Alignment.Center
                        ) {
                            if (album != null) {
                                AsyncImage(
                                    model = album.coverUrl,
                                    contentDescription = album.title,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                                IconButton(
                                    onClick = { viewModel.removeFromShelf(album.id) },
                                    modifier = Modifier.align(Alignment.TopEnd).size(22.dp).background(Color.Black.copy(0.65f), CircleShape)
                                ) {
                                    Icon(Icons.Rounded.Close, contentDescription = "Remove", tint = Color.White, modifier = Modifier.size(12.dp))
                                }
                            } else {
                                Icon(Icons.Rounded.Add, contentDescription = "Add album", tint = Color.White.copy(0.55f))
                            }
                        }
                    }
                }
            }
        }

        item(key = "rec_header") {
            Text("Picked For Your Vibe (Top 3)", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 17.sp)
        }

        // Top 3 Recommended Albums
        items(items = viewModel.recommendations, key = { it.album.id }) { rec ->
            val saved = rec.album.id in viewModel.spotifySavedIds
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .hazeChild(state = hazeState, style = HazeMaterials.ultraThin())
                    .border(1.dp, GlassBorder, RoundedCornerShape(24.dp))
                    .clickable { onOpenAlbum(rec.album) }
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                AsyncImage(
                    model = rec.album.coverUrl,
                    contentDescription = rec.album.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.size(72.dp).clip(RoundedCornerShape(16.dp))
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text("${rec.matchPercent}% Vibe Match", color = SpotifyGreen, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                    Text(rec.album.title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text("${rec.album.artist} • ${rec.album.year}", color = Color.White.copy(0.65f), fontSize = 12.sp, maxLines = 1)
                }
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    IconButton(
                        onClick = { SpotifyLauncher.openAndPlayAlbum(context, rec.album.spotifyQuery) },
                        modifier = Modifier.size(36.dp).clip(CircleShape).background(SpotifyGreen)
                    ) {
                        Icon(Icons.Rounded.PlayArrow, contentDescription = "Play on Spotify", tint = Color.Black)
                    }
                    IconButton(
                        onClick = { viewModel.toggleSpotifySave(rec.album) },
                        modifier = Modifier.size(36.dp).clip(CircleShape).background(Color.White.copy(0.12f))
                    ) {
                        Icon(
                            if (saved) Icons.Rounded.Check else Icons.Rounded.Add,
                            contentDescription = "Save to Spotify",
                            tint = if (saved) SpotifyGreen else Color.White
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalHazeMaterialsApi::class)
@Composable
private fun AlbumDetailScreen(
    album: Album,
    isSaved: Boolean,
    hazeState: HazeState,
    onBack: () -> Unit,
    onPlaySpotify: () -> Unit,
    onToggleSave: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().systemBarsPadding(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .clip(CircleShape)
                    .hazeChild(state = hazeState, style = HazeMaterials.ultraThin())
                    .border(1.dp, GlassBorder, CircleShape)
            ) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = Color.White)
            }
        }

        item {
            Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                AsyncImage(
                    model = album.coverUrl,
                    contentDescription = album.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(210.dp)
                        .clip(RoundedCornerShape(26.dp))
                        .border(1.dp, Color.White.copy(0.25f), RoundedCornerShape(26.dp))
                )
                Spacer(Modifier.height(14.dp))
                Text(album.title, color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
                Text("${album.artist} • ${album.year} • ${album.label}", color = Color.White.copy(0.7f), fontSize = 13.sp)
            }
        }

        // Green Spotify Play Button + (+) Add to Library Button
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(
                    onClick = onPlaySpotify,
                    colors = ButtonDefaults.buttonColors(containerColor = SpotifyGreen, contentColor = Color(0xFF04130A)),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.weight(1f).height(52.dp)
                ) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text("Play on Spotify", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                }
                IconButton(
                    onClick = onToggleSave,
                    modifier = Modifier
                        .size(52.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .hazeChild(state = hazeState, style = HazeMaterials.ultraThin())
                        .border(1.dp, if (isSaved) SpotifyGreen else GlassBorder, RoundedCornerShape(18.dp))
                ) {
                    Icon(
                        if (isSaved) Icons.Rounded.Check else Icons.Rounded.Add,
                        contentDescription = "Add to Spotify Library",
                        tint = if (isSaved) SpotifyGreen else Color.White
                    )
                }
            }
        }

        // Stats Row (Total Listens + Rating)
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatGlassBox("Total Listens", album.totalListens, hazeState, Modifier.weight(1f))
                StatGlassBox("Rating", "★ ${album.rating}", hazeState, Modifier.weight(1f))
                StatGlassBox("Runtime", album.duration, hazeState, Modifier.weight(1f))
            }
        }

        // IMDb / Letterboxd-style Artist Contributions
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .hazeChild(state = hazeState, style = HazeMaterials.ultraThin())
                    .border(1.dp, GlassBorder, RoundedCornerShape(24.dp))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Artist Contributions & Credits", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                album.credits.forEach { credit ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color.White.copy(0.06f))
                            .padding(10.dp)
                    ) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(credit.name, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text(credit.role, color = Color(0xFFF472B6), fontWeight = FontWeight.SemiBold, fontSize = 11.sp)
                        }
                        Text(credit.contribution, color = Color.White.copy(0.65f), fontSize = 11.sp)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalHazeMaterialsApi::class)
@Composable
private fun StatGlassBox(label: String, value: String, hazeState: HazeState, modifier: Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .hazeChild(state = hazeState, style = HazeMaterials.ultraThin())
            .border(1.dp, GlassBorder, RoundedCornerShape(18.dp))
            .padding(vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(label, color = Color.White.copy(0.55f), fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
        Text(value, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
    }
}

@Composable
private fun MusicBrainzPickerDialog(
    viewModel: SonoraViewModel,
    onDismiss: () -> Unit,
    onPick: (Album) -> Unit
) {
    var query by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF12141E),
        title = { Text("Search MusicBrainz Albums", color = Color.White, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("Album or artist...") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Button(
                    onClick = { viewModel.searchMusicBrainz(query) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(if (viewModel.isSearching) "Searching..." else "Search MusicBrainz API")
                }
                val itemsToShow = if (viewModel.searchResults.isNotEmpty()) viewModel.searchResults else viewModel.catalog
                LazyColumn(modifier = Modifier.heightIn(max = 260.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(itemsToShow, key = { it.id }) { album ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color.White.copy(0.07f))
                                .clickable { onPick(album) }
                                .padding(10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(album.title, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, maxLines = 1)
                                Text("${album.artist} • ${album.year}", color = Color.White.copy(0.6f), fontSize = 11.sp)
                            }
                            Icon(Icons.Rounded.Add, contentDescription = "Add", tint = SpotifyGreen)
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        }
    )
}
