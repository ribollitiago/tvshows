package com.ribollitiago.tvshows.presentation.home

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.ribollitiago.tvshows.R
import com.ribollitiago.tvshows.domain.model.Show
import com.ribollitiago.tvshows.ui.theme.TvShowsTheme

@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    onShowClick: (Int) -> Unit,
    darkTheme: Boolean,
    onToggleTheme: () -> Unit,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    HomeContent(
        state = state,
        onRetry = viewModel::retry,
        onShowClick = onShowClick,
        darkTheme = darkTheme,
        onToggleTheme = onToggleTheme,
        modifier = modifier
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeContent(
    state: HomeUiState,
    onRetry: () -> Unit,
    onShowClick: (Int) -> Unit,
    darkTheme: Boolean,
    onToggleTheme: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "TvShows",
                        fontWeight = FontWeight.SemiBold
                    )
                },
                actions = {
                    IconButton(onClick = onToggleTheme) {
                        Icon(
                            painter = painterResource(
                                if (darkTheme) R.drawable.ic_light_mode else R.drawable.ic_dark_mode
                            ),
                            contentDescription = if (darkTheme) {
                                "Mudar para tema claro"
                            } else {
                                "Mudar para tema escuro"
                            }
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        HomeBody(
            state = state,
            onRetry = onRetry,
            onShowClick = onShowClick,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        )
    }
}

@Composable
private fun HomeBody(
    state: HomeUiState,
    onRetry: () -> Unit,
    onShowClick: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    when(state) {
        is HomeUiState.Loading -> {
            Box(
                modifier = modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        }

        is HomeUiState.Empty -> {
            Box(
                modifier = modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(text = "Nenhuma série encontrada.")
            }
        }

        is HomeUiState.Error -> {
            Column(
                modifier = modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(text = state.message)
                Spacer(modifier = Modifier.height(12.dp))
                Button(onClick = onRetry) {
                    Text(text = "Tentar novamente")
                }
            }
        }

        is HomeUiState.Success -> {
            LazyColumn(
                modifier = modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(
                    items = state.shows,
                    key = { it.id }
                ) { show ->
                    ShowItem(
                        show = show,
                        onClick = { onShowClick(show.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun ShowItem(
    show: Show,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = show.imageMediumUrl,
                contentDescription = "Pôster de ${show.name}",
                contentScale = ContentScale.Crop,
                modifier = Modifier.size(width = 80.dp, height = 110.dp)
            )
            Text(
                text = show.name,
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 16.dp)
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun HomeContentSuccessPreview() {
    TvShowsTheme {
        HomeContent(
            state = HomeUiState.Success(
                listOf(
                    Show(
                        id = 1,
                        name = "Breaking Bad",
                        genres = listOf("Drama", "Crime"),
                        imageMediumUrl = null,
                        imageOriginalUrl = null,
                        rating = 9.2,
                        summary = "Um professor de química vira fabricante de drogas.",
                        url = null,
                        premiered = null,
                        creator = null
                    ),
                    Show(
                        id = 2,
                        name = "Dark",
                        genres = listOf("Drama", "Sci-Fi"),
                        imageMediumUrl = null,
                        imageOriginalUrl = null,
                        rating = 8.8,
                        summary = null,
                        url = null,
                        premiered = null,
                        creator = null
                    )
                )
            ),
            onRetry = {},
            onShowClick = {},
            darkTheme = false,
            onToggleTheme = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun HomeContentErrorPreview() {
    TvShowsTheme {
        HomeContent(
            state = HomeUiState.Error("Sem conexão com a internet."),
            onRetry = {},
            onShowClick = {},
            darkTheme = false,
            onToggleTheme = {}
        )
    }
}