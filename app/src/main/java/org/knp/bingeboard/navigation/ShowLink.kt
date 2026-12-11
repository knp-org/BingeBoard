package org.knp.bingeboard.navigation

import android.content.Intent
import org.knp.bingeboard.notifications.ShowAirReceiver

/** A request to open a show's detail screen, e.g. from a notification tap. */
data class ShowLink(val mediaId: Int, val source: String) {
    companion object {
        private val KNOWN_SOURCES = setOf("tvmaze", "tvdb")

        /**
         * Reads the extras the airing notification puts on its launch intent.
         * MainActivity is exported, so any app can start it with extras:
         * accept only a positive ID and a known source.
         */
        fun fromIntent(intent: Intent?): ShowLink? {
            intent ?: return null
            val mediaId = intent.getIntExtra(ShowAirReceiver.EXTRA_MEDIA_ID, -1)
            val source = intent.getStringExtra(ShowAirReceiver.EXTRA_SOURCE)
            if (mediaId <= 0 || source !in KNOWN_SOURCES) return null
            return ShowLink(mediaId, source!!)
        }
    }
}
