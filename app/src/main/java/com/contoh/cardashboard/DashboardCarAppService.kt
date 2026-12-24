package com.contoh.cardashboard

import android.content.Intent
import androidx.car.app.CarAppService
import androidx.car.app.CarContext
import androidx.car.app.Screen
import androidx.car.app.Session
import androidx.car.app.model.Action
import androidx.car.app.model.Pane
import androidx.car.app.model.PaneTemplate
import androidx.car.app.model.ParkedOnlyOnClickListener
import androidx.car.app.model.Row
import androidx.car.app.model.Template
import androidx.car.app.validation.HostValidator

class DashboardCarAppService : CarAppService() {

    override fun createHostValidator(): HostValidator {
        // Untuk APK sideload/ujian. Jika hantar ke Google Play, guna senarai host rasmi.
        return HostValidator.ALLOW_ALL_HOSTS_VALIDATOR
    }

    override fun onCreateSession(): Session {
        return object : Session() {
            override fun onCreateScreen(intent: Intent): Screen {
                return DashboardScreen(carContext)
            }
        }
    }
}

class DashboardScreen(carContext: CarContext) : Screen(carContext) {
    override fun onGetTemplate(): Template {
        val row = Row.Builder()
            .setTitle("Dashboard Aktif")
            .addText("Antara muka HTML penuh (SmartTube & Navigasi) dibuka pada peranti utama.")
            .build()

        val openAction = Action.Builder()
            .setTitle("Buka Dashboard")
            .setOnClickListener(
                ParkedOnlyOnClickListener.create {
                    val launch = Intent(carContext, MainActivity::class.java).apply {
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                    }
                    carContext.startActivity(launch)
                }
            )
            .build()

        val pane = Pane.Builder()
            .addRow(row)
            .addAction(openAction)
            .build()

        return PaneTemplate.Builder(pane)
            .setTitle("Car Dashboard")
            .setHeaderAction(Action.APP_ICON)
            .build()
    }
}package com.contoh.cardashboard

import android.content.Intent
import androidx.car.app.CarAppService
import androidx.car.app.CarContext
import androidx.car.app.Screen
import androidx.car.app.Session
import androidx.car.app.model.Action
import androidx.car.app.model.Pane
import androidx.car.app.model.PaneTemplate
import androidx.car.app.model.ParkedOnlyOnClickListener
import androidx.car.app.model.Row
import androidx.car.app.model.Template
import androidx.car.app.validation.HostValidator

class DashboardCarAppService : CarAppService() {

    override fun createHostValidator(): HostValidator {
        // Untuk APK sideload/ujian. Jika hantar ke Google Play, guna senarai host rasmi.
        return HostValidator.ALLOW_ALL_HOSTS_VALIDATOR
    }

    override fun onCreateSession(): Session {
        return object : Session() {
            override fun onCreateScreen(intent: Intent): Screen {
                return DashboardScreen(carContext)
            }
        }
    }
}

class DashboardScreen(carContext: CarContext) : Screen(carContext) {
    override fun onGetTemplate(): Template {
        val row = Row.Builder()
            .setTitle("Dashboard Aktif")
            .addText("Antara muka HTML penuh (SmartTube & Navigasi) dibuka pada peranti utama.")
            .build()

        val openAction = Action.Builder()
            .setTitle("Buka Dashboard")
            .setOnClickListener(
                ParkedOnlyOnClickListener.create {
                    val launch = Intent(carContext, MainActivity::class.java).apply {
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                    }
                    carContext.startActivity(launch)
                }
            )
            .build()

        val pane = Pane.Builder()
            .addRow(row)
            .addAction(openAction)
            .build()

        return PaneTemplate.Builder(pane)
            .setTitle("Car Dashboard")
            .setHeaderAction(Action.APP_ICON)
            .build()
    }
}
