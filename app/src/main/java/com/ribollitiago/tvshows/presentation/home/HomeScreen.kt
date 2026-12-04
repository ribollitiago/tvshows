package com.ribollitiago.tvshows.presentation.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.ribollitiago.tvshows.R
import com.ribollitiago.tvshows.domain.model.Show
import com.ribollitiago.tvshows.presentation.i18n.LocalAppStrings
import com.ribollitiago.tvshows.ui.theme.TvShowsTheme
import kotlinx.coroutines.launch

// Quantos itens antes do fim da lista disparam o carregamento do próximo lote.
private const val LOAD_MORE_THRESHOLD = 5

@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    onShowClick: (Int) -> Unit,
    darkTheme: Boolean,
    onToggleTheme: () -> Unit,
    onToggleLanguage: () -> Unit,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val query by viewModel.query.collectAsStateWithLifecycle()
    val filters by viewModel.filters.collectAsStateWithLifecycle()
    val availableGenres by viewModel.availableGenres.collectAsStateWithLifecycle()

    HomeContent(
        state = state,
        query = query,
        filters = filters,
        availableGenres = availableGenres,
        onQueryChange = viewModel::onQueryChange,
        onToggleGenre = viewModel::onToggleGenre,
        onToggleTopRated = viewModel::onToggleTopRated,
        onToggleSortByRating = viewModel::onToggleSortByRating,
        onClearFilters = viewModel::onClearFilters,
        onRetry = viewModel::retry,
        onRefresh = viewModel::refresh,
        onLoadMore = viewModel::loadMore,
        onShowClick = onShowClick,
        darkTheme = darkTheme,
        onToggleTheme = onToggleTheme,
        onToggleLanguage = onToggleLanguage,
        modifier = modifier
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeContent(
    state: HomeUiState,
    query: String,
    filters: HomeFilters,
    availableGenres: List<String>,
    onQueryChange: (String) -> Unit,
    onToggleGenre: (String) -> Unit,
    onToggleTopRated: () -> Unit,
    onToggleSortByRating: () -> Unit,
    onClearFilters: () -> Unit,
    onRetry: () -> Unit,
    onRefresh: () -> Unit,
    onLoadMore: () -> Unit,
    onShowClick: (Int) -> Unit,
    darkTheme: Boolean,
    onToggleTheme: () -> Unit,
    onToggleLanguage: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "TvShows",
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.semantics { heading() }
                    )
                },
                actions = {
                    TextButton(
                        onClick = onToggleLanguage,
                        modifier = Modifier.semantics {
                            contentDescription = strings.switchLanguageDescription
                        }
                    ) {
                        Text(
                            text = strings.language.label,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    IconButton(onClick = onToggleTheme) {
                        Icon(
                            painter = painterResource(
                                if (darkTheme) R.drawable.ic_light_mode else R.drawable.ic_dark_mode
                            ),
                            contentDescription = if (darkTheme) {
                                strings.switchToLightTheme
                            } else {
                                strings.switchToDarkTheme
                            }
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            SearchField(
                query = query,
                onQueryChange = onQueryChange
            )
            if (availableGenres.isNotEmpty() || filters.hasActiveFilters) {
                FilterBar(
                    availableGenres = availableGenres,
                    filters = filters,
                    onToggleGenre = onToggleGenre,
                    onToggleTopRated = onToggleTopRated,
                    onToggleSortByRating = onToggleSortByRating,
                    onClearFilters = onClearFilters
                )
            }
            HomeBody(
                state = state,
                query = query,
                hasActiveFilters = filters.hasActiveFilters,
                onClearFilters = onClearFilters,
                onRetry = onRetry,
                onRefresh = onRefresh,
                onLoadMore = onLoadMore,
                onShowClick = onShowClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            )
        }
    }
}

@Composable
private fun SearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val focusManager = LocalFocusManager.current
    val strings = LocalAppStrings.current

    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        placeholder = { Text(strings.searchPlaceholder) },
        leadingIcon = {
            Icon(
                imageVector = Icons.Filled.Search,
                contentDescription = null
            )
        },
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(onClick = { onQueryChange("") }) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = strings.clearSearch
                    )
                }
            }
        },
        singleLine = true,
        shape = RoundedCornerShape(28.dp),
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() })
    )
}

