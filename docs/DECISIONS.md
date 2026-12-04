# Decisões Técnicas — TVmaze App

Registro das decisões tomadas ao longo do projeto (o quê, por quê e alternativa descartada).

| Tema | Escolha | Por quê | Alternativa descartada |
| --- | --- | --- | --- |
| Arquitetura | MVVM com camadas `data`, `domain` e `presentation` | Separa responsabilidades: UI só desenha estado, ViewModel gerencia o fluxo e `ShowRepository` abstrai a API; DTOs separados de `Show` protegem a UI de mudanças no JSON | Colocar lógica/DTO direto na UI ou criar camada de UseCase para fluxos simples sem regra de negócio |
| Injeção de dependência | Dagger 2 (com KSP) + `viewModelFactory` | Grafo validado em tempo de compilação sem reflexão; `AppComponent` vive na `TvShowsApp` e entrega `ShowRepository` para instanciar a `HomeViewModel` | Koin (erros de configuração só aparecem em runtime) |
| Rede | Retrofit + OkHttp | Padrão de mercado com interface declarativa (`TvMazeApi`) e suporte nativo a `suspend fun` | Ktor Client |
| Serialização JSON | `kotlinx.serialization` (`ignoreUnknownKeys = true`) | Biblioteca oficial Kotlin sem reflexão, respeitando null safety e valores padrão para campos opcionais da API | Gson / Moshi |
| Tratamento de erros | `Result<T>` com helper `safeCall` no `ShowRepositoryImpl` | Mapeia `IOException` (sem rede), `HttpException` (erro do servidor) e erros inesperados preservando `CancellationException`, mantendo Retrofit isolado da ViewModel | `try/catch` na ViewModel (acoplaria a ViewModel ao Retrofit) ou wrapper customizado |
| Estado da UI | `StateFlow<HomeUiState>` com `sealed interface` (`Loading`, `Success`, `Empty`, `Error`) | Estado único e imutável sem flags soltas; carga inicial no `init` da `HomeViewModel` sobrevive à rotação de tela sem refazer a request | `LiveData` ou múltiplos `StateFlow` booleanos |
| Coleta na UI | `collectAsStateWithLifecycle()` | Interrompe a coleta quando o app vai para background, evitando trabalho e vazamentos | `collectAsState()` |
| Imagens | Coil (`AsyncImage`) | Feito para Compose e Coroutines, lida com `imageUrl` nulo sem quebrar a lista | Glide / Picasso |
| UI (Home) | `HomeScreen` (stateful) + `HomeContent` (stateless) | Aplica *state hoisting*: o componente de UI recebe apenas `HomeUiState` e lambdas, facilitando previews e manutenção | Passar a `ViewModel` por toda a árvore de Composables |
| Navegação | Navigation Compose com rotas tipadas (`@Serializable`) | Rotas `Route.Home` e `Route.Details(id)` garantem type safety em tempo de compilação | Rotas com strings manuais |
| Detalhes | Rota recebe apenas `id` e `DetailsViewModel` usa `@AssistedInject` | Mantém fonte única de verdade via `GET /shows/{id}?embed=crew` e injeta o parâmetro dinâmico com Dagger `@AssistedFactory` | Passar objeto inteiro pela rota ou usar cache em memória |
| HTML da sinopse | `AnnotatedString.fromHtml` | Preserva formatação (`<p>`, `<b>`, `<i>`) diretamente no `Text` do Compose | Remover tags com regex (frágil) ou `AndroidView` com `TextView` |
| Link externo | `LocalUriHandler.openUri` com `Snackbar` de fallback | Abre a página oficial do TVmaze no navegador padrão e trata ausência de navegador sem crash | Custom Tabs |
| Busca e paginação | `debounce` (400 ms) com `Job` cancelável + lotes de 30 itens | Evita requisições a cada tecla digitada e mantém a rolagem do catálogo fluida | Disparar request a cada caractere ou carregar tudo sem paginação |
| Filtros e ordenação | `HomeFilters` aplicados localmente em `HomeViewModel` | Filtra por gênero, nota 8+ e ordenação por nota instantaneamente sobre os dados já carregados | Nova chamada à API para cada combinação de filtro |
| Pull-to-refresh | `PullToRefreshBox` (Material 3) com `isRefreshing` dedicado e `finally` | Mantém a lista visível durante o reload e garante reset do flag mesmo se o usuário cancelar mudando a busca | Reaproveitar `HomeUiState.Loading` (apagaria a lista da tela) |
| Tema e idioma | `rememberSaveable` na `MainActivity` + `CompositionLocalProvider(LocalAppStrings)` | Permite alternar tema claro/escuro e idioma (`EN-US` / `PT-BR`) em tempo real sobrevivendo à rotação | Fixar apenas um idioma ou passar strings por todos os parâmetros |
| Acessibilidade | `semantics { heading() }`, `contentDescription` e remoção de leitura duplicada | Melhora navegação por cabeçalhos no TalkBack e evita anunciar o título da série duas vezes no card | Deixar sem semântica explícita |
| Testes | JUnit 4 + `FakeShowRepository` + `MainDispatcherRule` (`StandardTestDispatcher`) | Testa `ShowMapper`, `HomeViewModel` e `DetailsViewModel` na JVM sem precisar de emulador ou framework de mock | MockK (adicionaria dependência extra sem necessidade) |
| Imagens e dados do detalhe | `Show` guarda `imageMediumUrl` (lista) e `imageOriginalUrl` (detalhe); `premiered` vem do `/shows/{id}` e `creator` de `?embed=crew` (type `Creator`) | A Home carrega a imagem leve e o detalhe a de alta resolução, sem request extra; a API do TVmaze não tem "diretor" no nível da série, então o campo é o criador, nulo quando não existe | Usar só a imagem `original` em tudo (pesada na lista) ou buscar diretores por episódio (N requests) |
