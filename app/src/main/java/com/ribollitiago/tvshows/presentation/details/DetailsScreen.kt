package com.ribollitiago.tvshows.presentation.details

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.fromHtml
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.ribollitiago.tvshows.domain.model.Show
import com.ribollitiago.tvshows.presentation.i18n.LocalAppStrings
import com.ribollitiago.tvshows.ui.theme.TvShowsTheme
import kotlinx.coroutines.launch

@Composable
fun DetailsScreen(
    viewModel: DetailsViewModel,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    DetailsContent(
        state = state,
        onRetry = viewModel::retry,
        onBackClick = onBackClick,
        modifier = modifier
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailsContent(
    state: DetailsUiState,
    onRetry: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current

    when (state) {
        is DetailsUiState.Loading -> {
            Box(
                modifier = modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        }

        is DetailsUiState.Error -> {
            Column(
                modifier = modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(text = strings.errorMessage(state.error))
                Spacer(modifier = Modifier.height(12.dp))
                Button(onClick = onRetry) {
                    Text(text = strings.tryAgain)
                }
            }
        }

        is DetailsUiState.Success -> {
            val snackbarHostState = remember { SnackbarHostState() }
            val scope = rememberCoroutineScope()
            val uriHandler = LocalUriHandler.current

            Box(modifier = modifier.fillMaxSize()) {

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(4f / 3f)
                    ) {
                        AsyncImage(
                            model = state.show.imageOriginalUrl ?: state.show.imageMediumUrl,
                            contentDescription = strings.posterDescription(state.show.name),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color.Gray)
                        )

                        val bg = MaterialTheme.colorScheme.background

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .align(Alignment.BottomCenter)
                                .background(
                                    Brush.verticalGradient(colors = listOf(bg.copy(alpha = 0f), bg))
                                )
                        )
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Text(
                            text = state.show.name,
                            fontSize = 30.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.semantics { heading() }
                        )

                        if (state.show.genres.isNotEmpty()) {
                            GenreChips(genres = state.show.genres)
                        }

                        state.show.premiered?.let {
                            Text(text = strings.premiered(formatPremiered(it)))
                        }
                        state.show.creator?.let {
                            Text(text = strings.creator(it))
                        }
                        state.show.summary?.let { html ->
                            val text = remember(html) { AnnotatedString.fromHtml(html) }
                            Text(text = text)
                        }
                    }
                    Spacer(
                        modifier = Modifier
                            .height(96.dp)
                            .navigationBarsPadding()
                    )
                }

                TopAppBar(
                    title = { Text("") },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.Transparent
                    ),
                    navigationIcon = {
                        IconButton(onClick = onBackClick) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = strings.back
                            )
                        }
                    }
                )

                state.show.url?.let { url ->
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                    ) {
                        SnackbarHost(hostState = snackbarHostState)
                        Box(
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            MoreInfoButton(
                                onClick = {
                                    try {
                                        uriHandler.openUri(url)
                                    } catch (e: IllegalArgumentException) {
                                        scope.launch {
                                            snackbarHostState.showSnackbar(strings.noBrowserFound)
                                        }
                                    }
                                },
                                modifier = Modifier
                                    .padding(16.dp)
                                    .navigationBarsPadding()
                            )
                        }
                    }
                }
            }
        }

    }
}

@Composable
private fun MoreInfoButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    val strings = LocalAppStrings.current

    Button(onClick = onClick, modifier = modifier.fillMaxWidth()) {
        Text(strings.moreInfo)
    }
}

@Preview(showBackground = true)
@Composable
private fun DetailsContentSuccessPreview() {
    TvShowsTheme {
        DetailsContent(
            state = DetailsUiState.Success(
                Show(
                    id = 1,
                    name = "Breaking Bad",
                    genres = listOf("Drama", "Crime"),
                    imageMediumUrl = "https://static.tvmaze.com/uploads/images/medium_portrait/501/1253519.jpg",
                    imageOriginalUrl = "https://static.tvmaze.com/uploads/images/original_untouched/501/1253519.jpg",
                    rating = 9.2,
                    summary = "A chemistry teacher turns into a drug manufacturer.",
                    url = "https://www.tvmaze.com/shows/169/breaking-bad",
                    premiered = "2008-01-20",
                    creator = "Vince Gilligan"
                )
            ),
            onRetry = {},
            onBackClick = {}
        )
    }
}

private fun formatPremiered(date: String): String {
    val parts = date.split("-")
    return if (parts.size == 3) "${parts[2]}/${parts[1]}/${parts[0]}" else date
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun GenreChips(
    genres: List<String>,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current

    FlowRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        genres.forEach { genre ->
            Surface(
                shape = RoundedCornerShape(50),
                color = MaterialTheme.colorScheme.secondaryContainer,
                contentColor = MaterialTheme.colorScheme.onSecondaryContainer
            ) {
                Text(
                    text = strings.translateGenre(genre),
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                )
            }
        }
    }
}
