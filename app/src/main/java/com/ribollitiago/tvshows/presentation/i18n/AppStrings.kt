package com.ribollitiago.tvshows.presentation.i18n

import androidx.compose.runtime.staticCompositionLocalOf
import com.ribollitiago.tvshows.domain.model.AppError

enum class AppLanguage(val label: String) {
    EN_US("EN-US"),
    PT_BR("PT-BR")
}

data class AppStrings(
    val language: AppLanguage,
    val switchLanguageDescription: String,
    val switchToLightTheme: String,
    val switchToDarkTheme: String,
    val searchPlaceholder: String,
    val clearSearch: String,
    val filterTopRated: String,
    val filterRating8Plus: String,
    val clearFilters: String,
    val emptyWithFilters: String,
    val emptyCatalog: String,
    val emptyForQuery: (String) -> String,
    val tryAgain: String,
    val backToTop: String,
    val posterDescription: (String) -> String,
    val back: String,
    val premiered: (String) -> String,
    val creator: (String) -> String,
    val moreInfo: String,
    val noBrowserFound: String,
    val errorNoConnection: String,
    val errorServer: (Int) -> String,
    val errorUnknown: String,
    val genreMap: Map<String, String> = emptyMap()
) {
    fun translateGenre(genre: String): String = genreMap[genre] ?: genre

    fun errorMessage(error: AppError): String = when (error) {
        is AppError.NoConnection -> errorNoConnection
        is AppError.Server -> errorServer(error.code)
        is AppError.Unknown -> errorUnknown
    }
}

private val EnUsStrings = AppStrings(
    language = AppLanguage.EN_US,
    switchLanguageDescription = "Switch language to Portuguese",
    switchToLightTheme = "Switch to light theme",
    switchToDarkTheme = "Switch to dark theme",
    searchPlaceholder = "Search shows",
    clearSearch = "Clear search",
    filterTopRated = "Top rated",
    filterRating8Plus = "Rating 8+",
    clearFilters = "Clear",
    emptyWithFilters = "No shows match the selected filters.",
    emptyCatalog = "No shows found.",
    emptyForQuery = { query -> "No shows found for \"$query\"." },
    tryAgain = "Try again",
    backToTop = "Back to top",
    posterDescription = { name -> "$name poster" },
    back = "Back",
    premiered = { date -> "Premiered: $date" },
    creator = { name -> "Creator: $name" },
    moreInfo = "More info",
    noBrowserFound = "No browser found to open the link",
    errorNoConnection = "No internet connection. Please check your network.",
    errorServer = { code -> "Server error ($code). Please try again." },
    errorUnknown = "Unexpected error while loading data."
)

private val PtBrGenreMap = mapOf(
    "Action" to "Ação",
    "Adventure" to "Aventura",
    "Animation" to "Animação",
    "Anime" to "Anime",
    "Comedy" to "Comédia",
    "Crime" to "Crime",
    "Documentary" to "Documentário",
    "Drama" to "Drama",
    "Espionage" to "Espionagem",
    "Family" to "Família",
    "Fantasy" to "Fantasia",
    "History" to "História",
    "Horror" to "Terror",
    "Legal" to "Jurídico",
    "Medical" to "Médico",
    "Music" to "Música",
    "Musical" to "Musical",
    "Mystery" to "Mistério",
    "Romance" to "Romance",
    "Science-Fiction" to "Ficção Científica",
    "Sports" to "Esportes",
    "Supernatural" to "Sobrenatural",
    "Thriller" to "Suspense",
    "War" to "Guerra",
    "Western" to "Faroeste"
)

private val PtBrStrings = AppStrings(
    language = AppLanguage.PT_BR,
    switchLanguageDescription = "Mudar idioma para inglês",
    switchToLightTheme = "Mudar para tema claro",
    switchToDarkTheme = "Mudar para tema escuro",
    searchPlaceholder = "Buscar série",
    clearSearch = "Limpar busca",
    filterTopRated = "Melhor nota",
    filterRating8Plus = "Nota 8+",
    clearFilters = "Limpar",
    emptyWithFilters = "Nenhuma série corresponde aos filtros selecionados.",
    emptyCatalog = "Nenhuma série encontrada.",
    emptyForQuery = { query -> "Nenhuma série encontrada para \"$query\"." },
    tryAgain = "Tentar novamente",
    backToTop = "Voltar ao topo",
    posterDescription = { name -> "Pôster de $name" },
    back = "Voltar",
    premiered = { date -> "Lançamento: $date" },
    creator = { name -> "Criador: $name" },
    moreInfo = "Mais informações",
    noBrowserFound = "Nenhum navegador encontrado para abrir o link",
    errorNoConnection = "Sem conexão com a internet. Verifique sua rede.",
    errorServer = { code -> "Erro no servidor ($code). Tente novamente." },
    errorUnknown = "Erro inesperado ao carregar os dados.",
    genreMap = PtBrGenreMap
)

fun appStringsFor(language: AppLanguage): AppStrings = when (language) {
    AppLanguage.EN_US -> EnUsStrings
    AppLanguage.PT_BR -> PtBrStrings
}

val LocalAppStrings = staticCompositionLocalOf { EnUsStrings }
