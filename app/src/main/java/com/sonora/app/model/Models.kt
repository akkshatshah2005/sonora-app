package com.sonora.app.model

import androidx.compose.runtime.Immutable

@Immutable
data class VibeVector(
    val energy: Float,
    val valence: Float,
    val nocturnal: Float,
    val electronic: Float,
    val acoustic: Float,
    val atmospheric: Float
)

@Immutable
data class ArtistCredit(
    val name: String,
    val role: String,
    val contribution: String
)

@Immutable
data class TrackItem(
    val number: Int,
    val title: String,
    val duration: String
)

@Immutable
data class Album(
    val id: String,
    val mbid: String,
    val title: String,
    val artist: String,
    val year: Int,
    val label: String,
    val duration: String,
    val coverUrl: String,
    val paletteHex: List<Long>,
    val vibe: VibeVector,
    val tags: List<String>,
    val totalListens: String,
    val rating: String,
    val spotifyQuery: String,
    val credits: List<ArtistCredit>,
    val tracks: List<TrackItem>,
    val isLiveMusicBrainz: Boolean = false
)

@Immutable
data class Recommendation(
    val album: Album,
    val matchPercent: Int,
    val reasons: List<String>
)

@Immutable
data class UserProfile(
    val displayName: String,
    val handle: String,
    val avatarUrl: String?,
    val isLiveSpotify: Boolean = false
)