@Composable
private fun FilterBar(
    availableGenres: List<String>,
    filters: HomeFilters,
    onToggleGenre: (String) -> Unit,
    onToggleTopRated: () -> Unit,
    onToggleSortByRating: () -> Unit,
    onClearFilters: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current

    LazyRow(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item(key = "sort_rating") {
            FilterChip(
                selected = filters.sortByRating,
                onClick = onToggleSortByRating,
                label = { Text(strings.filterTopRated) },
                leadingIcon = {
                    Icon(
                        imageVector = if (filters.sortByRating) Icons.Filled.Check else Icons.Filled.Star,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                }
            )
        }

        item(key = "top_rated") {
            FilterChip(
                selected = filters.onlyTopRated,
                onClick = onToggleTopRated,
                label = { Text(strings.filterRating8Plus) },
                leadingIcon = if (filters.onlyTopRated) {
                    {
                        Icon(
                            imageVector = Icons.Filled.Check,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                } else null
            )
        }

        items(
            items = availableGenres,
            key = { "genre_$it" }
        ) { genre ->
            val selected = filters.selectedGenre == genre
            FilterChip(
                selected = selected,
                onClick = { onToggleGenre(genre) },
                label = { Text(strings.translateGenre(genre)) },
                leadingIcon = if (selected) {
                    {
                        Icon(
                            imageVector = Icons.Filled.Check,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                } else null
            )
        }

        if (filters.hasActiveFilters) {
            item(key = "clear_filters") {
                TextButton(onClick = onClearFilters) {
                    Text(strings.clearFilters)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HomeBody(
    state: HomeUiState,
    query: String,
    hasActiveFilters: Boolean,
    onClearFilters: () -> Unit,
    onRetry: () -> Unit,
    onRefresh: () -> Unit,
    onLoadMore: () -> Unit,
    onShowClick: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current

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
            Column(
                modifier = modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = when {
                        hasActiveFilters -> strings.emptyWithFilters
                        query.isBlank() -> strings.emptyCatalog
                        else -> strings.emptyForQuery(query.trim())
                    }
                )
                if (hasActiveFilters) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(onClick = onClearFilters) {
                        Text(text = strings.clearFilters)
                    }
                }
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
                    Text(text = strings.tryAgain)
                }
            }
        }

        is HomeUiState.Success -> key(query.isNotBlank()) {
            // key: ao entrar/sair da busca a lista recomeça do topo.
            val listState = rememberLazyListState()
            val scope = rememberCoroutineScope()

            val nearEnd by remember {
                derivedStateOf {
                    val info = listState.layoutInfo
                    val lastVisible = info.visibleItemsInfo.lastOrNull()?.index ?: 0
                    info.totalItemsCount > 0 &&
                        lastVisible >= info.totalItemsCount - LOAD_MORE_THRESHOLD
                }
            }
            val showScrollToTop by remember {
                derivedStateOf { listState.firstVisibleItemIndex > 0 }
            }

            LaunchedEffect(nearEnd, state.shows.size) {
                if (nearEnd) onLoadMore()
            }

            PullToRefreshBox(
                isRefreshing = state.isRefreshing,
                onRefresh = onRefresh,
                modifier = modifier.fillMaxSize()
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize(),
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

                        if (state.isLoadingMore) {
                            item {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    CircularProgressIndicator()
                                }
                            }
                        }
                    }

                    AnimatedVisibility(
                        visible = showScrollToTop,
                        enter = fadeIn() + slideInVertically { -it },
                        exit = fadeOut() + slideOutVertically { -it },
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(top = 12.dp)
                    ) {
                        SmallFloatingActionButton(
                            onClick = { scope.launch { listState.animateScrollToItem(0) } }
                        ) {
                            Icon(
                                imageVector = Icons.Filled.KeyboardArrowUp,
                                contentDescription = strings.backToTop
                            )
                        }
                    }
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
    val strings = LocalAppStrings.current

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
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.size(width = 80.dp, height = 110.dp)
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = show.name,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                if (show.genres.isNotEmpty() || show.rating != null) {
                    val subtitle = buildList {
                        show.rating?.let { add("★ $it") }
                        if (show.genres.isNotEmpty()) {
                            add(show.genres.take(3).joinToString(" • ") { strings.translateGenre(it) })
                        }
                    }.joinToString("  •  ")
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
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
                        summary = "A chemistry teacher turns into a drug manufacturer.",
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
            query = "",
            filters = HomeFilters(selectedGenre = "Drama", sortByRating = true),
            availableGenres = listOf("Drama", "Crime", "Sci-Fi"),
            onQueryChange = {},
            onToggleGenre = {},
            onToggleTopRated = {},
            onToggleSortByRating = {},
            onClearFilters = {},
            onRetry = {},
            onRefresh = {},
            onLoadMore = {},
            onShowClick = {},
            darkTheme = false,
            onToggleTheme = {},
            onToggleLanguage = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun HomeContentErrorPreview() {
    TvShowsTheme {
        HomeContent(
            state = HomeUiState.Error("No internet connection."),
            query = "",
            filters = HomeFilters(),
            availableGenres = emptyList(),
            onQueryChange = {},
            onToggleGenre = {},
            onToggleTopRated = {},
            onToggleSortByRating = {},
            onClearFilters = {},
            onRetry = {},
            onRefresh = {},
            onLoadMore = {},
            onShowClick = {},
            darkTheme = false,
            onToggleTheme = {},
            onToggleLanguage = {}
        )
    }
}