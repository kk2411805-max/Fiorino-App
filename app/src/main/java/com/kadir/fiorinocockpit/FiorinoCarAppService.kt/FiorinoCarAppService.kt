package com.kadir.fiorinocockpit.car

import android.content.Intent
import android.net.Uri
import androidx.car.app.CarAppService
import androidx.car.app.CarContext
import androidx.car.app.Screen
import androidx.car.app.Session
import androidx.car.app.model.Action
import androidx.car.app.model.ActionStrip
import androidx.car.app.model.Pane
import androidx.car.app.model.PaneTemplate
import androidx.car.app.model.Row
import androidx.car.app.model.Template
import androidx.car.app.validation.HostValidator

class FiorinoCarAppService : CarAppService() {
    override fun createHostValidator(): HostValidator = HostValidator.ALLOW_ALL_HOSTS_VALIDATOR

    override fun onCreateSession(): Session = object : Session() {
        override fun onCreateScreen(intent: Intent): Screen = CockpitCarScreen(carContext)
    }
}

private class CockpitCarScreen(carContext: CarContext) : Screen(carContext) {

    private fun openMaps() {
        val navIntent = Intent(Intent.ACTION_VIEW, Uri.parse("google.navigation:q=Elazig+Sehir+Merkezi&mode=d")).apply {
            setPackage("com.google.android.apps.maps")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { carContext.startCarApp(navIntent) }
            .onFailure {
                val fallback = Intent(Intent.ACTION_VIEW, Uri.parse("geo:0,0?q=Elazig+Sehir+Merkezi")).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                runCatching { carContext.startActivity(fallback) }
            }
    }

    private fun openYouTubeMusic() {
        val pm = carContext.packageManager
        val musicIntent = pm.getLaunchIntentForPackage("com.google.android.apps.youtube.music")?.apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        if (musicIntent != null) {
            runCatching { carContext.startActivity(musicIntent) }
            return
        }
        val webIntent = Intent(Intent.ACTION_VIEW, Uri.parse("https://music.youtube.com")).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { carContext.startActivity(webIntent) }
    }

    override fun onGetTemplate(): Template {
        val mapsAction = Action.Builder()
            .setTitle("Haritalar")
            .setOnClickListener { openMaps() }
            .build()

        val musicAction = Action.Builder()
            .setTitle("YT Music")
            .setOnClickListener { openYouTubeMusic() }
            .build()

        val pane = Pane.Builder()
            .addRow(
                Row.Builder()
                    .setTitle("Navigasyon")
                    .addText("Elazığ Şehir Merkezi • Rota başlat")
                    .build()
            )
            .addRow(
                Row.Builder()
                    .setTitle("Medya")
                    .addText("YouTube Music oturumunu aç")
                    .build()
            )
            .addAction(mapsAction)
            .addAction(musicAction)
            .build()

        val actionStrip = ActionStrip.Builder()
            .addAction(mapsAction)
            .addAction(musicAction)
            .build()

        return PaneTemplate.Builder(pane)
            .setTitle("Fiorino Cockpit")
            .setHeaderAction(Action.APP_ICON)
            .setActionStrip(actionStrip)
            .build()
    }
}
