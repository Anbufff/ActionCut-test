package com.actioncut.feature.editor.ui.newsalert

import android.content.Context
import com.actioncut.feature.editor.ui.scorecard.CdnScorecardClient

/** Downloads Cricbuzz photos for the named players, looking through recent match squads. */
internal object CricbuzzPhotoFetcher {

    private const val MAX_MATCHES = 25

    /** Returns the names that could not be found. Throws when the match list cannot be loaded. */
    suspend fun fetch(context: Context, names: List<String>): List<String> {
        val base = CdnScorecardClient.savedWorkerUrl(context)
        val wanted = names.associateBy { PlayerNames.key(it) }.toMutableMap()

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
