package uk.co.worthingbrightonbus.stopreport.domain

/**
 * The subject line of a report email, as WBB's data/stop_report/templates.json
 * sets it out: "Bus stop report: {problem_summary} at {stop_name} ({atco_code}),
 * {locality}". Pure Kotlin, tested on the JVM. In S1 it moves to reading the
 * template itself and to WBB's shared test vectors (docs/DECISIONS.md, R-16).
 */
fun reportSubject(problemSummary: String, stopName: String, atcoCode: String, locality: String): String =
    "Bus stop report: $problemSummary at $stopName ($atcoCode), $locality"
