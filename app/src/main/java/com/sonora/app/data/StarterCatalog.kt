package com.sonora.app.data

import com.sonora.app.model.Album
import com.sonora.app.model.ArtistCredit
import com.sonora.app.model.TrackItem
import com.sonora.app.model.VibeVector

object StarterCatalog {
    val albums: List<Album> = listOf(
        Album(
            id = "cur-1",
            mbid = "8f4a21c0-3b1e-4d8a-9c12-10a4f9b01101",
            title = "After Hours",
            artist = "The Weeknd",
            year = 2020,
            label = "XO / Republic",
            duration = "56m",
            coverUrl = "https://coverartarchive.org/release-group/06c59606-31f5-4c03-9262-33f676421d08/front-500",
            paletteHex = listOf(0xFF991B1B, 0xFF9333EA, 0xFF0EA5E9),
            vibe = VibeVector(0.74f, 0.30f, 0.97f, 0.88f, 0.16f, 0.86f),
            tags = listOf("synthwave", "alt-r&b", "nocturnal", "dark-pop"),
            totalListens = "11.4B",
            rating = "4.7",
            spotifyQuery = "After Hours The Weeknd",
            credits = listOf(
                ArtistCredit("The Weeknd", "Lead Vocals & Composer", "Primary vocals and songwriting across all tracks"),
                ArtistCredit("Illangelo", "Executive Producer", "Atmospheric synth production and mixing"),
                ArtistCredit("Metro Boomin", "Co-Producer", "Percussion & 808 design on 4 tracks"),
                ArtistCredit("Oneohtrix Point Never", "Synth Arrangement", "Modular analog textures & interludes")
            ),
            tracks = listOf(
                TrackItem(1, "Alone Again", "4:10"),
                TrackItem(2, "Hardest To Love", "3:31"),
                TrackItem(3, "Blinding Lights", "3:20"),
                TrackItem(4, "After Hours", "6:01")
            )
        ),
        Album(
            id = "cur-2",
            mbid = "3a9f14d2-8e7b-41a0-a118-33c7e2f05303",
            title = "Currents",
            artist = "Tame Impala",
            year = 2015,
            label = "Modular / Interscope",
            duration = "51m",
            coverUrl = "https://coverartarchive.org/release-group/062332a1-462c-4634-9a04-7d3e280684d4/front-500",
            paletteHex = listOf(0xFF7C3AED, 0xFFEC4899, 0xFF06B6D4),
            vibe = VibeVector(0.76f, 0.58f, 0.78f, 0.82f, 0.42f, 0.94f),
            tags = listOf("psychedelic-pop", "synth-pop", "indie", "analog-synth"),
            totalListens = "6.8B",
            rating = "4.8",
            spotifyQuery = "Currents Tame Impala",
            credits = listOf(
                ArtistCredit("Kevin Parker", "Writer, Performer & Producer", "Written, recorded, produced, and mixed solo"),
                ArtistCredit("Greg Calbi", "Mastering Engineer", "Sterling Sound mastering")
            ),
            tracks = listOf(
                TrackItem(1, "Let It Happen", "7:47"),
                TrackItem(2, "Eventually", "5:19"),
                TrackItem(3, "The Less I Know The Better", "3:36"),
                TrackItem(4, "New Person, Same Old Mistakes", "6:03")
            )
        ),
        Album(
            id = "cur-3",
            mbid = "5e1b88f9-2c3a-4b99-9d44-44d8a1c06404",
            title = "Blonde",
            artist = "Frank Ocean",
            year = 2016,
            label = "Boys Don't Cry",
            duration = "60m",
            coverUrl = "https://coverartarchive.org/release-group/6e54c2e1-2a0e-474b-9e6d-15f63c78a6a4/front-500",
            paletteHex = listOf(0xFF10B981, 0xFF3B82F6, 0xFF6366F1),
            vibe = VibeVector(0.42f, 0.44f, 0.88f, 0.48f, 0.76f, 0.95f),
            tags = listOf("alt-r&b", "neo-soul", "nocturnal", "art-pop"),
            totalListens = "7.9B",
            rating = "4.9",
            spotifyQuery = "Blonde Frank Ocean",
            credits = listOf(
                ArtistCredit("Frank Ocean", "Lead Vocals & Executive Producer", "Lead composition and vocal layering"),
                ArtistCredit("Malay", "Co-Producer", "Guitar & warm studio production"),
                ArtistCredit("James Blake", "Co-Producer & Keys", "Harmonic arrangements on Solo & White Ferrari"),
                ArtistCredit("Jonny Greenwood", "String Arrangement", "Orchestral strings on Seigfried")
            ),
            tracks = listOf(
                TrackItem(1, "Nikes", "5:14"),
                TrackItem(2, "Ivy", "4:09"),
                TrackItem(3, "Pink + White", "3:04"),
                TrackItem(4, "Nights", "5:07")
            )
        ),
        Album(
            id = "cur-4",
            mbid = "9d0c42a7-6f1e-4e77-b205-55e1b9d07505",
            title = "Random Access Memories",
            artist = "Daft Punk",
            year = 2013,
            label = "Columbia",
            duration = "74m",
            coverUrl = "https://coverartarchive.org/release-group/aa997ea0-2936-40bd-884d-3af8a0e064dc/front-500",
            paletteHex = listOf(0xFFD97706, 0xFF2563EB, 0xFF7C3AED),
            vibe = VibeVector(0.80f, 0.74f, 0.72f, 0.86f, 0.64f, 0.80f),
            tags = listOf("electronic", "disco", "funk", "analog-synth"),
            totalListens = "5.4B",
            rating = "4.8",
            spotifyQuery = "Random Access Memories Daft Punk",
            credits = listOf(
                ArtistCredit("Thomas Bangalter", "Producer & Modular Synth", "Co-production and vocoders"),
                ArtistCredit("Guy-Manuel de Homem-Christo", "Producer & Keys", "Co-production and arrangements"),
                ArtistCredit("Nile Rodgers", "Guitar", "Signature funk rhythm guitar"),
                ArtistCredit("Pharrell Williams", "Featured Vocals", "Lead vocals on Get Lucky & Lose Yourself to Dance")
            ),
            tracks = listOf(
                TrackItem(1, "Give Life Back to Music", "4:35"),
                TrackItem(2, "Giorgio by Moroder", "9:04"),
                TrackItem(3, "Instant Crush", "5:37"),
                TrackItem(4, "Get Lucky", "6:09")
            )
        ),
        Album(
            id = "cur-5",
            mbid = "2b7f61e3-9a0c-4a55-8c31-66f2c8e08606",
            title = "IGOR",
            artist = "Tyler, The Creator",
            year = 2019,
            label = "Columbia",
            duration = "39m",
            coverUrl = "https://coverartarchive.org/release-group/552a43c9-056d-4012-8789-670917226d15/front-500",
            paletteHex = listOf(0xFFEC4899, 0xFF8B5CF6, 0xFFF43F5E),
            vibe = VibeVector(0.76f, 0.48f, 0.75f, 0.74f, 0.50f, 0.82f),
            tags = listOf("neo-soul", "alt-hip-hop", "synth-pop", "funk"),
            totalListens = "4.9B",
            rating = "4.8",
            spotifyQuery = "IGOR Tyler The Creator",
            credits = listOf(
                ArtistCredit("Tyler, The Creator", "Producer, Writer & Arranger", "Produced and arranged entire record"),
                ArtistCredit("Playboi Carti", "Featured Vocals", "Guest verse on EARFQUAKE"),
                ArtistCredit("Solange", "Backing Vocals", "Harmonies across multiple tracks")
            ),
            tracks = listOf(
                TrackItem(1, "IGOR'S THEME", "3:20"),
                TrackItem(2, "EARFQUAKE", "3:10"),
                TrackItem(3, "NEW MAGIC WAND", "3:15"),
                TrackItem(4, "ARE WE STILL FRIENDS?", "4:25")
            )
        ),
        Album(
            id = "cur-6",
            mbid = "4f8e19c5-1d2b-49c3-a902-77a3d7f09707",
            title = "Dawn FM",
            artist = "The Weeknd",
            year = 2022,
            label = "XO / Republic",
            duration = "51m",
            coverUrl = "https://coverartarchive.org/release-group/19956c6a-8077-4083-90e6-9b963d4d57a8/front-500",
            paletteHex = listOf(0xFF0284C7, 0xFF4F46E5, 0xFF06B6D4),
            vibe = VibeVector(0.78f, 0.52f, 0.94f, 0.92f, 0.14f, 0.88f),
            tags = listOf("synthwave", "dance-pop", "nocturnal", "electronic"),
            totalListens = "4.1B",
            rating = "4.6",
            spotifyQuery = "Dawn FM The Weeknd",
            credits = listOf(
                ArtistCredit("The Weeknd", "Lead Vocals & Executive Producer", "Concept, vocals & songwriting"),
                ArtistCredit("Oneohtrix Point Never", "Executive Producer", "Radio concept transitions & synths"),
                ArtistCredit("Max Martin", "Co-Producer", "Pop synth-wave production")
            ),
            tracks = listOf(
                TrackItem(1, "Gasoline", "3:32"),
                TrackItem(2, "Sacrifice", "3:08"),
                TrackItem(3, "Out of Time", "3:34"),
                TrackItem(4, "Less Than Zero", "3:31")
            )
        )
    )
}
