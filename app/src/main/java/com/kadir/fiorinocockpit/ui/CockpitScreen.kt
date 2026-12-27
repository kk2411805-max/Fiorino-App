package com.kadir.fiorinocockpit.ui

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val BgCarbon = Color(0xFF0A0D12)
private val PanelGlass = Color(0xFF141923)
private val PanelBorder = Color(0xFF242D3D)
private val AmberGlow = Color(0xFFF59E0B)
private val TextPrimary = Color(0xFFF8FAFC)
private val TextMuted = Color(0xFF94A3B8)

@Composable
fun CockpitScreen(
    speedKmh: Int = 0,
    gpsGranted: Boolean = false,
    simulating: Boolean = false,
    onRequestGps: () -> Unit = {},
    onToggleSimulation: () -> Unit = {}
) {
    val context = LocalContext.current

    fun openMaps() {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse("google.navigation:mode=d")).apply {
            setPackage("com.google.android.apps.maps")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(intent) }
    }

    fun openYouTubeMusic() {
        val intent = context.packageManager
            .getLaunchIntentForPackage("com.google.android.apps.youtube.music")
            ?.apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }
        if (intent != null) {
            runCatching { context.startActivity(intent) }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgCarbon)
            .padding(16.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "FIAT",
                    color = Color(0xFFE11D48),
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 2.sp
                )
                Column {
                    Text(
                        text = "FIORINO COCKPIT",
                        color = TextPrimary,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "CREATE BY KADIRKY0123",
                        color = TextMuted,
                        fontSize = 10.sp,
                        letterSpacing = 1.sp
                    )
                }
            }

            Surface(
                color = PanelGlass,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, if (gpsGranted) Color(0xFF22C55E) else AmberGlow)
            ) {
                Text(
                    text = if (simulating) "SIM" else if (gpsGranted) "GPS AKTİF" else "GPS BEKLENİYOR",
                    color = if (gpsGranted) Color(0xFF4ADE80) else AmberGlow,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(vertical = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                modifier = Modifier
                    .weight(1.35f)
                    .fillMaxHeight(),
                shape = RoundedCornerShape(22.dp),
                color = PanelGlass,
                border = BorderStroke(1.dp, PanelBorder)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    SpeedGauge(
                        speedKmh = speedKmh,
                        modifier = Modifier.size(215.dp)
                    )
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    onClick = { openMaps() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    shape = RoundedCornerShape(20.dp),
                    color = PanelGlass,
                    border = BorderStroke(1.dp, PanelBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Google Maps", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text("Rota başlatmak için dokun", color = TextMuted, fontSize = 11.sp)
                        Text("Elazığ • Hazır", color = Color(0xFF4ADE80), fontSize = 11.sp, fontWeight = FontWeight.Medium)
                    }
                }

                Surface(
                    onClick = { openYouTubeMusic() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    shape = RoundedCornerShape(20.dp),
                    color = PanelGlass,
                    border = BorderStroke(1.dp, PanelBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("YouTube Music", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text("Müzik oturumunu aç", color = TextMuted, fontSize = 11.sp)
                        Text("Çal / Değiştir", color = AmberGlow, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Button(
                onClick = { openMaps() },
                colors = ButtonDefaults.buttonColors(containerColor = PanelGlass, contentColor = TextPrimary),
                border = BorderStroke(1.dp, PanelBorder),
                modifier = Modifier.weight(1f).height(46.dp)
            ) {
                Text("Haritalar", fontSize = 13.sp)
            }
            Button(
                onClick = { openYouTubeMusic() },
                colors = ButtonDefaults.buttonColors(containerColor = PanelGlass, contentColor = TextPrimary),
                border = BorderStroke(1.dp, PanelBorder),
                modifier = Modifier.weight(1f).height(46.dp)
            ) {
                Text("YT Music", fontSize = 13.sp)
            }
            Button(
                onClick = {
                    if (!gpsGranted) onRequestGps() else onToggleSimulation()
                },
                colors = ButtonDefaults.buttonColors(containerColor = AmberGlow, contentColor = BgCarbon),
                modifier = Modifier.weight(1f).height(46.dp)
            ) {
                Text(
                    if (!gpsGranted) "GPS İzni" else if (simulating) "Durdur" else "Simülasyon",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun SpeedGauge(speedKmh: Int, modifier: Modifier = Modifier) {
    val maxSpeed = 180f
    val progress = (speedKmh / maxSpeed).coerceIn(0f, 1f)

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val stroke = 14.dp.toPx()
            val inset = stroke / 2f
            val arcSize = Size(size.width - stroke, size.height - stroke)

            drawArc(
                color = Color(0xFF1E293B),
                startAngle = 140f,
                sweepAngle = 260f,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = stroke, cap = StrokeCap.Round)
            )

            drawArc(
                brush = Brush.sweepGradient(
                    listOf(Color(0xFF38BDF8), AmberGlow, Color(0xFFEF4444))
                ),
                startAngle = 140f,
                sweepAngle = 260f * progress.coerceAtLeast(0.03f),
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = stroke, cap = StrokeCap.Round)
            )
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = speedKmh.toString(),
                color = TextPrimary,
                fontSize = 56.sp,
                fontWeight = FontWeight.ExtraBold
            )
            Text(
                text = "KM/H",
                color = AmberGlow,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 2.sp
            )
        }
    }
}
