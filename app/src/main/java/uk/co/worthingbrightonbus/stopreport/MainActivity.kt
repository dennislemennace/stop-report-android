package uk.co.worthingbrightonbus.stopreport

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationManager
import android.os.Bundle
import android.os.CancellationSignal
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.location.LocationManagerCompat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import uk.co.worthingbrightonbus.stopreport.domain.StopIndex
import uk.co.worthingbrightonbus.stopreport.domain.StopRecord
import uk.co.worthingbrightonbus.stopreport.ui.FindStopScreen
import uk.co.worthingbrightonbus.stopreport.ui.FindStopText
import uk.co.worthingbrightonbus.stopreport.ui.Whereabouts

/** Find the stop. The report flow follows a chosen stop. */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { MaterialTheme { StopReportApp() } }
    }
}

/** Every Sussex stop with a bus, from the files bundled with the app: works offline. */
private suspend fun loadStops(context: Context): StopIndex = withContext(Dispatchers.IO) {
    val files = context.assets.list("stop_report/stops").orEmpty().sorted()
        .map { name -> context.assets.open("stop_report/stops/$name").bufferedReader().use { it.readText() } }
    StopIndex.from(files)
}

@Composable
private fun StopReportApp() {
    val context = LocalContext.current
    var index by remember { mutableStateOf<StopIndex?>(null) }
    var query by rememberSaveable { mutableStateOf("") }
    var whereabouts by remember { mutableStateOf<Whereabouts>(Whereabouts.NotAsked) }
    var chosen by remember { mutableStateOf<StopRecord?>(null) }
    LaunchedEffect(Unit) { index = loadStops(context) }

    fun locate() {
        whereabouts = Whereabouts.Finding
        val lm = ContextCompat.getSystemService(context, LocationManager::class.java)
        val fine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) ==
            PackageManager.PERMISSION_GRANTED
        val provider = when {
            lm == null -> null
            fine && lm.isProviderEnabled(LocationManager.GPS_PROVIDER) -> LocationManager.GPS_PROVIDER
            lm.isProviderEnabled(LocationManager.NETWORK_PROVIDER) -> LocationManager.NETWORK_PROVIDER
            else -> null
        }
        if (lm == null || provider == null) {
            whereabouts = Whereabouts.Unavailable
            return
        }
        try {
            // A typed signal: core offers this call with two kinds, and null fits both.
            LocationManagerCompat.getCurrentLocation(lm, provider, CancellationSignal(),
                ContextCompat.getMainExecutor(context)) { fix: Location? ->
                whereabouts = if (fix == null) Whereabouts.Unavailable
                else Whereabouts.Found(fix.latitude, fix.longitude, if (fix.hasAccuracy()) fix.accuracy else null)
            }
        } catch (_: SecurityException) {
            whereabouts = Whereabouts.Unavailable
        }
    }

    // Asked only when the reporter taps "Use my location", never at start.
    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { granted ->
        if (granted.values.any { it }) locate() else whereabouts = Whereabouts.Unavailable
    }

    val stop = chosen
    if (stop != null) {
        Column(Modifier.padding(24.dp)) {
            val s = stop.stop
            val name = if (s.indicator.isBlank()) s.name else stringResource(R.string.find_stop_with_indicator, s.name, s.indicator)
            Text(stringResource(R.string.find_chosen, name), style = MaterialTheme.typography.bodyLarge)
            Text(stringResource(R.string.find_stop_code, FindStopText.code(s.naptan, s.atco)))
            if (s.bearing.isNotBlank()) Text(stringResource(R.string.find_heading, s.bearing))
            TextButton(onClick = { chosen = null }) { Text(stringResource(R.string.find_choose_another)) }
        }
        return
    }
    val idx = index
    val here = whereabouts
    FindStopScreen(
        loading = idx == null,
        query = query,
        onQuery = { query = it },
        whereabouts = here,
        nearest = if (idx != null && here is Whereabouts.Found) idx.nearest(here.lat, here.lon) else emptyList(),
        results = if (idx != null && query.isNotBlank()) idx.search(query) else emptyList(),
        onUseLocation = {
            val has = listOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION).any {
                ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED
            }
            if (has) locate() else permission.launch(
                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION))
        },
        onChoose = { chosen = it },
    )
}
