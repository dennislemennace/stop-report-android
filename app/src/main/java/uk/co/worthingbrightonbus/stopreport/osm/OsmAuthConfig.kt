package uk.co.worthingbrightonbus.stopreport.osm

/**
 * The app's OpenStreetMap OAuth 2.0 application: a public client using PKCE,
 * registered on openstreetmap.org on 18 December 2026. A
 * public client has no secret, so its ID is safe to ship in the app. Used by
 * the optional OpenStreetMap questions, which come after the report.
 */
object OsmAuthConfig {
    const val CLIENT_ID = "qRCcXa9QQEwC5FsUjGNfxru0ryuxCT06QMjAORzleCA"
    const val REDIRECT_URI = "uk.co.worthingbrightonbus.stopreport:/oauth2redirect"
    /** Read the user's preferences; change the map. Nothing else. */
    const val SCOPES = "read_prefs write_api"
    const val AUTHORIZE_URL = "https://www.openstreetmap.org/oauth2/authorize"
    const val TOKEN_URL = "https://www.openstreetmap.org/oauth2/token"
}
