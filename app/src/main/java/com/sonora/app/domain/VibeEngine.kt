package com.sonora.app.domain

import com.sonora.app.model.Album
import com.sonora.app.model.Recommendation
import com.sonora.app.model.VibeVector
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sqrt

/**
 * 6-Axis Sonic Cosine Similarity + MusicBrainz Tag Jaccard + Artist/Producer Credit Graph Engine.
 * Strictly returns at most 3 recommended albums matching the user's 1..5 logged albums.
 */
object VibeEngine {

    fun computeCentroid(shelf: List<Album>): VibeVector {
        if (shelf.isEmpty()) return VibeVector(0f, 0f, 0f, 0f, 0f, 0f)
        val n = shelf.size.toFloat()
        return VibeVector(
            energy = shelf.sumOf { it.vibe.energy.toDouble() }.toFloat() / n,
            valence = shelf.sumOf { it.vibe.valence.toDouble() }.toFloat() / n,
            nocturnal = shelf.sumOf { it.vibe.nocturnal.toDouble() }.toFloat() / n,
            electronic = shelf.sumOf { it.vibe.electronic.toDouble() }.toFloat() / n,
            acoustic = shelf.sumOf { it.vibe.acoustic.toDouble() }.toFloat() / n,
            atmospheric = shelf.sumOf { it.vibe.atmospheric.toDouble() }.toFloat() / n
        )
    }

    private fun cosineSimilarity(a: VibeVector, b: VibeVector): Float {
        val av = floatArrayOf(a.energy, a.valence, a.nocturnal, a.electronic, a.acoustic, a.atmospheric)
        val bv = floatArrayOf(b.energy, b.valence, b.nocturnal, b.electronic, b.acoustic, b.atmospheric)
        var dot = 0f
        var magA = 0f
        var magB = 0f
        for (i in av.indices) {
            dot += av[i] * bv[i]
            magA += av[i] * av[i]
            magB += bv[i] * bv[i]
        }
        return if (magA == 0f || magB == 0f) 0f else dot / (sqrt(magA) * sqrt(magB))
    }

    private fun jaccard(a: Set<String>, b: Set<String>): Float {
        if (a.isEmpty() || b.isEmpty()) return 0f
        val inter = a.intersect(b).size.toFloat()
        val union = a.union(b).size.toFloat()
        return if (union == 0f) 0f else inter / union
    }

    fun recommendTop3(
        shelf: List<Album>,
        catalog: List<Album>,
        vibeWeight: Float = 0.55f,
        tagWeight: Float = 0.25f,
        creditWeight: Float = 0.20f
    ): List<Recommendation> {
        if (shelf.isEmpty()) return emptyList()

        val shelfIds = shelf.map { it.id }.toSet()
        val centroid = computeCentroid(shelf)
        val userTags = shelf.flatMap { it.tags }.map { it.lowercase() }.toSet()
        val userContributors = shelf.flatMap { album ->
            listOf(album.artist.lowercase()) + album.credits.map { it.name.lowercase() }
        }.toSet()

        val totalW = (vibeWeight + tagWeight + creditWeight).coerceAtLeast(0.01f)
        val wV = vibeWeight / totalW
        val wT = tagWeight / totalW
        val wC = creditWeight / totalW

        return catalog
            .filter { it.id !in shelfIds }
            .map { candidate ->
                val vibeSim = cosineSimilarity(centroid, candidate.vibe)
                val candTags = candidate.tags.map { it.lowercase() }.toSet()
                val tagSim = jaccard(userTags, candTags)

                val sharedCredits = candidate.credits
                    .filter { it.name.lowercase() in userContributors }
                    .map { it.name }
                val creditSim = min(1f, sharedCredits.size * 0.65f)

                val score = (wV * vibeSim) + (wT * tagSim) + (wC * creditSim)
                val matchPct = (score * 100f + 12f).roundToInt().coerceIn(64, 99)

                val reasons = buildList {
                    if (vibeSim >= 0.90f) add("High Sonic Match") else if (vibeSim >= 0.82f) add("Close Vibe Fit")
                    val sharedTag = candidate.tags.firstOrNull { it.lowercase() in userTags }
                    if (sharedTag != null) add("#$sharedTag")
                    if (sharedCredits.isNotEmpty()) add("Credit: ${sharedCredits.first().substringBefore(" ")}")
                    if (isEmpty()) add("Vibe Discovery")
                }.take(3)

                score to Recommendation(candidate, matchPct, reasons)
            }
            .sortedByDescending { it.first }
            .take(3)
            .map { it.second }
    }
}
