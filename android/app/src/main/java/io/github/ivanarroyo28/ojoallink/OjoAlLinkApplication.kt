package io.github.ivanarroyo28.ojoallink

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

// Punto de partida de Hilt: con esta anotación genera el contenedor de dependencias de la app.
@HiltAndroidApp
class OjoAlLinkApplication : Application()
