package uk.co.worthingbrightonbus.stopreport.domain

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/**
 * Stop Report's shared data, as curated in the Worthing Brighton Bus
 * repository (data/stop_report/) and bundled in assets/stop_report/ by
 * scripts/sync-wbb-data.sh. Only the fields the app uses are read.
 */
@Serializable
data class Contact(
    val id: String,
    val name: String,
    val type: String,
    val topic: String,
    val email: String? = null,
    val phone: String? = null,
    @SerialName("web_form") val webForm: String? = null,
    @SerialName("source_url") val sourceUrl: String,
    @SerialName("checked_on") val checkedOn: String,
    val verified: Boolean,
)

@Serializable
data class Rule(
    val element: String,
    @SerialName("party_type") val partyType: String,
    val contact: String? = null,
    val fallback: String? = null,
    /** A second recipient for the same problem: a new stop also needs the bus company's backing. */
    @SerialName("also_to") val alsoTo: String? = null,
)

@Serializable
data class Area(
    val area: String,
    val rules: List<Rule>,
    @SerialName("district_contacts") val districtContacts: Map<String, String> = emptyMap(),
    @SerialName("emergency_contact") val emergencyContact: String? = null,
)

/** A part of a stop the reporter can choose, with starter phrases for describing it in their own words. */
@Serializable
data class Fault(
    val id: String,
    val label: String,
    /** Requests (a new shelter, a new stop) have no help text. */
    val help: String = "",
    val suggestions: List<String> = emptyList(),
    /** Parts asked about together, then told apart by a follow-up question (the two lights). */
    val group: String? = null,
)

@Serializable
data class Stop(
    val name: String,
    val atco: String,
    val naptan: String,
    val indicator: String,
    val bearing: String,
    val street: String,
    val locality: String,
    val district: String,
    val lat: Double,
    val lon: Double,
)

/** A part chosen, and what the reporter wrote about it in their own words. */
@Serializable
data class Problem(val element: String, val problem: String = "", val description: String = "")

@Serializable
enum class Method {
    @SerialName("email") EMAIL,
    @SerialName("web_form") WEB_FORM,
    @SerialName("phone") PHONE,
    /** Until operators.json exists, an operator's part has no contact. */
    @SerialName("operator") OPERATOR,
}

/** One message to one body: who, how, about which parts, and its subject. */
@Serializable
data class Email(
    val to: String,
    val method: Method,
    val problems: List<String>,
    @SerialName("owner_unknown_line") val ownerUnknownLine: Boolean,
    val subject: String,
)

@Serializable private data class ContactsFile(val contacts: List<Contact>)
@Serializable private data class ResponsibilityFile(val areas: List<Area>)
@Serializable private data class ElementsFile(val faults: List<Fault>, val requests: List<Fault> = emptyList())

/** The messages to send, and the parts Stop Report doesn't cover in this area yet (said, not refused). */
data class RouteResult(val emails: List<Email>, val uncovered: List<String>)
@Serializable private data class TemplatesFile(val subject: String, val body: List<String>)

internal val json = Json { ignoreUnknownKeys = true }

/** Builds a [Router] from the four bundled files' text. */
fun routerFrom(contacts: String, responsibility: String, elements: String, templates: String): Router =
    Router(
        contacts = json.decodeFromString<ContactsFile>(contacts).contacts.associateBy { it.id },
        areas = json.decodeFromString<ResponsibilityFile>(responsibility).areas.associateBy { it.area },
        faults = json.decodeFromString<ElementsFile>(elements).let { it.faults + it.requests }.associateBy { it.id },
        subjectTemplate = json.decodeFromString<TemplatesFile>(templates).subject,
    )
