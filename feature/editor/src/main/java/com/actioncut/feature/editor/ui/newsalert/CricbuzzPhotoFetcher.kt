package com.actioncut.feature.editor.ui.newsalert

import android.content.Context
import com.actioncut.feature.editor.ui.scorecard.CdnScorecardClient
import java.net.HttpURLConnection
import java.net.URL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Downloads Cricbuzz photos for the named players, looking through recent match squads. */
internal object CricbuzzPhotoFetcher {

    private const val MAX_MATCHES = 25
    private const val USER_AGENT =
        "Mozilla/5.0 (Linux; Android 13) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0 Mobile Safari/537.36"

    /** Profile IDs confirmed by the user; these need no match search. */
    private val KNOWN_PROFILES = mapOf(
        PlayerNames.key("Rohit Sharma") to "576",
        PlayerNames.key("Shubman Gill") to "11808",
    )

    private val PROFILE_LINK = Regex("cricbuzz\\.com/profiles/(\\d+)(?:/([a-z0-9-]+))?", RegexOption.IGNORE_CASE)

    /** Downloads one player's photo from a pasted profile link. Returns a message to show. */
    suspend fun fetchFromLink(context: Context, name: String, link: String): String {
        val match = PROFILE_LINK.find(link) ?: return "Cricbuzz profile link இல்லை"
        val (id, slug) = match.destructured
        // Refuse a link that shares no word with the card's name, to avoid a wrong photo.
        val words = name.lowercase().split(' ').filter { it.length > 1 }
        if (slug.isNotEmpty() && words.none { it in slug.lowercase().split('-') }) {
            return "இந்த link வேறு வீரருடையது: $slug"
        }
        return if (fromProfile(context, id, name)) "Photo கிடைத்தது" else "Photo download ஆகவில்லை"
    }

    private suspend fun fromProfile(context: Context, id: String, name: String): Boolean {
        val imageId = withContext(Dispatchers.IO) { faceImageId(id) }
        return CdnScorecardClient.ensurePlayerPhoto(
            context,
            CdnScorecardClient.savedWorkerUrl(context),
            imageId,
            id,
            name,
        )
    }

    /** Reads the photo ID from the profile page; null if the page cannot be read. */
    private fun faceImageId(id: String): String? = runCatching {
        val conn = URL("https://www.cricbuzz.com/profiles/$id/player").openConnection() as HttpURLConnection
        conn.connectTimeout = 10_000
        conn.readTimeout = 15_000
        conn.setRequestProperty("User-Agent", USER_AGENT)
        try {
            val html = conn.inputStream.bufferedReader().use { it.readText() }
            listOf(
                Regex("faceImageId\\\\?\"\\s*:\\s*\\\\?\"?(\\d{3,12})"),
                Regex("/i1/c(\\d{3,12})/"),
            ).firstNotNullOfOrNull { it.find(html)?.groupValues?.get(1) }
        } finally {
            conn.disconnect()
        }
    }.getOrNull()

    /** Returns the names that could not be found. Throws when the match list cannot be loaded. */
    suspend fun fetch(context: Context, names: List<String>): List<String> {
        val base = CdnScorecardClient.savedWorkerUrl(context)
        val wanted = names.associateBy { PlayerNames.key(it) }.toMutableMap()

        // Known profiles first.
        for ((key, name) in wanted.toMap()) {
            val id = KNOWN_PROFILES[key] ?: continue
            if (fromProfile(context, id, name)) wanted.remove(key)
        }
        if (wanted.isEmpty()) return emptyList()

        val matches = CdnScorecardClient.fetchRecentMatches(base).getOrThrow()
            // India matches first: most cards are about Indian players.
            .sortedByDescending { "${it.team1Name} ${it.team2Name}".contains("India", ignoreCase = true) }

        for (match in matches.take(MAX_MATCHES)) {
            if (wanted.isEmpty()) break
            val squads = CdnScorecardClient.fetchSquads(base, match.matchId).getOrNull()?.first ?: continue
            for (player in squads.teams.flatMap { it.playingXi + it.bench }) {
                // Squad names can carry "(c)" or "(wk)".
                val name = player.name.replace(Regex("\\([^)]*\\)"), "").trim()
                val key = PlayerNames.key(name)
                if (key !in wanted) continue
                val saved = CdnScorecardClient.ensurePlayerPhoto(context, base, player.imageId, player.id, name)
                if (saved) wanted.remove(key)
            }
        }
        return wanted.values.toList()
    }
}
