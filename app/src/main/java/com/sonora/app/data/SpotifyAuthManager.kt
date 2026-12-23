package com.sonora.app.data

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.browser.customtabs.CustomTabsIntent

object SpotifyConfig {
    // Paste your Spotify Developer Client ID here to enable live PKCE login & library sync
    const val CLIENT_ID = ""
    const val REDIRECT_URI = "sonora://callback"
    const val SCOPES = "user-read-private user-library-read user-library-modify"
}

object SpotifyLauncher {
    /**
     * Opens the album directly in the installed Spotify Android app if present,
     * falling back cleanly to open.spotify.com in browser.
     */
    fun openAndPlayAlbum(context: Context, query: String) {
        val encoded = Uri.encode(query)
        val spotifyAppIntent = Intent(Intent.ACTION_VIEW, Uri.parse("spotify:search:$encoded")).apply {
            setPackage("com.spotify.music")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            context.startActivity(spotifyAppIntent)
        } catch (_: Exception) {
            val webIntent = Intent(
                Intent.ACTION_VIEW,
                Uri.parse("https://open.spotify.com/search/$encoded")
            ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(webIntent)
        }
    }

    fun launchPkceLogin(context: Context) {
        if (SpotifyConfig.CLIENT_ID.isBlank()) return
        val authUri = Uri.parse("https://accounts.spotify.com/authorize").buildUpon()
            .appendQueryParameter("client_id", SpotifyConfig.CLIENT_ID)
            .appendQueryParameter("response_type", "code")
            .appendQueryParameter("redirect_uri", SpotifyConfig.REDIRECT_URI)
            .appendQueryParameter("scope", SpotifyConfig.SCOPES)
            .build()
        CustomTabsIntent.Builder().build().launchUrl(context, authUri)
    }
}
