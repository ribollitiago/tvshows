package com.ribollitiago.tvshows

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import com.ribollitiago.tvshows.presentation.navigation.AppNavigation
import com.ribollitiago.tvshows.ui.theme.TvshowsTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val appComponent = (application as TvShowsApp).appComponent

        setContent {
            TvshowsTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    AppNavigation(
                        appComponent = appComponent,
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}