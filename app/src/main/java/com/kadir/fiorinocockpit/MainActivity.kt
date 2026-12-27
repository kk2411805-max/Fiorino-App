package com.kadir.fiorinocockpit

import android.Manifest
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import com.kadir.fiorinocockpit.ui.CockpitScreen
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            val context = LocalContext.current

            var hasGpsPermission by remember {
                mutableStateOf(
                    ContextCompat.checkSelfPermission(
                        context,
                        Manifest.permission.ACCESS_FINE_LOCATION
                    ) == PackageManager.PERMISSION_GRANTED
                )
            }
            var isSimulating by remember { mutableStateOf(false) }
            var gpsSpeedKmh by remember { mutableIntStateOf(0) }
            var simSpeedKmh by remember { mutableIntStateOf(0) }

            val locationPermissionLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.RequestPermission()
            ) { granted ->
                hasGpsPermission = granted
            }

            LaunchedEffect(hasGpsPermission) {
                if (!hasGpsPermission) {
                    gpsSpeedKmh = 0
                    return@LaunchedEffect
                }

                val locationManager =
                    context.getSystemService(LOCATION_SERVICE) as? LocationManager ?: return@LaunchedEffect

                val listener = object : LocationListener {
                    override fun onLocationChanged(location: Location) {
                        val kmh = (location.speed * 3.6f).toInt().coerceAtLeast(0)
                        gpsSpeedKmh = kmh
                    }

                    @Deprecated("Deprecated in Android")
                    override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) = Unit
                    override fun onProviderEnabled(provider: String) = Unit
                    override fun onProviderDisabled(provider: String) = Unit
                }

                runCatching {
                    locationManager.requestLocationUpdates(
                        LocationManager.GPS_PROVIDER,
                        1000L,
                        1f,
                        listener
                    )
                }
            }

            LaunchedEffect(isSimulating) {
                if (!isSimulating) {
                    simSpeedKmh = 0
                    return@LaunchedEffect
                }

                val steps = listOf(0, 24, 48, 72, 96, 114, 88, 60, 32, 0)
                var index = 0
                while (isSimulating) {
                    simSpeedKmh = steps[index % steps.size]
                    index++
                    delay(900L)
                }
            }

            val currentSpeedKmh = if (isSimulating) simSpeedKmh else gpsSpeedKmh

            CockpitScreen(
                speedKmh = currentSpeedKmh,
                gpsGranted = hasGpsPermission,
                simulating = isSimulating,
                onRequestGps = {
                    locationPermissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
                },
                onToggleSimulation = {
                    isSimulating = !isSimulating
                }
            )
        }
    }
}
