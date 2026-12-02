package com.ribollitiago.tvshows

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.ribollitiago.tvshows.presentation.home.HomeScreen
import com.ribollitiago.tvshows.presentation.home.HomeViewModel
import com.ribollitiago.tvshows.ui.theme.TvshowsTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val repository = (application as TvShowsApp).appComponent.showRepository()

        setContent {
            TvshowsTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->

                    val homeViewModel: HomeViewModel = viewModel(
                        factory = viewModelFactory {
                            initializer { HomeViewModel(repository) }
                        }
                    )

                    HomeScreen(
                        viewModel = homeViewModel,
                        onShowClick = {},
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    TvshowsTheme {
        Greeting("Android")
    }
}