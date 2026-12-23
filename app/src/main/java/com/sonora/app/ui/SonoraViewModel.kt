package com.sonora.app.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sonora.app.data.MusicBrainzRepository
import com.sonora.app.data.StarterCatalog
import com.sonora.app.domain.VibeEngine
import com.sonora.app.model.Album
import com.sonora.app.model.Recommendation
import com.sonora.app.model.UserProfile
import kotlinx.coroutines.launch

class SonoraViewModel : ViewModel() {
    var isSignedIn by mutableStateOf(false)
        private set

    var user by mutableStateOf(
        UserProfile(displayName = "Akkshat", handle = "@akkshat.wav", avatarUrl = null, isLiveSpotify = false)
    )
        private set

    val catalog = mutableStateListOf<Album>().apply { addAll(StarterCatalog.albums) }
    val shelfIds = mutableStateListOf("cur-1", "cur-2")
    val spotifySavedIds = mutableStateListOf("cur-1")

    var searchResults by mutableStateOf<List<Album>>(emptyList())
        private set
    var isSearching by mutableStateOf(false)
        private set
    var toastMessage by mutableStateOf<String?>(null)
        private set

    val shelfAlbums: List<Album>
        get() = shelfIds.mapNotNull { id -> catalog.find { it.id == id } }

    val recommendations: List<Recommendation>
        get() = VibeEngine.recommendTop3(shelf = shelfAlbums, catalog = catalog)

    fun signInDemo() {
        isSignedIn = true
        showToast("Spotify linked as ${user.handle}")
    }

    fun completeSpotifyPkceCallback(code: String) {
        user = user.copy(isLiveSpotify = true)
        isSignedIn = true
        showToast("Spotify PKCE connected")
    }

    fun addToShelf(album: Album) {
        if (catalog.none { it.id == album.id }) catalog.add(album)
        if (album.id in shelfIds) {
            showToast("${album.title} is already in your Top 5")
            return
        }
        if (shelfIds.size >= 5) {
            showToast("Max 5 albums reached — remove one first")
            return
        }
        shelfIds.add(album.id)
        showToast("Logged ${album.title} (${shelfIds.size}/5)")
    }

    fun removeFromShelf(albumId: String) {
        shelfIds.remove(albumId)
    }

    fun toggleSpotifySave(album: Album) {
        if (album.id in spotifySavedIds) {
            spotifySavedIds.remove(album.id)
            showToast("Removed ${album.title} from Spotify Library")
        } else {
            spotifySavedIds.add(album.id)
            showToast("Added ${album.title} to Spotify Library")
        }
    }

    fun searchMusicBrainz(query: String) {
        if (query.isBlank()) {
            searchResults = emptyList()
            return
        }
        viewModelScope.launch {
            isSearching = true
            try {
                searchResults = MusicBrainzRepository.search(query)
            } catch (_: Exception) {
                searchResults = catalog.filter {
                    it.title.contains(query, ignoreCase = true) ||
                        it.artist.contains(query, ignoreCase = true)
                }
            } finally {
                isSearching = false
            }
        }
    }

    fun showToast(msg: String) {
        toastMessage = msg
    }

    fun clearToast() {
        toastMessage = null
    }
}
