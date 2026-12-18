package uk.co.worthingbrightonbus.stopreport.ui

import kotlin.math.roundToInt

/**
 * The numbers screen 1 ("Find the stop") shows, kept apart
 * from the strings so they can be tested without Android: the words come from
 * res/values/strings.xml.
 */
object FindStopText {
    /** Worse than this, the screen asks the reporter to check the stop. */
    const val ROUGH_FROM_METRES = 50f

    /** How rough the location is, to the nearest 10 m, or null if good enough. */
    fun roughLocationMetres(accuracy: Float?): Int? =
        if (accuracy == null || accuracy <= ROUGH_FROM_METRES) null else ((accuracy / 10).roundToInt() * 10)

    /** Under a kilometre in metres (to the nearest 10), then kilometres to one place. */
    sealed interface Distance {
        data class Metres(val value: Int) : Distance
        data class Kilometres(val value: Double) : Distance
    }

    fun distance(metres: Int): Distance =
        if (metres < 1000) Distance.Metres(maxOf(10, (metres / 10.0).roundToInt() * 10))
        else Distance.Kilometres((metres / 100.0).roundToInt() / 10.0)

    /** The routes, at most [shown] of them, and how many more there are. */
    fun routes(routes: List<String>, shown: Int = 8): Pair<String, Int> =
        routes.take(shown).joinToString(", ") to maxOf(0, routes.size - shown)

    /** The code that tells a stop from its twin: its NaPTAN code, else its ATCO code. */
    fun code(naptan: String, atco: String): String = naptan.ifBlank { atco }
}
