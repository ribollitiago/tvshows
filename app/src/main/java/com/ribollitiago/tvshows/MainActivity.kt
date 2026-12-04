package com.ribollitiago.tvshows

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.ui.Modifier
import com.ribollitiago.tvshows.presentation.i18n.AppLanguage
import com.ribollitiago.tvshows.presentation.i18n.LocalAppStrings
import com.ribollitiago.tvshows.presentation.i18n.appStringsFor
import com.ribollitiago.tvshows.presentation.navigation.AppNavigation
import com.ribollitiago.tvshows.ui.theme.TvShowsTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val appComponent = (application as TvShowsApp).appComponent

        setContent {
            val systemDark = isSystemInDarkTheme()
            var darkTheme by rememberSaveable { mutableStateOf(systemDark) }
            var language by rememberSaveable { mutableStateOf(AppLanguage.EN_US) }

            // Mantem os icones da barra de status legiveis quando o tema do app
            // difere do tema do sistema.
            DisposableEffect(darkTheme) {
                enableEdgeToEdge(
                    statusBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT) { darkTheme },
                    navigationBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT) { darkTheme }
                )
                onDispose {}
            }

            TvShowsTheme(darkTheme = darkTheme) {
                CompositionLocalProvider(LocalAppStrings provides appStringsFor(language)) {
                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        color = MaterialTheme.colorScheme.background
                    ) {
                        AppNavigation(
                            appComponent = appComponent,
                            darkTheme = darkTheme,
                            onToggleTheme = { darkTheme = !darkTheme },
                            onToggleLanguage = {
                                language = if (language == AppLanguage.EN_US) {
                                    AppLanguage.PT_BR
                                } else {
                                    AppLanguage.EN_US
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}