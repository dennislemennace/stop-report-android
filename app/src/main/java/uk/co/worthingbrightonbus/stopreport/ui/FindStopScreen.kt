package uk.co.worthingbrightonbus.stopreport.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import uk.co.worthingbrightonbus.stopreport.R
import uk.co.worthingbrightonbus.stopreport.domain.NearbyStop
import uk.co.worthingbrightonbus.stopreport.domain.StopRecord
import uk.co.worthingbrightonbus.stopreport.ui.FindStopText.Distance

/** Where the phone is, as far as screen 1 knows. */
sealed interface Whereabouts {
    data object NotAsked : Whereabouts
    data object Finding : Whereabouts
    data object Unavailable : Whereabouts
    data class Found(val lat: Double, val lon: Double, val accuracy: Float?) : Whereabouts
}

/**
 * Screen 1, "Which stop?": search by name, street or stop
 * code, or pick from the stops nearest the phone. The map view comes later.
 */
@Composable
fun FindStopScreen(
    loading: Boolean,
    query: String,
    onQuery: (String) -> Unit,
    whereabouts: Whereabouts,
    nearest: List<NearbyStop>,
    results: List<StopRecord>,
    onUseLocation: () -> Unit,
    onChoose: (StopRecord) -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(modifier = modifier.fillMaxSize()) { padding ->
        Column(Modifier.padding(padding).padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(stringResource(R.string.find_title), style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.padding(top = 16.dp).semantics { heading() })
            OutlinedTextField(value = query, onValueChange = onQuery, singleLine = true,
                label = { Text(stringResource(R.string.find_search_label)) }, modifier = Modifier.fillMaxWidth())
            when {
                loading -> Text(stringResource(R.string.find_loading))
                query.isNotBlank() -> StopList(
                    rows = results.map { it to null },
                    empty = stringResource(R.string.find_no_results, query.trim()),
                    onChoose = onChoose,
                )
                else -> Nearest(whereabouts, nearest, onUseLocation, onChoose)
            }
        }
    }
}

@Composable
private fun Nearest(whereabouts: Whereabouts, nearest: List<NearbyStop>, onUseLocation: () -> Unit,
                    onChoose: (StopRecord) -> Unit) {
    when (whereabouts) {
        Whereabouts.NotAsked, Whereabouts.Unavailable -> Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(stringResource(if (whereabouts == Whereabouts.Unavailable) R.string.find_location_unavailable
                                else R.string.find_location_ask))
            Button(onClick = onUseLocation, modifier = Modifier.heightIn(min = 48.dp)) {
                Text(stringResource(R.string.find_use_location))
            }
        }
        Whereabouts.Finding -> Text(stringResource(R.string.find_location_finding))
        is Whereabouts.Found -> Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            FindStopText.roughLocationMetres(whereabouts.accuracy)?.let {
                Text(stringResource(R.string.find_location_rough, it), color = MaterialTheme.colorScheme.error)
            }
            Text(stringResource(R.string.find_nearest_heading), style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.semantics { heading() })
            // Moved on since? The list is only as current as the last fix.
            Button(onClick = onUseLocation, modifier = Modifier.heightIn(min = 48.dp)) {
                Text(stringResource(R.string.find_update_location))
            }
            StopList(nearest.map { it.record to it.metres }, stringResource(R.string.find_none_near), onChoose)
        }
    }
}

@Composable
private fun StopList(rows: List<Pair<StopRecord, Int?>>, empty: String, onChoose: (StopRecord) -> Unit) {
    if (rows.isEmpty()) {
        Text(empty)
        return
    }
    LazyColumn {
        items(rows, key = { it.first.stop.atco }) { (record, metres) ->
            StopRow(record, metres, onChoose)
            HorizontalDivider()
        }
    }
}

@Composable
private fun StopRow(record: StopRecord, metres: Int?, onChoose: (StopRecord) -> Unit) {
    val s = record.stop
    val (routes, more) = FindStopText.routes(record.routes)
    Column(
        Modifier.fillMaxWidth().heightIn(min = 48.dp)
            .clickable(role = Role.Button, onClickLabel = stringResource(R.string.find_choose_label)) { onChoose(record) }
            .padding(vertical = 10.dp),
    ) {
        val name = if (s.indicator.isBlank()) s.name else stringResource(R.string.find_stop_with_indicator, s.name, s.indicator)
        Text(name, style = MaterialTheme.typography.titleSmall)
        val where = listOf(s.street, s.locality).filter { it.isNotBlank() }.distinct().joinToString(", ")
        if (where.isNotBlank()) Text(where, style = MaterialTheme.typography.bodySmall)
        if (s.bearing.isNotBlank()) Text(stringResource(R.string.find_heading, s.bearing), style = MaterialTheme.typography.bodyMedium)
        // Twin stops can share every other detail: the code tells them apart.
        Text(stringResource(R.string.find_stop_code, FindStopText.code(s.naptan, s.atco)), style = MaterialTheme.typography.bodySmall)
        if (routes.isNotBlank()) Text(
            if (more > 0) stringResource(R.string.find_routes) + " " + routes + " " + pluralStringResource(R.plurals.find_routes_more, more, more)
            else stringResource(R.string.find_routes) + " " + routes,
            style = MaterialTheme.typography.bodyMedium,
        )
        metres?.let {
            Text(
                when (val d = FindStopText.distance(it)) {
                    is Distance.Metres -> stringResource(R.string.find_distance_m, d.value)
                    is Distance.Kilometres -> stringResource(R.string.find_distance_km, d.value)
                },
                style = MaterialTheme.typography.bodySmall,
            )
        }
    }
}
