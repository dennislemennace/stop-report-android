package uk.co.worthingbrightonbus.stopreport.domain

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.double
import kotlinx.serialization.json.int
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonPrimitive
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

/** A stop as the app shows it: the report's [Stop], its area, ward, and what calls there. */
data class StopRecord(
    val stop: Stop,
    val area: String,
    val ward: String,
    val routes: List<String>,
    val operators: List<String>,
)

/** A stop near the reporter, how far it is, and which way. */
data class NearbyStop(val record: StopRecord, val metres: Int)

@Serializable
private data class StopsFile(val area: String, val fields: List<String>, val operators: List<String>, val stops: List<JsonArray>)

private val BEARINGS = mapOf(
    "N" to "north", "NE" to "north-east", "E" to "east", "SE" to "south-east",
    "S" to "south", "SW" to "south-west", "W" to "west", "NW" to "north-west",
)

/** NaPTAN's compass letters in words, for "buses heading west"; blank stays blank. */
fun bearingWords(letters: String): String = BEARINGS[letters.trim().uppercase()] ?: ""

/**
 * Every Sussex stop with a bus (WBB's data/stop_report/stops/, bundled), for
 * finding the stop (docs/PLAN.md, S2.1): the nearest to a position, or those
 * matching a search. Works offline from the bundled files.
 */
class StopIndex(val records: List<StopRecord>) {
    /** Stops within [withinMetres], nearest first. */
    fun nearest(lat: Double, lon: Double, limit: Int = 10, withinMetres: Int = 1000): List<NearbyStop> =
        records.asSequence()
            .map { NearbyStop(it, metres(lat, lon, it.stop.lat, it.stop.lon)) }
            .filter { it.metres <= withinMetres }
            .sortedBy { it.metres }
            .take(limit)
            .toList()

    /** Stops whose name, street, town or codes contain every word of [query], in any order. */
    fun search(query: String, limit: Int = 20): List<StopRecord> {
        val words = query.lowercase().split(Regex("\\s+")).filter { it.isNotBlank() }
        if (words.isEmpty()) return emptyList()
        return records.asSequence().filter { r ->
            val hay = with(r.stop) { "$name $street $locality $indicator ${r.stop.naptan} $atco".lowercase() }
            words.all { it in hay }
        }.take(limit).toList()
    }

    companion object {
        /** Builds the index from the bundled stop files' text. */
        fun from(files: List<String>): StopIndex = StopIndex(files.flatMap { text ->
            val f = json.decodeFromString<StopsFile>(text)
            val at = f.fields.withIndex().associate { (i, name) -> name to i }
            fun JsonArray.text(field: String) = this[at.getValue(field)].jsonPrimitive.content
            f.stops.map { row ->
                StopRecord(
                    stop = Stop(
                        name = row.text("name"), atco = row.text("atco"), naptan = row.text("naptan"),
                        indicator = row.text("indicator"), bearing = bearingWords(row.text("bearing")),
                        street = row.text("street"), locality = row.text("locality"), district = row.text("district"),
                        lat = row[at.getValue("lat")].jsonPrimitive.double, lon = row[at.getValue("lon")].jsonPrimitive.double,
                    ),
                    area = f.area,
                    ward = row.text("ward"),
                    routes = row[at.getValue("routes")].jsonArray.map(JsonElement::textOf),
                    operators = row[at.getValue("operators")].jsonArray.map { f.operators[it.jsonPrimitive.int] },
                )
            }
        })

        /** Metres between two points (haversine). */
        fun metres(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Int {
            val r = 6_371_000.0
            val p1 = Math.toRadians(lat1); val p2 = Math.toRadians(lat2)
            val dp = p2 - p1; val dl = Math.toRadians(lon2 - lon1)
            val a = sin(dp / 2) * sin(dp / 2) + cos(p1) * cos(p2) * sin(dl / 2) * sin(dl / 2)
            return (2 * r * atan2(sqrt(a), sqrt(1 - a))).roundToInt()
        }
    }
}

private fun JsonElement.textOf(): String = jsonPrimitive.content
