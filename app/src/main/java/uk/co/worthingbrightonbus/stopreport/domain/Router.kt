package uk.co.worthingbrightonbus.stopreport.domain

/** A place, part or district Stop Report does not know who to tell about yet. */
class NotCovered(what: String) : Exception("Stop Report does not cover $what yet")

/**
 * Who to tell about each problem at a stop, grouped into one message per body.
 * The rules are WBB's
 * responsibility.json; the same cases (test_vectors.json) are passed by the
 * web version. Pure Kotlin, tested on the JVM.
 */
class Router(
    private val contacts: Map<String, Contact>,
    private val areas: Map<String, Area>,
    private val faults: Map<String, Fault>,
    private val subjectTemplate: String,
) {
    fun route(areaName: String, stop: Stop, problems: List<Problem>): List<Email> {
        val area = areas[areaName] ?: throw NotCovered(areaName)
        val rules = area.rules.associateBy { it.element }
        // One group per body, in the order each body's first problem was chosen.
        val groups = LinkedHashMap<String, MutableList<Pair<Problem, Boolean>>>()
        for (p in problems) {
            val rule = rules[p.element] ?: throw NotCovered("'${p.element}' in $areaName")
            val (to, ownerUnknown) = when {
                rule.partyType == "operator" -> "operator" to false
                rule.contact != null -> rule.contact to false
                else -> (area.districtContacts[stop.district] ?: throw NotCovered("shelters in ${stop.district}")) to
                    (rule.partyType == "shelter_owner")
            }
            groups.getOrPut(to) { mutableListOf() }.add(p to ownerUnknown)
        }
        return groups.map { (to, chosen) ->
            val contact = contacts[to]
            val method = when {
                to == "operator" -> Method.OPERATOR
                contact?.email != null -> Method.EMAIL
                contact?.webForm != null -> Method.WEB_FORM
                contact?.phone != null -> Method.PHONE
                else -> throw NotCovered("a way to reach '$to'")
            }
            Email(to, method, chosen.map { it.first.element }, chosen.any { it.second }, subject(stop, chosen.map { it.first }))
        }
    }

    /** The subject names the parts this body looks after, never the reporter's words. */
    fun subject(stop: Stop, problems: List<Problem>): String {
        val summary = partsSummary(problems.map { part(it.element) })
        return subjectTemplate
            .replace("{problem_summary}", summary)
            .replace("{stop_name}", stop.name)
            .replace("{atco_code}", stop.atco)
            .replace("{locality}", stop.locality)
    }

    private fun part(element: String): String =
        (faults[element] ?: throw NotCovered("the part '$element'")).label.removePrefix("The ").lowercase()

    companion object {
        /** "shelter", "shelter and seat", "pole, sign and timetable"; four or more are counted. */
        fun partsSummary(parts: List<String>): String = when {
            parts.size >= 4 -> "${parts.size} problems"
            parts.size == 1 -> parts[0]
            else -> parts.dropLast(1).joinToString(", ") + " and " + parts.last()
        }
    }
}
